package com.satya.insurance.repository;

import com.satya.insurance.entity.Policy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PolicyRepository extends JpaRepository<Policy, Long> {

    Optional<Policy> findByPolicyNumber(String policyNumber);

    Page<Policy> findByPolicyHolderId(Long policyHolderId, Pageable pageable);

    Page<Policy> findByStatus(Policy.PolicyStatus status, Pageable pageable);

    @Query("SELECT p FROM Policy p WHERE p.policyHolderId = :holderId AND p.status = :status")
    List<Policy> findByHolderAndStatus(@Param("holderId") Long holderId,
                                       @Param("status") Policy.PolicyStatus status);

    @Query("SELECT p FROM Policy p WHERE p.endDate BETWEEN :today AND :cutoff AND p.status = 'ACTIVE'")
    List<Policy> findPoliciesExpiringBetween(@Param("today") LocalDate today,
                                              @Param("cutoff") LocalDate cutoff);

    @Modifying
    @Query("UPDATE Policy p SET p.status = :status WHERE p.id = :id")
    int updatePolicyStatus(@Param("id") Long id, @Param("status") Policy.PolicyStatus status);

    boolean existsByPolicyNumber(String policyNumber);
}
