package com.campus.erp.academic.assessment;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.common.ValidationException;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.enrollment.EnrollmentRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class AssessmentMarksService {

    private static final Logger log = LoggerFactory.getLogger(AssessmentMarksService.class);

    private final StudentAssessmentMarkRepository markRepo;
    private final AssessmentComponentRepository componentRepo;
    private final CourseRepository courseRepo;
    private final AcademicTermRepository termRepo;
    private final StudentRepository studentRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final SectionRepository sectionRepo;
    private final AuthorizationService authService;
    private final AcademicScopeService scopeService;
    private final com.campus.erp.exam.ExamRepository examRepo;

    public AssessmentMarksService(
            StudentAssessmentMarkRepository markRepo,
            AssessmentComponentRepository componentRepo,
            CourseRepository courseRepo,
            AcademicTermRepository termRepo,
            StudentRepository studentRepo,
            EnrollmentRepository enrollmentRepo,
            SectionRepository sectionRepo,
            AuthorizationService authService,
            AcademicScopeService scopeService,
            com.campus.erp.exam.ExamRepository examRepo
    ) {
        this.markRepo = markRepo;
        this.componentRepo = componentRepo;
        this.courseRepo = courseRepo;
        this.termRepo = termRepo;
        this.studentRepo = studentRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.sectionRepo = sectionRepo;
        this.authService = authService;
        this.scopeService = scopeService;
        this.examRepo = examRepo;
    }

    @Transactional(readOnly = true)
    public List<StudentAssessmentMarkDTO> getMarksForComponent(UUID componentId) {
        AssessmentComponent component = componentRepo.findById(componentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment component not found: " + componentId));
        Course course = component.getScheme() == null ? null : component.getScheme().getCourse();
        scopeService.checkCourseAccess(course == null ? null : course.getId());
        return markRepo.findByComponentIdWithDetails(componentId).stream()
                .map(StudentAssessmentMarkDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StudentAssessmentMarkDTO> getStudentCourseMarks(UUID studentId, UUID courseId, UUID termId) {
        scopeService.checkStudentAccess(studentId);
        if (!scopeService.isStudentScoped()) {
            scopeService.checkCourseAccess(courseId);
        }
        return markRepo.findByStudentAndCourseAndTerm(studentId, courseId, termId).stream()
                .map(StudentAssessmentMarkDTO::fromEntity)
                .toList();
    }

    public List<StudentAssessmentMarkDTO> recordBulkMarks(BulkMarksEntryRequest req) {
        AssessmentComponent comp = componentRepo.findById(req.componentId())
                .orElseThrow(() -> new ResourceNotFoundException("Assessment component not found: " + req.componentId()));

        Course course = courseRepo.findById(req.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + req.courseId()));

        AcademicTerm term = termRepo.findById(req.academicTermId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic term not found: " + req.academicTermId()));

        if (comp.getScheme() == null || comp.getScheme().getCourse() == null
                || !comp.getScheme().getCourse().getId().equals(course.getId())) {
            throw new ValidationException("Assessment component does not belong to the requested course");
        }
        if (comp.getScheme().getAcademicTerm() != null
                && !comp.getScheme().getAcademicTerm().getId().equals(term.getId())) {
            throw new ValidationException("Assessment component does not belong to the requested academic term");
        }

        Section section = null;
        if (req.sectionId() != null) {
            section = sectionRepo.findById(req.sectionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Section not found: " + req.sectionId()));
            if (!section.getCourse().getId().equals(course.getId())
                    || !section.getAcademicTermId().equals(term.getId())) {
                throw new ValidationException("Section does not belong to the requested course and academic term");
            }
        }
        scopeService.checkMarksEntryPermission(course.getId(), section == null ? null : section.getId());

        // Enforce lifecycle immutability: block modification if course examination is locked or undergoing formal review
        List<com.campus.erp.exam.Exam> courseExams = examRepo.findDuplicateExams(course.getId(), term.getId(), null, null);
        for (com.campus.erp.exam.Exam ex : courseExams) {
            if (ex.getStatus() == com.campus.erp.exam.ExamStatus.LOCKED) {
                throw new IllegalStateException("Course assessment is permanently LOCKED and strictly immutable.");
            }
            if (ex.getStatus() == com.campus.erp.exam.ExamStatus.SUBMITTED ||
                ex.getStatus() == com.campus.erp.exam.ExamStatus.UNDER_REVIEW ||
                ex.getStatus() == com.campus.erp.exam.ExamStatus.APPROVED ||
                ex.getStatus() == com.campus.erp.exam.ExamStatus.PUBLISHED) {
                throw new IllegalStateException("Cannot modify marks while examination is in " + ex.getStatus() + " status. Request marks correction first.");
            }
        }

        User currentUser = authService.getCurrentUserEntity();
        Set<UUID> enrolledStudentIds = new HashSet<>(
                enrollmentRepo.findStudentIdsByCourseAndTerm(course.getId(), term.getId()));

        List<StudentAssessmentMark> savedMarks = new ArrayList<>();
        StudentAssessmentMark.AssessmentMarkStatus targetStatus = Boolean.TRUE.equals(req.submitForReview())
                ? StudentAssessmentMark.AssessmentMarkStatus.SUBMITTED
                : StudentAssessmentMark.AssessmentMarkStatus.DRAFT;

        for (BulkMarksEntryRequest.MarkRow row : req.rows()) {
            if (!enrolledStudentIds.contains(row.studentId())) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "Marks can only be entered for students enrolled in the requested course and term");
            }
            Student student = studentRepo.findById(row.studentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + row.studentId()));

            // Validate mark boundaries
            Double marksObtained = row.marksObtained();
            Double maxMarks = row.maxMarks() != null ? row.maxMarks() : comp.getMaxMarks();

            if (marksObtained != null) {
                if (marksObtained < 0.0) {
                    throw new ValidationException("Marks obtained cannot be negative for student: " + student.getEnrollmentNo());
                }
                if (marksObtained > maxMarks) {
                    throw new ValidationException("Marks obtained (" + marksObtained + ") cannot exceed maximum marks (" + maxMarks + ") for student: " + student.getEnrollmentNo());
                }
            }

            // Check if record exists
            Optional<StudentAssessmentMark> existingOpt = markRepo.findByComponentIdAndStudentId(comp.getId(), student.getId());
            StudentAssessmentMark mark;
            if (existingOpt.isPresent()) {
                mark = existingOpt.get();
                if (mark.getStatus() == StudentAssessmentMark.AssessmentMarkStatus.LOCKED) {
                    throw new IllegalStateException("Cannot modify marks for student " + student.getEnrollmentNo() + " because record is LOCKED");
                }
                mark.setMarksObtained(marksObtained);
                mark.setMaxMarks(maxMarks);
                mark.setStatus(targetStatus);
                if (row.remarks() != null) mark.setRemarks(row.remarks());
                if (currentUser != null) mark.setEnteredBy(currentUser);
            } else {
                mark = new StudentAssessmentMark(
                        comp,
                        student,
                        course,
                        term,
                        marksObtained,
                        maxMarks,
                        currentUser
                );
                mark.setStatus(targetStatus);
                if (row.remarks() != null) mark.setRemarks(row.remarks());
            }

            savedMarks.add(markRepo.save(mark));
        }

        log.info("Saved {} assessment marks for component {} in course {}", savedMarks.size(), comp.getName(), course.getCode());
        return savedMarks.stream().map(StudentAssessmentMarkDTO::fromEntity).toList();
    }
}
