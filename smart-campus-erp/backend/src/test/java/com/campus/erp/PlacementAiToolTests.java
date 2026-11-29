package com.campus.erp;

import com.campus.erp.ai.tool.*;
import com.campus.erp.auth.SecurityUser;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.auth.UserRole;
import com.campus.erp.placement.*;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class PlacementAiToolTests {

    private PlacementAnalyticsService analyticsService;
    private StudentRepository studentRepository;
    private UserRepository userRepository;
    private PlacementDriveRepository driveRepository;
    private PlacementEligibilityService eligibilityService;
    private PlacementReadinessService readinessService;
    private PlacementOfferRepository offerRepository;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        analyticsService = Mockito.mock(PlacementAnalyticsService.class);
        studentRepository = Mockito.mock(StudentRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        driveRepository = Mockito.mock(PlacementDriveRepository.class);
        eligibilityService = Mockito.mock(PlacementEligibilityService.class);
        readinessService = Mockito.mock(PlacementReadinessService.class);
        offerRepository = Mockito.mock(PlacementOfferRepository.class);
    }

    @Test
    @DisplayName("GetPlacementDashboardTool executes successfully for Admin")
    void testGetPlacementDashboardTool() {
        GetPlacementDashboardTool tool = new GetPlacementDashboardTool(analyticsService);
        User admin = new User();
        admin.setRole(UserRole.ADMIN);
        ToolContext context = new ToolContext(new SecurityUser(admin));

        PlacementDashboardDTO dto = new PlacementDashboardDTO();
        dto.setPlacementRatePercentage(85.5);
        dto.setAverageCtcLpa(new BigDecimal("14.50"));
        dto.setHighestCtcLpa(new BigDecimal("42.50"));

        when(analyticsService.getDashboardAnalytics()).thenReturn(dto);

        ToolResult result = tool.execute(context, objectMapper.createObjectNode());

        assertTrue(result.isSuccess());
        assertNotNull(result.data());
    }

    @Test
    @DisplayName("GetUpcomingPlacementDrivesTool returns active drives")
    void testGetUpcomingPlacementDrivesTool() {
        GetUpcomingPlacementDrivesTool tool = new GetUpcomingPlacementDrivesTool(driveRepository);
        User student = new User();
        student.setRole(UserRole.STUDENT);
        ToolContext context = new ToolContext(new SecurityUser(student));

        when(driveRepository.findActiveDrives()).thenReturn(List.of());

        ToolResult result = tool.execute(context, objectMapper.createObjectNode());

        assertTrue(result.isSuccess());
    }

    @Test
    @DisplayName("GetStudentReadinessAnalysisTool generates score breakdown and recommendations")
    void testGetStudentReadinessAnalysisTool() {
        GetStudentReadinessAnalysisTool tool = new GetStudentReadinessAnalysisTool(readinessService, studentRepository, userRepository);
        UUID studentId = UUID.randomUUID();
        Student student = new Student();
        student.setId(studentId);
        student.setEnrollmentNo("CS2026001");
        student.setFirstName("Aarav");
        student.setLastName("Sharma");

        UUID userId = UUID.randomUUID();
        User user = new User();
        user.setId(userId);
        user.setRole(UserRole.STUDENT);
        user.setStudentId(studentId);
        ToolContext context = new ToolContext(new SecurityUser(user));

        StudentSkillProfile profile = new StudentSkillProfile();
        profile.setCompositeReadiness(new BigDecimal("84.50"));
        profile.setTargetRole("Software Engineer");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));
        when(readinessService.getOrCreateProfile(studentId)).thenReturn(profile);
        when(readinessService.generateCareerRecommendations(profile)).thenReturn(List.of("Strong DSA readiness"));

        ToolResult result = tool.execute(context, objectMapper.createObjectNode());

        assertTrue(result.isSuccess());
    }
}

