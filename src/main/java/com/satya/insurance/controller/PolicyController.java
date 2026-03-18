package com.satya.insurance.controller;

import com.satya.insurance.dto.PolicyDto;
import com.satya.insurance.entity.Policy;
import com.satya.insurance.service.PolicyService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/policies")
public class PolicyController {

    private final PolicyService policyService;

    public PolicyController(PolicyService policyService) {
        this.policyService = policyService;
    }

    @PostMapping
    @PreAuthorize("hasRole('AGENT') or hasRole('ADMIN')")
    public ResponseEntity<PolicyDto.PolicyResponse> createPolicy(
            @Valid @RequestBody PolicyDto.CreatePolicyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(policyService.createPolicy(request));
    }

    @GetMapping("/{policyNumber}")
    @PreAuthorize("hasRole('USER') or hasRole('AGENT') or hasRole('ADMIN')")
    public ResponseEntity<PolicyDto.PolicyResponse> getPolicy(@PathVariable String policyNumber) {
        return ResponseEntity.ok(policyService.getPolicyByNumber(policyNumber));
    }

    @GetMapping("/holder/{holderId}")
    @PreAuthorize("hasRole('USER') or hasRole('AGENT') or hasRole('ADMIN')")
    public ResponseEntity<PolicyDto.PagedResponse<PolicyDto.PolicyResponse>> getPoliciesByHolder(
            @PathVariable Long holderId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(policyService.getPoliciesByHolder(
                holderId, PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('AGENT') or hasRole('ADMIN')")
    public ResponseEntity<PolicyDto.PagedResponse<PolicyDto.PolicyResponse>> getPoliciesByStatus(
            @PathVariable Policy.PolicyStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(policyService.getPoliciesByStatus(
                status, PageRequest.of(page, size, Sort.by("createdAt").descending())));
    }

    @PatchMapping("/{policyNumber}")
    @PreAuthorize("hasRole('AGENT') or hasRole('ADMIN')")
    public ResponseEntity<PolicyDto.PolicyResponse> updatePolicy(
            @PathVariable String policyNumber,
            @RequestBody PolicyDto.UpdatePolicyRequest request) {
        return ResponseEntity.ok(policyService.updatePolicy(policyNumber, request));
    }

    @DeleteMapping("/{policyNumber}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cancelPolicy(@PathVariable String policyNumber) {
        policyService.cancelPolicy(policyNumber);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/expiring")
    @PreAuthorize("hasRole('AGENT') or hasRole('ADMIN')")
    public ResponseEntity<List<PolicyDto.PolicyResponse>> getExpiringPolicies(
            @RequestParam(defaultValue = "30") int daysAhead) {
        return ResponseEntity.ok(policyService.getExpiringPolicies(daysAhead));
    }
}
