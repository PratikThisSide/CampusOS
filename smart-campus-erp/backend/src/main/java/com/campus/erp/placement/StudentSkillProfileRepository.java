package com.campus.erp.placement;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentSkillProfileRepository extends JpaRepository<StudentSkillProfile, UUID> {
    Optional<StudentSkillProfile> findByStudentId(UUID studentId);

    @Query("SELECT AVG(s.compositeReadiness) FROM StudentSkillProfile s")
    BigDecimal findAverageCompositeReadiness();

    @Query("SELECT AVG(s.dsaScore) FROM StudentSkillProfile s")
    BigDecimal findAverageDsaScore();

    @Query("SELECT AVG(s.coreCsScore) FROM StudentSkillProfile s")
    BigDecimal findAverageCoreCsScore();

    @Query("SELECT AVG(s.aptitudeScore) FROM StudentSkillProfile s")
    BigDecimal findAverageAptitudeScore();

    @Query("SELECT AVG(s.softSkillsScore) FROM StudentSkillProfile s")
    BigDecimal findAverageSoftSkillsScore();

    @Query("SELECT AVG(s.mockInterviewScore) FROM StudentSkillProfile s")
    BigDecimal findAverageMockInterviewScore();
}
