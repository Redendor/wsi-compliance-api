package com.nicolasribas.wsi.job;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobScheduleRepository extends JpaRepository<JobSchedule, Long> {

    List<JobSchedule> findAllByOrderByScheduledStartAsc();
}
