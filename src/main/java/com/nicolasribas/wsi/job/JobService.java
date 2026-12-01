package com.nicolasribas.wsi.job;

import com.nicolasribas.wsi.common.exception.BusinessRuleException;
import com.nicolasribas.wsi.common.exception.ResourceNotFoundException;
import com.nicolasribas.wsi.job.JobDtos.*;
import com.nicolasribas.wsi.organization.CompanyService;
import com.nicolasribas.wsi.organization.Technician;
import com.nicolasribas.wsi.organization.TechnicianDtos.TechnicianComplianceSummary;
import com.nicolasribas.wsi.organization.TechnicianService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JobService {

    private final ServiceOrderRepository serviceOrderRepository;
    private final JobScheduleRepository scheduleRepository;
    private final CompanyService companyService;
    private final TechnicianService technicianService;

    public JobService(ServiceOrderRepository serviceOrderRepository,
                      JobScheduleRepository scheduleRepository,
                      CompanyService companyService,
                      TechnicianService technicianService) {
        this.serviceOrderRepository = serviceOrderRepository;
        this.scheduleRepository = scheduleRepository;
        this.companyService = companyService;
        this.technicianService = technicianService;
    }

    @Transactional(readOnly = true)
    public List<ServiceOrderResponse> findAllOrders() {
        return serviceOrderRepository.findAll().stream().map(ServiceOrderResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ServiceOrder getOrderEntity(Long id) {
        return serviceOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service order not found: " + id));
    }

    @Transactional
    public ServiceOrderResponse createOrder(ServiceOrderCreateRequest request) {
        String code = request.orderCode().trim().toUpperCase();
        if (serviceOrderRepository.existsByOrderCode(code)) {
            throw new BusinessRuleException("Service order code already exists: " + code);
        }
        if (request.endDate().isBefore(request.startDate())) {
            throw new BusinessRuleException("End date cannot precede start date");
        }
        ServiceOrder so = new ServiceOrder();
        so.setOrderCode(code);
        so.setClientCompany(companyService.getEntity(request.clientCompanyId()));
        so.setDescription(request.description().trim());
        so.setPriority(request.priority());
        so.setStatus(ServiceOrder.Status.PLANNED);
        so.setStartDate(request.startDate());
        so.setEndDate(request.endDate());
        return ServiceOrderResponse.from(serviceOrderRepository.save(so));
    }

    @Transactional
    public ServiceOrderResponse updateOrderStatus(Long id, ServiceOrderStatusRequest request) {
        ServiceOrder so = getOrderEntity(id);
        so.setStatus(request.status());
        return ServiceOrderResponse.from(serviceOrderRepository.save(so));
    }

    @Transactional
    public ScheduleResponse assignTechnician(Long serviceOrderId, ScheduleAssignRequest request) {
        if (!request.scheduledEnd().isAfter(request.scheduledStart())) {
            throw new BusinessRuleException("Scheduled end must be after scheduled start");
        }
        ServiceOrder so = getOrderEntity(serviceOrderId);
        Technician tech = technicianService.getEntity(request.technicianId());
        TechnicianComplianceSummary summary = technicianService.getComplianceSummary(tech.getId());

        JobSchedule schedule = new JobSchedule();
        schedule.setServiceOrder(so);
        schedule.setTechnician(tech);
        schedule.setScheduledStart(request.scheduledStart());
        schedule.setScheduledEnd(request.scheduledEnd());
        schedule.setComplianceVerified(summary.eligibleForFieldVisit());
        schedule.setNotes(request.notes());

        if (so.getStatus() == ServiceOrder.Status.PLANNED) {
            so.setStatus(ServiceOrder.Status.SCHEDULED);
            serviceOrderRepository.save(so);
        }

        JobSchedule saved = scheduleRepository.save(schedule);
        String warning = summary.eligibleForFieldVisit()
                ? null
                : "Technician has " + summary.expiredCount() + " expired document(s) or pending compliance checks.";
        return ScheduleResponse.from(saved, warning);
    }

    @Transactional(readOnly = true)
    public List<ScheduleResponse> getTimeline() {
        return scheduleRepository.findAllByOrderByScheduledStartAsc().stream()
                .map(s -> ScheduleResponse.from(
                        s,
                        s.isComplianceVerified() ? null : "Compliance verification pending or expired documents"))
                .toList();
    }
}
