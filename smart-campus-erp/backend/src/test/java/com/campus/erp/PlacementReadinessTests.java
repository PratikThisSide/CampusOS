package com.campus.erp;

import com.campus.erp.placement.PlacementReadinessService;
import com.campus.erp.placement.StudentSkillProfile;
import com.campus.erp.placement.StudentSkillProfileRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PlacementReadinessTests {

    private StudentSkillProfileRepository skillProfileRepository;
    private StudentRepository studentRepository;
    private PlacementReadinessService readinessService;

    @BeforeEach
    void setUp() {
        skillProfileRepository = Mockito.mock(StudentSkillProfileRepository.class);
        studentRepository = Mockito.mock(StudentRepository.class);
        readinessService = new PlacementReadinessService(skillProfileRepository, studentRepository);
    }

    @Test
    @DisplayName("Composite readiness weighting calculates correctly according to formula")
    void testCompositeReadinessCalculation() {
        // DSA=90 (x0.30=27), Core=80 (x0.25=20), Apt=85 (x0.20=17), Soft=80 (x0.10=8), Mock=70 (x0.15=10.5)
        // Total = 27 + 20 + 17 + 8 + 10.5 = 82.50
        BigDecimal composite = readinessService.computeCompositeReadiness(
                new BigDecimal("90.00"),
                new BigDecimal("80.00"),
                new BigDecimal("85.00"),
                new BigDecimal("80.00"),
                new BigDecimal("70.00")
        );

        assertEquals(new BigDecimal("82.50"), composite);
    }

    @Test
    @DisplayName("Career recommendations generate targeted insights for skill weaknesses")
    void testCareerRecommendations() {
        Student student = new Student();
        StudentSkillProfile profile = new StudentSkillProfile(
                student, "Java, SQL",
                new BigDecimal("60.00"), // Low DSA
                new BigDecimal("70.00"), // Low Core CS
                new BigDecimal("85.00"),
                new BigDecimal("80.00"),
                new BigDecimal("65.00"), // Low Mock
                new BigDecimal("70.25"),
                "SDE"
        );

        List<String> insights = readinessService.generateCareerRecommendations(profile);

        assertNotNull(insights);
        assertTrue(insights.size() >= 3);
        assertTrue(insights.stream().anyMatch(i -> i.contains("DSA proficiency")));
        assertTrue(insights.stream().anyMatch(i -> i.contains("Core CS")));
    }
}

