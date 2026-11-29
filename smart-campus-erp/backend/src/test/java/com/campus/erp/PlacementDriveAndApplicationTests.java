package com.campus.erp;

import com.campus.erp.auth.User;
import com.campus.erp.common.ValidationException;
import com.campus.erp.placement.*;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class PlacementDriveAndApplicationTests {

    private PlacementDriveRepository driveRepository;
    private CompanyRepository companyRepository;
    private PlacementApplicationRepository applicationRepository;
    private StudentRepository studentRepository;
    private PlacementEligibilityService eligibilityService;
    private PlacementAuditLogRepository auditLogRepository;
    private PlacementDriveService driveService;

    @BeforeEach
    void setUp() {
        driveRepository = Mockito.mock(PlacementDriveRepository.class);
        companyRepository = Mockito.mock(CompanyRepository.class);
        applicationRepository = Mockito.mock(PlacementApplicationRepository.class);
        studentRepository = Mockito.mock(StudentRepository.class);
        eligibilityService = Mockito.mock(PlacementEligibilityService.class);
        auditLogRepository = Mockito.mock(PlacementAuditLogRepository.class);

        driveService = new PlacementDriveService(
                driveRepository,
                companyRepository,
                applicationRepository,
                studentRepository,
                eligibilityService,
                auditLogRepository
        );
    }

    @Test
    @DisplayName("Applying for a drive checks eligibility and creates application")
    void testApplyDriveSuccess() {
        UUID driveId = UUID.randomUUID();
        Company company = new Company("Amazon", "AMZN", CompanyTier.TIER_1_DREAM, "Cloud", null, null, null, null, null);
        PlacementDrive drive = new PlacementDrive(
                company, "2026-2027", "SDE-1", "Job Desc",
                new BigDecimal("32.00"), new BigDecimal("7.00"), new BigDecimal("75.00"),
                0, "ALL", LocalDate.now().plusDays(20), Instant.now().plusSeconds(86400), DriveStatus.UPCOMING
        );
        drive.setId(driveId);

        Student student = new Student();
        student.setId(UUID.randomUUID());
        student.setEnrollmentNo("CS2026002");

        ApplyDriveRequest req = new ApplyDriveRequest();
        req.setDriveId(driveId);

        PlacementEligibilityDTO verdict = new PlacementEligibilityDTO();
        verdict.setEligible(true);

        when(driveRepository.findById(driveId)).thenReturn(Optional.of(drive));
        when(applicationRepository.existsByDriveIdAndStudentId(driveId, student.getId())).thenReturn(false);
        when(eligibilityService.checkEligibility(student, drive)).thenReturn(verdict);
        when(applicationRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        PlacementApplication app = driveService.applyForDrive(req, null, student);

        assertNotNull(app);
        assertEquals(ApplicationStage.APPLIED, app.getCurrentStage());
    }

    @Test
    @DisplayName("Duplicate application throws ValidationException")
    void testDuplicateApplicationPrevented() {
        UUID driveId = UUID.randomUUID();
        PlacementDrive drive = new PlacementDrive();
        drive.setId(driveId);
        drive.setStatus(DriveStatus.UPCOMING);
        drive.setRegistrationDeadline(Instant.now().plusSeconds(86400));

        Student student = new Student();
        student.setId(UUID.randomUUID());

        ApplyDriveRequest req = new ApplyDriveRequest();
        req.setDriveId(driveId);

        when(driveRepository.findById(driveId)).thenReturn(Optional.of(drive));
        when(applicationRepository.existsByDriveIdAndStudentId(driveId, student.getId())).thenReturn(true);

        assertThrows(ValidationException.class, () -> driveService.applyForDrive(req, null, student));
    }
}

