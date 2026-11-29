package com.campus.erp.exam;

import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import com.campus.erp.student.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class ExamAnalyticsService {

    private static final Logger log = LoggerFactory.getLogger(ExamAnalyticsService.class);

    private final ExamRepository examRepo;
    private final ExamResultRepository resultRepo;
    private final CourseRepository courseRepo;
    private final StudentSemesterGpaRepository gpaRepo;

    public ExamAnalyticsService(
            ExamRepository examRepo,
            ExamResultRepository resultRepo,
            CourseRepository courseRepo,
            StudentSemesterGpaRepository gpaRepo
    ) {
        this.examRepo = examRepo;
        this.resultRepo = resultRepo;
        this.courseRepo = courseRepo;
        this.gpaRepo = gpaRepo;
    }

    public ExamAnalyticsDTO getExamAnalytics(UUID examId) {
        Exam exam = examRepo.findByIdWithDetails(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found: " + examId));

        Object[] aggs = resultRepo.getExamAggregates(examId);
        List<Object[]> gradeDist = resultRepo.getGradeDistributionByExam(examId);

        ExamAnalyticsDTO dto = new ExamAnalyticsDTO();
        dto.setExamId(exam.getId());
        dto.setExamTitle(exam.getTitle());
        dto.setCourseCode(exam.getCourse().getCode());
        dto.setCourseName(exam.getCourse().getName());
        dto.setMaxMarks(exam.getMaxMarks());

        if (aggs != null && aggs.length > 0 && aggs[0] != null) {
            Double avg = aggs[0] != null ? ((Number) aggs[0]).doubleValue() : 0.0;
            Double max = aggs[1] != null ? ((Number) aggs[1]).doubleValue() : 0.0;
            Double min = aggs[2] != null ? ((Number) aggs[2]).doubleValue() : 0.0;
            Long count = aggs[3] != null ? ((Number) aggs[3]).longValue() : 0L;
            Long passed = aggs[4] != null ? ((Number) aggs[4]).longValue() : 0L;
            Long failed = aggs[5] != null ? ((Number) aggs[5]).longValue() : 0L;
            Long absent = aggs[6] != null ? ((Number) aggs[6]).longValue() : 0L;

            dto.setClassAverageMarks(BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP).doubleValue());
            double avgPct = exam.getMaxMarks() > 0 ? (avg / exam.getMaxMarks()) * 100.0 : 0.0;
            dto.setClassAveragePercentage(BigDecimal.valueOf(avgPct).setScale(2, RoundingMode.HALF_UP).doubleValue());
            dto.setHighestMarks(max);
            dto.setLowestMarks(min);
            dto.setTotalAppeared(count);
            dto.setPassedCount(passed);
            dto.setFailedCount(failed);
            dto.setAbsentCount(absent);

            double passRate = count > 0 ? ((double) passed / (double) count) * 100.0 : 0.0;
            dto.setPassPercentage(BigDecimal.valueOf(passRate).setScale(2, RoundingMode.HALF_UP).doubleValue());
        }

        List<GradeDistributionDTO> distList = new ArrayList<>();
        long totalRecords = dto.getTotalAppeared() != null ? dto.getTotalAppeared() : 1L;
        for (Object[] row : gradeDist) {
            String grade = (String) row[0];
            Long cnt = ((Number) row[1]).longValue();
            double pct = totalRecords > 0 ? ((double) cnt / totalRecords) * 100.0 : 0.0;
            distList.add(new GradeDistributionDTO(
                    grade,
                    cnt,
                    BigDecimal.valueOf(pct).setScale(2, RoundingMode.HALF_UP).doubleValue()
            ));
        }
        dto.setGradeDistribution(distList);

        return dto;
    }

    public List<AcademicRiskStudentDTO> getAcademicRiskStudents(UUID termId, Double threshold) {
        double effectiveThreshold = (threshold != null && threshold > 0.0) ? threshold : 5.5;

        List<StudentSemesterGpa> list = (termId != null)
                ? gpaRepo.findAtRiskStudentsInTerm(termId, effectiveThreshold)
                : gpaRepo.findAllAtRiskStudents(effectiveThreshold);

        List<AcademicRiskStudentDTO> dtos = new ArrayList<>();
        for (StudentSemesterGpa gpa : list) {
            Student s = gpa.getStudent();
            AcademicRiskStudentDTO dto = new AcademicRiskStudentDTO();
            dto.setStudentId(s.getId());
            dto.setEnrollmentNo(s.getEnrollmentNo());
            dto.setStudentName(s.getFirstName() + " " + s.getLastName());
            if (s.getDepartment() != null) {
                dto.setDepartmentName(s.getDepartment().getName());
            }
            dto.setSemester(gpa.getSemester());
            dto.setCurrentSemesterGpa(gpa.getSgpa());
            dto.setCumulativeGpa(gpa.getCgpa());
            dto.setFailedCoursesCount(gpa.getFailedCourses());
            dto.setAttendancePercentage(s.getAttendancePercentage());
            dto.setStanding(gpa.getStanding());

            List<String> factors = new ArrayList<>();
            if (gpa.getCgpa() < 5.0) {
                factors.add("Low Cumulative GPA (" + gpa.getCgpa() + " < 5.0)");
            }
            if (gpa.getFailedCourses() > 0) {
                factors.add(gpa.getFailedCourses() + " active backlog course(s)");
            }
            if (s.getAttendancePercentage() != null && s.getAttendancePercentage() < 75.0) {
                factors.add("Critical attendance shortage (" + s.getAttendancePercentage() + "% < 75%)");
            }
            dto.setRiskFactors(factors);

            dtos.add(dto);
        }

        return dtos;
    }

    public Map<String, Object> getOverallExamOverview() {
        Map<String, Object> map = new HashMap<>();
        map.put("totalScheduled", examRepo.countByStatus(ExamStatus.SCHEDULED));
        map.put("totalOngoing", examRepo.countByStatus(ExamStatus.ONGOING));
        map.put("totalProcessing", examRepo.countByStatus(ExamStatus.RESULT_PROCESSING));
        map.put("totalPublished", examRepo.countByStatus(ExamStatus.PUBLISHED));
        return map;
    }
}
