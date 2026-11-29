package com.campus.erp.placement;

import com.campus.erp.student.Student;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "student_skill_profiles")
public class StudentSkillProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false, unique = true)
    private Student student;

    @Column(name = "primary_skills", columnDefinition = "TEXT")
    private String primarySkills;

    @Column(name = "dsa_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal dsaScore = new BigDecimal("70.00");

    @Column(name = "core_cs_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal coreCsScore = new BigDecimal("75.00");

    @Column(name = "aptitude_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal aptitudeScore = new BigDecimal("80.00");

    @Column(name = "soft_skills_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal softSkillsScore = new BigDecimal("75.00");

    @Column(name = "mock_interview_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal mockInterviewScore = new BigDecimal("70.00");

    @Column(name = "composite_readiness", nullable = false, precision = 5, scale = 2)
    private BigDecimal compositeReadiness = new BigDecimal("74.00");

    @Column(name = "target_role", length = 100)
    private String targetRole = "Software Development Engineer";

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public StudentSkillProfile() {}

    public StudentSkillProfile(Student student, String primarySkills, BigDecimal dsaScore,
                               BigDecimal coreCsScore, BigDecimal aptitudeScore,
                               BigDecimal softSkillsScore, BigDecimal mockInterviewScore,
                               BigDecimal compositeReadiness, String targetRole) {
        this.student = student;
        this.primarySkills = primarySkills;
        this.dsaScore = dsaScore != null ? dsaScore : new BigDecimal("70.00");
        this.coreCsScore = coreCsScore != null ? coreCsScore : new BigDecimal("75.00");
        this.aptitudeScore = aptitudeScore != null ? aptitudeScore : new BigDecimal("80.00");
        this.softSkillsScore = softSkillsScore != null ? softSkillsScore : new BigDecimal("75.00");
        this.mockInterviewScore = mockInterviewScore != null ? mockInterviewScore : new BigDecimal("70.00");
        this.compositeReadiness = compositeReadiness != null ? compositeReadiness : new BigDecimal("74.00");
        this.targetRole = targetRole != null ? targetRole : "Software Development Engineer";
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public Student getStudent() { return student; }
    public void setStudent(Student student) { this.student = student; }

    public String getPrimarySkills() { return primarySkills; }
    public void setPrimarySkills(String primarySkills) { this.primarySkills = primarySkills; }

    public BigDecimal getDsaScore() { return dsaScore; }
    public void setDsaScore(BigDecimal dsaScore) { this.dsaScore = dsaScore; }

    public BigDecimal getCoreCsScore() { return coreCsScore; }
    public void setCoreCsScore(BigDecimal coreCsScore) { this.coreCsScore = coreCsScore; }

    public BigDecimal getAptitudeScore() { return aptitudeScore; }
    public void setAptitudeScore(BigDecimal aptitudeScore) { this.aptitudeScore = aptitudeScore; }

    public BigDecimal getSoftSkillsScore() { return softSkillsScore; }
    public void setSoftSkillsScore(BigDecimal softSkillsScore) { this.softSkillsScore = softSkillsScore; }

    public BigDecimal getMockInterviewScore() { return mockInterviewScore; }
    public void setMockInterviewScore(BigDecimal mockInterviewScore) { this.mockInterviewScore = mockInterviewScore; }

    public BigDecimal getCompositeReadiness() { return compositeReadiness; }
    public void setCompositeReadiness(BigDecimal compositeReadiness) { this.compositeReadiness = compositeReadiness; }

    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
