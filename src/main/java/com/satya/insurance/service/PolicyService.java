package com.satya.insurance.service;

import com.satya.insurance.dto.PolicyDto;
import com.satya.insurance.entity.Policy;
import com.satya.insurance.exception.PolicyNotFoundException;
import com.satya.insurance.exception.DuplicatePolicyException;
import com.satya.insurance.repository.PolicyRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class PolicyService {

    private final PolicyRepository policyRepository;

    public PolicyService(PolicyRepository policyRepository) {
        this.policyRepository = policyRepository;
    }

    @Transactional
    public PolicyDto.PolicyResponse createPolicy(PolicyDto.CreatePolicyRequest request) {
        String policyNumber = generatePolicyNumber(request.type());

        if (policyRepository.existsByPolicyNumber(policyNumber)) {
            throw new DuplicatePolicyException("Policy number already exists: " + policyNumber);
        }

        Policy policy = new Policy();
        policy.setPolicyNumber(policyNumber);
        policy.setPolicyHolderId(request.policyHolderId());
        policy.setPolicyHolderName(request.policyHolderName());
        policy.setType(request.type());
        policy.setStatus(Policy.PolicyStatus.PENDING);
        policy.setCoverageAmount(request.coverageAmount());
        policy.setPremiumAmount(request.premiumAmount());
        policy.setStartDate(request.startDate());
        policy.setEndDate(request.endDate());

        return PolicyDto.PolicyResponse.from(policyRepository.save(policy));
    }

    public PolicyDto.PolicyResponse getPolicyByNumber(String policyNumber) {
        return policyRepository.findByPolicyNumber(policyNumber)
                .map(PolicyDto.PolicyResponse::from)
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyNumber));
    }

    public PolicyDto.PagedResponse<PolicyDto.PolicyResponse> getPoliciesByHolder(
            Long holderId, Pageable pageable) {
        Page<PolicyDto.PolicyResponse> page = policyRepository
                .findByPolicyHolderId(holderId, pageable)
                .map(PolicyDto.PolicyResponse::from);
        return new PolicyDto.PagedResponse<>(
                page.getContent(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    public PolicyDto.PagedResponse<PolicyDto.PolicyResponse> getPoliciesByStatus(
            Policy.PolicyStatus status, Pageable pageable) {
        Page<PolicyDto.PolicyResponse> page = policyRepository
                .findByStatus(status, pageable)
                .map(PolicyDto.PolicyResponse::from);
        return new PolicyDto.PagedResponse<>(
                page.getContent(), page.getNumber(),
                page.getSize(), page.getTotalElements(), page.getTotalPages());
    }

    @Transactional
    public PolicyDto.PolicyResponse updatePolicy(String policyNumber, PolicyDto.UpdatePolicyRequest request) {
        Policy policy = policyRepository.findByPolicyNumber(policyNumber)
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyNumber));

        if (request.status() != null) policy.setStatus(request.status());
        if (request.coverageAmount() != null) policy.setCoverageAmount(request.coverageAmount());
        if (request.premiumAmount() != null) policy.setPremiumAmount(request.premiumAmount());
        if (request.endDate() != null) policy.setEndDate(request.endDate());

        return PolicyDto.PolicyResponse.from(policyRepository.save(policy));
    }

    @Transactional
    public void cancelPolicy(String policyNumber) {
        Policy policy = policyRepository.findByPolicyNumber(policyNumber)
                .orElseThrow(() -> new PolicyNotFoundException("Policy not found: " + policyNumber));
        policy.setStatus(Policy.PolicyStatus.CANCELLED);
        policyRepository.save(policy);
    }

    public List<PolicyDto.PolicyResponse> getExpiringPolicies(int daysAhead) {
        return policyRepository
                .findPoliciesExpiringBetween(LocalDate.now(), LocalDate.now().plusDays(daysAhead))
                .stream()
                .map(PolicyDto.PolicyResponse::from)
                .toList();
    }

    private String generatePolicyNumber(Policy.PolicyType type) {
        return type.name().substring(0, 2).toUpperCase()
                + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
