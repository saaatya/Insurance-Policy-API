package com.satya.insurance.dto;

import com.satya.insurance.entity.Policy;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class PolicyDto {

    public record CreatePolicyRequest(
            @NotBlank String policyHolderName,
            @NotNull Long policyHolderId,
            @NotNull Policy.PolicyType type,
            @NotNull @Positive BigDecimal coverageAmount,
            @NotNull @Positive BigDecimal premiumAmount,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate
    ) {}

    public record UpdatePolicyRequest(
            Policy.PolicyStatus status,
            BigDecimal coverageAmount,
            BigDecimal premiumAmount,
            LocalDate endDate
    ) {}

    public record PolicyResponse(
            Long id,
            String policyNumber,
            String policyHolderName,
            Long policyHolderId,
            Policy.PolicyType type,
            Policy.PolicyStatus status,
            BigDecimal coverageAmount,
            BigDecimal premiumAmount,
            LocalDate startDate,
            LocalDate endDate,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        public static PolicyResponse from(Policy policy) {
            return new PolicyResponse(
                    policy.getId(),
                    policy.getPolicyNumber(),
                    policy.getPolicyHolderName(),
                    policy.getPolicyHolderId(),
                    policy.getType(),
                    policy.getStatus(),
                    policy.getCoverageAmount(),
                    policy.getPremiumAmount(),
                    policy.getStartDate(),
                    policy.getEndDate(),
                    policy.getCreatedAt(),
                    policy.getUpdatedAt()
            );
        }
    }

    public record PagedResponse<T>(
            java.util.List<T> content,
            int page,
            int size,
            long totalElements,
            int totalPages
    ) {}
}
