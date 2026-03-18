package com.satya.insurance.service;

import com.satya.insurance.dto.PolicyDto;
import com.satya.insurance.entity.Policy;
import com.satya.insurance.exception.PolicyNotFoundException;
import com.satya.insurance.repository.PolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PolicyService Unit Tests")
class PolicyServiceTest {

    @Mock
    private PolicyRepository policyRepository;

    @InjectMocks
    private PolicyService policyService;

    private Policy samplePolicy;

    @BeforeEach
    void setUp() {
        samplePolicy = new Policy();
        samplePolicy.setPolicyNumber("LI-ABC12345");
        samplePolicy.setPolicyHolderId(1L);
        samplePolicy.setPolicyHolderName("John Doe");
        samplePolicy.setType(Policy.PolicyType.LIFE);
        samplePolicy.setStatus(Policy.PolicyStatus.ACTIVE);
        samplePolicy.setCoverageAmount(new BigDecimal("500000.00"));
        samplePolicy.setPremiumAmount(new BigDecimal("1200.00"));
        samplePolicy.setStartDate(LocalDate.now());
        samplePolicy.setEndDate(LocalDate.now().plusYears(10));
    }

    @Test
    @DisplayName("Should return policy when valid policy number provided")
    void getPolicyByNumber_ValidNumber_ReturnsPolicyResponse() {
        when(policyRepository.findByPolicyNumber("LI-ABC12345"))
                .thenReturn(Optional.of(samplePolicy));

        PolicyDto.PolicyResponse response = policyService.getPolicyByNumber("LI-ABC12345");

        assertThat(response).isNotNull();
        assertThat(response.policyNumber()).isEqualTo("LI-ABC12345");
        assertThat(response.policyHolderName()).isEqualTo("John Doe");
        assertThat(response.status()).isEqualTo(Policy.PolicyStatus.ACTIVE);
        verify(policyRepository, times(1)).findByPolicyNumber("LI-ABC12345");
    }

    @Test
    @DisplayName("Should throw PolicyNotFoundException when policy number does not exist")
    void getPolicyByNumber_InvalidNumber_ThrowsException() {
        when(policyRepository.findByPolicyNumber("INVALID")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> policyService.getPolicyByNumber("INVALID"))
                .isInstanceOf(PolicyNotFoundException.class)
                .hasMessageContaining("INVALID");
    }

    @Test
    @DisplayName("Should cancel policy by setting status to CANCELLED")
    void cancelPolicy_ValidPolicy_SetsStatusCancelled() {
        when(policyRepository.findByPolicyNumber("LI-ABC12345"))
                .thenReturn(Optional.of(samplePolicy));
        when(policyRepository.save(any(Policy.class))).thenReturn(samplePolicy);

        policyService.cancelPolicy("LI-ABC12345");

        assertThat(samplePolicy.getStatus()).isEqualTo(Policy.PolicyStatus.CANCELLED);
        verify(policyRepository, times(1)).save(samplePolicy);
    }

    @Test
    @DisplayName("Should throw exception when cancelling non-existent policy")
    void cancelPolicy_InvalidPolicy_ThrowsException() {
        when(policyRepository.findByPolicyNumber("INVALID")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> policyService.cancelPolicy("INVALID"))
                .isInstanceOf(PolicyNotFoundException.class);
        verify(policyRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should update policy fields when valid update request provided")
    void updatePolicy_ValidRequest_UpdatesFields() {
        when(policyRepository.findByPolicyNumber("LI-ABC12345"))
                .thenReturn(Optional.of(samplePolicy));
        when(policyRepository.save(any(Policy.class))).thenReturn(samplePolicy);

        PolicyDto.UpdatePolicyRequest request = new PolicyDto.UpdatePolicyRequest(
                Policy.PolicyStatus.SUSPENDED,
                new BigDecimal("600000.00"),
                null, null);

        PolicyDto.PolicyResponse response = policyService.updatePolicy("LI-ABC12345", request);

        assertThat(samplePolicy.getStatus()).isEqualTo(Policy.PolicyStatus.SUSPENDED);
        assertThat(samplePolicy.getCoverageAmount()).isEqualByComparingTo("600000.00");
    }
}
