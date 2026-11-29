package com.campus.erp.exam;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.course.Course;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class GpaCalculationService {

    private static final Logger log = LoggerFactory.getLogger(GpaCalculationService.class);

    private final ExamResultRepository examResultRepo;
    private final StudentSemesterGpaRepository studentSemesterGpaRepo;
    private final StudentRepository studentRepo;
    private final AcademicTermRepository academicTermRepo;

    public GpaCalculationService(
            ExamResultRepository examResultRepo,
            StudentSemesterGpaRepository studentSemesterGpaRepo,
            StudentRepository studentRepo,
            AcademicTermRepository academicTermRepo
    ) {
        this.examResultRepo = examResultRepo;
        this.studentSemesterGpaRepo = studentSemesterGpaRepo;
        this.studentRepo = studentRepo;
        this.academicTermRepo = academicTermRepo;
    }

    @Transactional
    public StudentSemesterGpa calculateAndSaveStudentTermGpa(UUID studentId, UUID academicTermId) {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));
        AcademicTerm term = academicTermRepo.findById(academicTermId)
                .orElseThrow(() -> new IllegalArgumentException("Academic term not found: " + academicTermId));

        List<ExamResult> termResults = examResultRepo.findPublishedResultsByStudentAndTerm(studentId, academicTermId);

        if (termResults.isEmpty()) {
            log.info("No published exam results for student {} in term {}", studentId, academicTermId);
            return null;
        }

        // Aggregate course results for this term (in case multiple exam components exist for same course)
        Map<UUID, Course> coursesMap = new HashMap<>();
        Map<UUID, Double> courseGradePointMap = new HashMap<>();
        Map<UUID, Boolean> coursePassedMap = new HashMap<>();

        for (ExamResult r : termResults) {
            Course c = r.getExam().getCourse();
            coursesMap.put(c.getId(), c);

            double gp = r.getGradePoint() != null ? r.getGradePoint() : 0.0;
            courseGradePointMap.put(c.getId(), gp);
            boolean isPass = r.getResultStatus() == ResultStatus.PASS;
            coursePassedMap.put(c.getId(), isPass);
        }

        int totalCredits = 0;
        int earnedCredits = 0;
        double weightedPointsSum = 0.0;
        int passedCount = 0;
        int failedCount = 0;

        for (Course c : coursesMap.values()) {
            int cr = c.getCredits() != null ? c.getCredits() : 3;
            totalCredits += cr;
            double gp = courseGradePointMap.getOrDefault(c.getId(), 0.0);
            weightedPointsSum += (cr * gp);

            if (coursePassedMap.getOrDefault(c.getId(), false)) {
                earnedCredits += cr;
                passedCount++;
            } else {
                failedCount++;
            }
        }

        double rawSgpa = totalCredits > 0 ? (weightedPointsSum / totalCredits) : 0.0;
        double sgpa = BigDecimal.valueOf(rawSgpa).setScale(2, RoundingMode.HALF_UP).doubleValue();

        // Calculate CGPA across all terms up to and including this one
        List<ExamResult> allPublishedResults = examResultRepo.findPublishedResultsByStudentId(studentId);
        Map<UUID, Course> allCoursesMap = new HashMap<>();
        Map<UUID, Double> allCourseGradePointMap = new HashMap<>();

        for (ExamResult r : allPublishedResults) {
            Course c = r.getExam().getCourse();
            allCoursesMap.put(c.getId(), c);
            allCourseGradePointMap.put(c.getId(), r.getGradePoint() != null ? r.getGradePoint() : 0.0);
        }

        int allTotalCredits = 0;
        double allWeightedSum = 0.0;
        for (Course c : allCoursesMap.values()) {
            int cr = c.getCredits() != null ? c.getCredits() : 3;
            allTotalCredits += cr;
            allWeightedSum += (cr * allCourseGradePointMap.getOrDefault(c.getId(), 0.0));
        }

        double rawCgpa = allTotalCredits > 0 ? (allWeightedSum / allTotalCredits) : sgpa;
        double cgpa = BigDecimal.valueOf(rawCgpa).setScale(2, RoundingMode.HALF_UP).doubleValue();

        // Determine Academic Standing
        AcademicStanding standing = determineStanding(sgpa, failedCount);

        StudentSemesterGpa snapshot = studentSemesterGpaRepo.findByStudentIdAndAcademicTermId(studentId, academicTermId)
                .orElse(new StudentSemesterGpa());

        snapshot.setStudent(student);
        snapshot.setAcademicTerm(term);
        snapshot.setSemester(student.getSemester() != null ? student.getSemester() : 1);
        snapshot.setTotalCredits(totalCredits);
        snapshot.setEarnedCredits(earnedCredits);
        snapshot.setSgpa(sgpa);
        snapshot.setCgpa(cgpa);
        snapshot.setTotalCourses(coursesMap.size());
        snapshot.setPassedCourses(passedCount);
        snapshot.setFailedCourses(failedCount);
        snapshot.setStanding(standing);

        StudentSemesterGpa saved = studentSemesterGpaRepo.save(snapshot);

        // Update Student entity GPA metrics
        student.setCurrentSemesterGpa(sgpa);
        student.setCumulativeGpa(cgpa);
        studentRepo.save(student);

        return saved;
    }

    public AcademicStanding determineStanding(double sgpa, int failedCourses) {
        if (sgpa < 4.0 || failedCourses >= 3) {
            return AcademicStanding.CRITICAL_RISK;
        } else if (sgpa < 5.0 || failedCourses > 0) {
            return AcademicStanding.ACADEMIC_PROBATION;
        } else if (sgpa >= 9.0) {
            return AcademicStanding.EXEMPLARY;
        } else if (sgpa >= 7.0) {
            return AcademicStanding.GOOD;
        } else {
            return AcademicStanding.SATISFACTORY;
        }
    }
}
