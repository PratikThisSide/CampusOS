package com.campus.erp.placement;

import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class PlacementReadinessService {

    private final StudentSkillProfileRepository skillProfileRepository;
    private final StudentRepository studentRepository;

    public PlacementReadinessService(StudentSkillProfileRepository skillProfileRepository,
                                     StudentRepository studentRepository) {
        this.skillProfileRepository = skillProfileRepository;
        this.studentRepository = studentRepository;
    }

    public BigDecimal computeCompositeReadiness(BigDecimal dsa, BigDecimal coreCs, BigDecimal aptitude,
                                                BigDecimal softSkills, BigDecimal mockInterview) {
        BigDecimal dsaW = dsa.multiply(new BigDecimal("0.30"));
        BigDecimal coreCsW = coreCs.multiply(new BigDecimal("0.25"));
        BigDecimal aptW = aptitude.multiply(new BigDecimal("0.20"));
        BigDecimal mockW = mockInterview.multiply(new BigDecimal("0.15"));
        BigDecimal softW = softSkills.multiply(new BigDecimal("0.10"));

        return dsaW.add(coreCsW).add(aptW).add(mockW).add(softW).setScale(2, RoundingMode.HALF_UP);
    }

    public List<String> generateCareerRecommendations(StudentSkillProfile profile) {
        List<String> insights = new ArrayList<>();
        if (profile == null) return insights;

        if (profile.getDsaScore().compareTo(new BigDecimal("75.00")) < 0) {
            insights.add("DSA proficiency score (" + profile.getDsaScore() + "%) is below Tier-1 benchmark (75%+). Focus on Dynamic Programming and Graph Algorithms.");
        } else {
            insights.add("Strong DSA baseline (" + profile.getDsaScore() + "%). Excellent candidate for Product/Dream tier roles.");
        }

        if (profile.getCoreCsScore().compareTo(new BigDecimal("75.00")) < 0) {
            insights.add("Core CS subjects (DBMS, OS, Networks) need reinforcement. Practice SQL queries and Operating System concurrency.");
        }

        if (profile.getMockInterviewScore().compareTo(new BigDecimal("70.00")) < 0) {
            insights.add("Mock interview evaluation is at " + profile.getMockInterviewScore() + "%. Schedule peer coding sessions to refine technical communication.");
        }

        if (profile.getCompositeReadiness().compareTo(new BigDecimal("80.00")) >= 0) {
            insights.add("Overall placement readiness is High (" + profile.getCompositeReadiness() + "%). Fast-track for Tier-1 Dream company direct interview tracks.");
        } else if (profile.getCompositeReadiness().compareTo(new BigDecimal("65.00")) >= 0) {
            insights.add("Overall placement readiness is Moderate (" + profile.getCompositeReadiness() + "%). Solid readiness for Core & IT services hiring.");
        } else {
            insights.add("Placement readiness is at Risk (" + profile.getCompositeReadiness() + "%). Recommend enrolling in the mandatory Aptitude & Coding Bootcamp.");
        }

        return insights;
    }

    @Transactional
    public StudentSkillProfile getOrCreateProfile(UUID studentId) {
        return skillProfileRepository.findByStudentId(studentId)
                .orElseGet(() -> {
                    Student student = studentRepository.findById(studentId)
                            .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));
                    StudentSkillProfile profile = new StudentSkillProfile(
                            student,
                            "Java, Python, Data Structures, Algorithms, SQL",
                            new BigDecimal("75.00"),
                            new BigDecimal("75.00"),
                            new BigDecimal("80.00"),
                            new BigDecimal("75.00"),
                            new BigDecimal("70.00"),
                            new BigDecimal("75.25"),
                            "Software Engineer"
                    );
                    return skillProfileRepository.save(profile);
                });
    }

    @Transactional
    public StudentSkillProfile updateProfile(UUID studentId, UpdateSkillProfileRequest req) {
        StudentSkillProfile profile = getOrCreateProfile(studentId);
        if (req.getPrimarySkills() != null) profile.setPrimarySkills(req.getPrimarySkills());
        if (req.getDsaScore() != null) profile.setDsaScore(req.getDsaScore());
        if (req.getCoreCsScore() != null) profile.setCoreCsScore(req.getCoreCsScore());
        if (req.getAptitudeScore() != null) profile.setAptitudeScore(req.getAptitudeScore());
        if (req.getSoftSkillsScore() != null) profile.setSoftSkillsScore(req.getSoftSkillsScore());
        if (req.getMockInterviewScore() != null) profile.setMockInterviewScore(req.getMockInterviewScore());
        if (req.getTargetRole() != null) profile.setTargetRole(req.getTargetRole());

        BigDecimal composite = computeCompositeReadiness(
                profile.getDsaScore(),
                profile.getCoreCsScore(),
                profile.getAptitudeScore(),
                profile.getSoftSkillsScore(),
                profile.getMockInterviewScore()
        );
        profile.setCompositeReadiness(composite);
        profile.setUpdatedAt(Instant.now());

        return skillProfileRepository.save(profile);
    }
}
