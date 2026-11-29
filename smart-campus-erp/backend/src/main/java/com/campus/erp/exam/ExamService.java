package com.campus.erp.exam;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.enrollment.Enrollment;
import com.campus.erp.enrollment.EnrollmentRepository;
import com.campus.erp.section.Section;
import com.campus.erp.section.SectionRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import com.campus.erp.timetable.Classroom;
import com.campus.erp.timetable.ClassroomRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class ExamService {

    private static final Logger log = LoggerFactory.getLogger(ExamService.class);

    private final ExamRepository examRepo;
    private final ExamRegistrationRepository registrationRepo;
    private final CourseRepository courseRepo;
    private final AcademicTermRepository termRepo;
    private final SectionRepository sectionRepo;
    private final ClassroomRepository classroomRepo;
    private final StudentRepository studentRepo;
    private final EnrollmentRepository enrollmentRepo;
    private final UserRepository userRepo;
    private final AuthorizationService authService;

    public ExamService(
            ExamRepository examRepo,
            ExamRegistrationRepository registrationRepo,
            CourseRepository courseRepo,
            AcademicTermRepository termRepo,
            SectionRepository sectionRepo,
            ClassroomRepository classroomRepo,
            StudentRepository studentRepo,
            EnrollmentRepository enrollmentRepo,
            UserRepository userRepo,
            AuthorizationService authService
    ) {
        this.examRepo = examRepo;
        this.registrationRepo = registrationRepo;
        this.courseRepo = courseRepo;
        this.termRepo = termRepo;
        this.sectionRepo = sectionRepo;
        this.classroomRepo = classroomRepo;
        this.studentRepo = studentRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.userRepo = userRepo;
        this.authService = authService;
    }

    public Page<ExamDTO> listExams(String search, UUID termId, ExamStatus status, Pageable pageable) {
        Page<Exam> page = examRepo.searchExams(
                (search != null && !search.isBlank()) ? search.trim() : null,
                termId,
                status,
                pageable
        );
        return page.map(e -> {
            long regCount = registrationRepo.countByExamId(e.getId());
            return ExamDTO.fromEntity(e, regCount);
        });
    }

    public List<ExamDTO> listExamsFiltered(UUID termId, UUID courseId, ExamStatus status, ExamType examType) {
        List<Exam> exams = examRepo.findExamsFiltered(termId, courseId, status, examType);
        List<ExamDTO> dtos = new ArrayList<>();
        for (Exam e : exams) {
            long regCount = registrationRepo.countByExamId(e.getId());
            dtos.add(ExamDTO.fromEntity(e, regCount));
        }
        return dtos;
    }

    public ExamDTO getExamById(UUID id) {
        Exam exam = examRepo.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + id));
        long regCount = registrationRepo.countByExamId(id);
        return ExamDTO.fromEntity(exam, regCount);
    }

    @Transactional
    public ExamDTO createExam(CreateExamRequest req) {
        if (!authService.isHodOrAbove()) {
            throw new org.springframework.security.access.AccessDeniedException("Only HOD or Admin can schedule exams");
        }

        AcademicTerm term = termRepo.findById(req.getAcademicTermId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic term not found: " + req.getAcademicTermId()));

        Course course = courseRepo.findById(req.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + req.getCourseId()));

        Section section = null;
        if (req.getSectionId() != null) {
            section = sectionRepo.findById(req.getSectionId()).orElse(null);
        }

        Classroom classroom = null;
        if (req.getClassroomId() != null) {
            classroom = classroomRepo.findById(req.getClassroomId())
                    .orElseThrow(() -> new ResourceNotFoundException("Classroom not found: " + req.getClassroomId()));

            // Room conflict validation
            List<Exam> conflicting = examRepo.findConflictingRoomExams(
                    classroom.getId(),
                    req.getExamDate(),
                    req.getStartTime(),
                    req.getEndTime(),
                    null
            );
            if (!conflicting.isEmpty()) {
                throw new IllegalArgumentException("Room " + classroom.getRoomNumber() +
                        " is already booked for another examination (" + conflicting.get(0).getTitle() + ") at that time slot");
            }
        }

        // Duplicate exam check
        List<Exam> duplicates = examRepo.findDuplicateExams(course.getId(), term.getId(), req.getExamType(), null);
        if (!duplicates.isEmpty() && section == null) {
            throw new IllegalArgumentException("An exam of type " + req.getExamType() +
                    " already exists for course " + course.getCode() + " in this academic term");
        }

        User creator = null;
        try {
            creator = userRepo.findById(authService.getCurrentUserId()).orElse(null);
        } catch (Exception ignored) {}

        Exam exam = new Exam();
        exam.setAcademicTerm(term);
        exam.setCourse(course);
        exam.setSection(section);
        exam.setExamType(req.getExamType());
        exam.setTitle(req.getTitle());
        exam.setExamDate(req.getExamDate());
        exam.setStartTime(req.getStartTime());
        exam.setEndTime(req.getEndTime());
        exam.setClassroom(classroom);
        exam.setMaxMarks(req.getMaxMarks() != null ? req.getMaxMarks() : 100.0);
        exam.setPassingMarks(req.getPassingMarks() != null ? req.getPassingMarks() : 40.0);
        exam.setWeightage(req.getWeightage() != null ? req.getWeightage() : 1.0);
        exam.setStatus(ExamStatus.DRAFT);
        exam.setInstructions(req.getInstructions());
        exam.setCreatedBy(creator);

        Exam saved = examRepo.save(exam);
        log.info("Exam created: id={}, title={}, course={}", saved.getId(), saved.getTitle(), course.getCode());

        return ExamDTO.fromEntity(saved, 0L);
    }

    @Transactional
    public ExamDTO updateExamStatus(UUID examId, UpdateExamStatusRequest req) {
        if (!authService.isHodOrAbove()) {
            throw new org.springframework.security.access.AccessDeniedException("Only HOD or Admin can update exam lifecycle status");
        }

        Exam exam = examRepo.findByIdWithDetails(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + examId));

        ExamStatus current = exam.getStatus();
        ExamStatus target = req.getStatus();

        validateStatusTransition(current, target);

        exam.setStatus(target);
        Exam updated = examRepo.save(exam);
        log.info("Exam {} transitioned from {} to {}", examId, current, target);

        long regCount = registrationRepo.countByExamId(examId);
        return ExamDTO.fromEntity(updated, regCount);
    }

    private void validateStatusTransition(ExamStatus current, ExamStatus target) {
        if (current == target) return;

        if (current == ExamStatus.LOCKED) {
            throw new IllegalStateException("LOCKED examination is permanently immutable and cannot transition to any other status.");
        }

        if (target == ExamStatus.CANCELLED) {
            if (current == ExamStatus.PUBLISHED || current == ExamStatus.APPROVED || current == ExamStatus.SUBMITTED || current == ExamStatus.LOCKED) {
                throw new IllegalStateException("Cannot cancel an examination in " + current + " status. Results must be handled via formal review.");
            }
            return;
        }

        if (current == ExamStatus.CALCULATED || current == ExamStatus.UNDER_REVIEW ||
            current == ExamStatus.SUBMITTED || current == ExamStatus.APPROVED) {
            throw new IllegalStateException("Examination is governed by the Academic Results Workflow. Use /api/v1/results/workflow/action to advance status from " + current);
        }

        switch (current) {
            case DRAFT:
                if (target != ExamStatus.SCHEDULED) {
                    throw new IllegalStateException("DRAFT exam must be transitioned to SCHEDULED before opening registrations");
                }
                break;
            case SCHEDULED:
                if (target != ExamStatus.REGISTRATION_OPEN && target != ExamStatus.DRAFT) {
                    throw new IllegalStateException("SCHEDULED exam can transition to REGISTRATION_OPEN or back to DRAFT");
                }
                break;
            case REGISTRATION_OPEN:
                if (target != ExamStatus.REGISTRATION_CLOSED) {
                    throw new IllegalStateException("REGISTRATION_OPEN exam can only transition to REGISTRATION_CLOSED");
                }
                break;
            case REGISTRATION_CLOSED:
                if (target != ExamStatus.ONGOING && target != ExamStatus.REGISTRATION_OPEN) {
                    throw new IllegalStateException("REGISTRATION_CLOSED exam can transition to ONGOING or reopen REGISTRATION_OPEN");
                }
                break;
            case ONGOING:
                if (target != ExamStatus.COMPLETED) {
                    throw new IllegalStateException("ONGOING exam must transition to COMPLETED");
                }
                break;
            case COMPLETED:
                if (target != ExamStatus.RESULT_PROCESSING) {
                    throw new IllegalStateException("COMPLETED exam can only transition to RESULT_PROCESSING");
                }
                break;
            case RESULT_PROCESSING:
                if (target != ExamStatus.PUBLISHED && target != ExamStatus.COMPLETED) {
                    throw new IllegalStateException("RESULT_PROCESSING exam can transition to PUBLISHED or back to COMPLETED");
                }
                break;
            case PUBLISHED:
                if (target != ExamStatus.RESULT_PROCESSING) {
                    throw new IllegalStateException("PUBLISHED exam results can only be reopened to RESULT_PROCESSING by authorized administrative review");
                }
                break;
            case CANCELLED:
                throw new IllegalStateException("CANCELLED exams cannot be reopened");
        }
    }

    @Transactional
    public List<ExamRegistrationDTO> registerStudents(UUID examId, BatchRegisterRequest req) {
        Exam exam = examRepo.findByIdWithDetails(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + examId));

        if (exam.getStatus() != ExamStatus.REGISTRATION_OPEN && exam.getStatus() != ExamStatus.SCHEDULED && exam.getStatus() != ExamStatus.DRAFT) {
            throw new IllegalStateException("Cannot register students when exam is in status: " + exam.getStatus());
        }

        List<Student> studentsToRegister = new ArrayList<>();

        if (req.getSectionId() != null) {
            // Find enrolled students in this course and term
            List<Enrollment> enrollments = enrollmentRepo.findByCourseIdAndAcademicTermId(
                    exam.getCourse().getId(),
                    exam.getAcademicTerm().getId()
            );
            for (Enrollment en : enrollments) {
                studentsToRegister.add(en.getStudent());
            }
        } else if (req.getStudentIds() != null && !req.getStudentIds().isEmpty()) {
            studentsToRegister = studentRepo.findAllById(req.getStudentIds());
        }

        List<ExamRegistrationDTO> results = new ArrayList<>();
        for (Student s : studentsToRegister) {
            if (registrationRepo.findByExamIdAndStudentId(examId, s.getId()).isEmpty()) {
                String ht = "HT-" + exam.getAcademicTerm().getId().toString().substring(0, 4).toUpperCase()
                        + "-" + s.getEnrollmentNo();
                ExamRegistration reg = new ExamRegistration(exam, s, ht);
                ExamRegistration saved = registrationRepo.save(reg);
                results.add(ExamRegistrationDTO.fromEntity(saved));
            }
        }

        return results;
    }

    public List<ExamRegistrationDTO> getExamRegistrations(UUID examId) {
        List<ExamRegistration> regs = registrationRepo.findByExamIdWithStudent(examId);
        List<ExamRegistrationDTO> dtos = new ArrayList<>();
        for (ExamRegistration r : regs) {
            dtos.add(ExamRegistrationDTO.fromEntity(r));
        }
        return dtos;
    }

    public List<ExamRegistrationDTO> getStudentRegistrations(UUID studentId) {
        authService.checkStudentAccess(studentId);
        List<ExamRegistration> regs = registrationRepo.findByStudentIdWithExam(studentId);
        List<ExamRegistrationDTO> dtos = new ArrayList<>();
        for (ExamRegistration r : regs) {
            dtos.add(ExamRegistrationDTO.fromEntity(r));
        }
        return dtos;
    }
}
