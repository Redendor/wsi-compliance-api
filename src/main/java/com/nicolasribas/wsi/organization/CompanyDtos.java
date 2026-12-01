package com.nicolasribas.wsi.organization;

import com.nicolasribas.wsi.organization.Company.CompanyType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public class CompanyDtos {

    public record CompanyRequest(
            @NotBlank @Size(max = 150) String name,
            @NotBlank @Size(max = 30) String taxId,
            @NotNull CompanyType type,
            @NotBlank @Email @Size(max = 150) String contactEmail,
            Boolean active
    ) {}

    public record CompanyResponse(
            Long id,
            String name,
            String taxId,
            CompanyType type,
            String contactEmail,
            boolean active,
            Instant createdAt
    ) {
        public static CompanyResponse from(Company company) {
            return new CompanyResponse(
                    company.getId(),
                    company.getName(),
                    company.getTaxId(),
                    company.getType(),
                    company.getContactEmail(),
                    company.isActive(),
                    company.getCreatedAt()
            );
        }
    }
}
