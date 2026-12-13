package com.campus.erp;

import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.attendance.AttendanceRecordRepository;
import com.campus.erp.attendance.AttendanceSessionRepository;
import com.campus.erp.seed.DemoAttendanceSeeder;
import com.campus.erp.seed.MitUniversityDataSeeder;
import com.campus.erp.student.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.DayOfWeek;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "campus.demo-seed-enabled=true",
    "spring.datasource.url=jdbc:h2:mem:demo-attendance-seeder-test;DB_CLOSE_DELAY=-1"
})
@ActiveProfiles({"test", "demo"})
class DemoAttendanceSeederTests {

    @Autowired private DemoAttendanceSeeder seeder;
    @MockitoBean private MitUniversityDataSeeder universityDataSeeder;
    @Autowired private AttendanceSessionRepository sessionRepository;
    @Autowired private AttendanceRecordRepository recordRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private AcademicTermRepository termRepository;

    @Test
    void createsReproducibleAttendanceAndIsIdempotent() throws Exception {
        long sessionCount = sessionRepository.count();
        long recordCount = recordRepository.count();
        long studentCount = studentRepository.count();

        assertEquals(15, studentCount);
        assertTrue(sessionCount >= 45);
        assertEquals(sessionCount * 15, recordCount);
        assertTrue(recordRepository.countByStatusGlobal().stream()
            .anyMatch(row -> row[0].toString().equals("PRESENT")));
        assertTrue(recordRepository.countByStatusGlobal().stream()
            .anyMatch(row -> row[0].toString().equals("ABSENT")));

        var firstStudent = studentRepository.findByEnrollmentNo("STU-0001").orElseThrow();
        var lastStudent = studentRepository.findByEnrollmentNo("STU-0015").orElseThrow();
        assertNotNull(firstStudent.getAttendancePercentage());
        assertTrue(firstStudent.getAttendancePercentage() >= 90.0);
        assertNotNull(lastStudent.getAttendancePercentage());
        assertTrue(lastStudent.getAttendancePercentage() < 75.0);

        seeder.run(new DefaultApplicationArguments(new String[0]));

        assertEquals(sessionCount, sessionRepository.count());
        assertEquals(recordCount, recordRepository.count());
        assertEquals(studentCount, studentRepository.count());
    }

    @Test
    void historySpansMultipleMonthsWithThreeSessionsPerTeachingWeek() {
        var term = termRepository.findByTermNameAndAcademicYear("Fall 2026", "2026-27").orElseThrow();
        long expectedDates = LocalDate.of(2026, 8, 3).datesUntil(LocalDate.of(2026, 11, 19))
            .filter(date -> date.getDayOfWeek() == DayOfWeek.MONDAY
                || date.getDayOfWeek() == DayOfWeek.WEDNESDAY
                || date.getDayOfWeek() == DayOfWeek.FRIDAY)
            .count();
        assertEquals(expectedDates, sessionRepository.countByAcademicTermId(term.getId()));
    }
}

