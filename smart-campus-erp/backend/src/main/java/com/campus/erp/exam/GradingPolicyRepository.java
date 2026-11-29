package com.campus.erp.exam;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GradingPolicyRepository extends JpaRepository<GradingPolicy, UUID> {

    Optional<GradingPolicy> findByGrade(String grade);

    Optional<GradingPolicy> findByGradeAndIsActiveTrue(String grade);

    @Query("SELECT gp FROM GradingPolicy gp ORDER BY gp.minPercentage DESC")
    List<GradingPolicy> findAllOrderByMinPercentageDesc();

    @Query("SELECT gp FROM GradingPolicy gp WHERE gp.isActive = true ORDER BY gp.minPercentage DESC")
    List<GradingPolicy> findActiveOrderByMinPercentageDesc();
}
