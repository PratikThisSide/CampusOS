package com.campus.erp.placement;

import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.common.ValidationException;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class PlacementDriveService {

    private final PlacementDriveRepository driveRepository;
    private final CompanyRepository companyRepository;
    private final PlacementApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final PlacementEligibilityService eligibilityService;
    private final PlacementAuditLogRepository auditLogRepository;

    public PlacementDriveService(PlacementDriveRepository driveRepository,
                                 CompanyRepository companyRepository,
                                 PlacementApplicationRepository applicationRepository,
                                 StudentRepository studentRepository,
                                 PlacementEligibilityService eligibilityService,
                                 PlacementAuditLogRepository auditLogRepository) {
        this.driveRepository = driveRepository;
        this.companyRepository = companyRepository;
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.eligibilityService = eligibilityService;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public PlacementDrive createDrive(CreateDriveRequest req, User actor) {
        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + req.getCompanyId()));

        PlacementDrive drive = new PlacementDrive(
                company,
                req.getAcademicYear(),
                req.getJobRole(),
                req.getJobDescription(),
                req.getCtcLpa(),
                req.getMinCgpa(),
                req.getMinAttendancePct(),
                req.getMaxBacklogs(),
                req.getEligibleDepartments(),
                req.getDriveDate(),
                req.getRegistrationDeadline(),
                req.getStatus()
        );

        PlacementDrive saved = driveRepository.save(drive);

        auditLogRepository.save(new PlacementAuditLog(
                actor != null ? actor.getId() : null,
                actor != null ? actor.getUsername() : "system",
                "PLACEMENT_DRIVE",
                saved.getId(),
                "DRIVE_CREATED",
                null,
                saved.getJobRole() + " @" + company.getName() + " (" + saved.getCtcLpa() + " LPA)",
                "New placement drive scheduled"
        ));

        return saved;
    }

    public PlacementDrive getDrive(UUID id) {
        return driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found: " + id));
    }

    public Page<PlacementDriveDTO> listDrives(DriveStatus status, Pageable pageable) {
        Page<PlacementDrive> drives = status != null
                ? driveRepository.findByStatus(status, pageable)
                : driveRepository.findAll(pageable);

        return drives.map(d -> {
            PlacementDriveDTO dto = new PlacementDriveDTO(d);
            dto.setTotalApplicants(applicationRepository.countByDriveId(d.getId()));
            return dto;
        });
    }

    @Transactional
    public PlacementApplication applyForDrive(ApplyDriveRequest req, User actor, Student student) {
        PlacementDrive drive = getDrive(req.getDriveId());

        if (drive.getStatus() == DriveStatus.CANCELLED || drive.getStatus() == DriveStatus.COMPLETED) {
            throw new ValidationException("Cannot apply for a drive that is " + drive.getStatus());
        }

        if (drive.getRegistrationDeadline().isBefore(Instant.now())) {
            throw new ValidationException("Registration deadline for this drive has already passed (" + drive.getRegistrationDeadline() + ")");
        }

        if (applicationRepository.existsByDriveIdAndStudentId(drive.getId(), student.getId())) {
            throw new ValidationException("Student is already registered for this placement drive.");
        }

        PlacementEligibilityDTO verdict = eligibilityService.checkEligibility(student, drive);
        if (!verdict.isEligible()) {
            throw new ValidationException("Student is ineligible for this drive: " + String.join("; ", verdict.getReasons()));
        }

        PlacementApplication app = new PlacementApplication(
                drive,
                student,
                req.getResumeUrl() != null ? req.getResumeUrl() : "https://storage.campusos.internal/resumes/" + student.getEnrollmentNo() + ".pdf",
                ApplicationStage.APPLIED
        );

        PlacementApplication saved = applicationRepository.save(app);

        auditLogRepository.save(new PlacementAuditLog(
                actor != null ? actor.getId() : null,
                actor != null ? actor.getUsername() : "system",
                "PLACEMENT_APPLICATION",
                saved.getId(),
                "APPLICATION_SUBMITTED",
                null,
                "Stage: APPLIED",
                "Student applied for " + drive.getJobRole() + " @" + drive.getCompany().getName()
        ));

        return saved;
    }

    @Transactional
    public PlacementApplication updateApplicationStage(UUID applicationId, ApplicationStage stage, String reason, User actor) {
        PlacementApplication app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + applicationId));

        ApplicationStage prev = app.getCurrentStage();
        app.setCurrentStage(stage);
        PlacementApplication saved = applicationRepository.save(app);

        auditLogRepository.save(new PlacementAuditLog(
                actor != null ? actor.getId() : null,
                actor != null ? actor.getUsername() : "system",
                "PLACEMENT_APPLICATION",
                saved.getId(),
                "STAGE_UPDATED",
                prev.name(),
                stage.name(),
                reason != null ? reason : "Candidate stage progressed by placement officer"
        ));

        return saved;
    }

    public Page<PlacementApplicationDTO> listApplications(UUID driveId, ApplicationStage stage, Pageable pageable) {
        Page<PlacementApplication> page;
        if (driveId != null && stage != null) {
            page = applicationRepository.findByDriveIdAndCurrentStage(driveId, stage, pageable);
        } else if (driveId != null) {
            page = applicationRepository.findByDriveId(driveId, pageable);
        } else {
            page = applicationRepository.findAll(pageable);
        }
        return page.map(PlacementApplicationDTO::new);
    }

    public List<PlacementApplicationDTO> getStudentApplications(UUID studentId) {
        return applicationRepository.findByStudentId(studentId).stream()
                .map(PlacementApplicationDTO::new)
                .toList();
    }
}
