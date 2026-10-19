package com.studentmanagement;

import com.studentmanagement.exception.ValidationException;
import com.studentmanagement.model.Attendance;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.AttendanceService;
import com.studentmanagement.service.AttendanceServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AttendanceService & Attendance Model Unit Tests")
class AttendanceServiceTest {

    private AttendanceService attendanceService;

    @BeforeEach
    void setUp() {
        attendanceService = new AttendanceServiceImpl();
        attendanceService.clear();
    }

    @Test
    @DisplayName("Should record and retrieve attendance for a student")
    void testRecordAndRetrieveAttendance() {
        LocalDate date = LocalDate.of(2026, 10, 18);
        Attendance att = new Attendance("STU-100", "Alice Smith", "Computer Science", date, "Present", "On time");

        Attendance saved = attendanceService.recordAttendance(att);
        assertNotNull(saved);
        assertEquals("Present", saved.getStatus());

        List<Attendance> history = attendanceService.getAttendanceHistory("STU-100");
        assertEquals(1, history.size());
        assertEquals("STU-100", history.get(0).getStudentId());

        List<Attendance> onDate = attendanceService.getAttendanceForDate(date);
        assertEquals(1, onDate.size());
        assertEquals("STU-100", onDate.get(0).getStudentId());
    }

    @Test
    @DisplayName("Should accurately calculate student attendance percentage")
    void testCalculateAttendancePercentage() {
        LocalDate day1 = LocalDate.of(2026, 10, 15);
        LocalDate day2 = LocalDate.of(2026, 10, 16);
        LocalDate day3 = LocalDate.of(2026, 10, 17);
        LocalDate day4 = LocalDate.of(2026, 10, 18);

        // 2 Present, 1 Late (0.5), 1 Absent (0) -> (2 + 0.5) / 4 = 2.5 / 4 = 62.5%
        attendanceService.recordAttendance(new Attendance("STU-100", day1, "Present"));
        attendanceService.recordAttendance(new Attendance("STU-100", day2, "Present"));
        attendanceService.recordAttendance(new Attendance("STU-100", day3, "Late"));
        attendanceService.recordAttendance(new Attendance("STU-100", day4, "Absent"));

        double pct = attendanceService.calculateStudentAttendancePercentage("STU-100");
        assertEquals(62.5, pct, 0.001);
    }

    @Test
    @DisplayName("Should return 100% when student has attended all sessions")
    void testPerfectAttendance() {
        attendanceService.recordAttendance(new Attendance("STU-100", LocalDate.of(2026, 10, 1), "Present"));
        attendanceService.recordAttendance(new Attendance("STU-100", LocalDate.of(2026, 10, 2), "Present"));

        double pct = attendanceService.calculateStudentAttendancePercentage("STU-100");
        assertEquals(100.0, pct, 0.001);
    }

    @Test
    @DisplayName("Should return 0.0% when no attendance records exist")
    void testNoAttendanceRecorded() {
        assertEquals(0.0, attendanceService.calculateStudentAttendancePercentage("STU-999"), 0.001);
    }

    @Test
    @DisplayName("Should correctly calculate institutional attendance percentage")
    void testInstitutionalAttendancePercentage() {
        LocalDate today = LocalDate.of(2026, 10, 18);
        // Student 1: Present (1.0)
        attendanceService.recordAttendance(new Attendance("STU-101", today, "Present"));
        // Student 2: Absent (0.0)
        attendanceService.recordAttendance(new Attendance("STU-102", today, "Absent"));

        // Overall: 1 of 2 = 50.0%
        double overall = attendanceService.calculateOverallAttendancePercentage();
        assertEquals(50.0, overall, 0.001);
    }

    @Test
    @DisplayName("Should mark all students present in bulk")
    void testMarkAllPresent() {
        LocalDate date = LocalDate.of(2026, 10, 18);
        List<Student> students = List.of(
                new Student("STU-1", "Alice", "A", "a@campus.edu", "CS", "Semester 1"),
                new Student("STU-2", "Bob", "B", "b@campus.edu", "EE", "Semester 2")
        );

        attendanceService.markAllPresent(date, students);

        List<Attendance> forDate = attendanceService.getAttendanceForDate(date);
        assertEquals(2, forDate.size());
        assertTrue(forDate.stream().allMatch(Attendance::isPresent));
    }

    @ParameterizedTest(name = "Should reject invalid attendance status: {0}")
    @ValueSource(strings = {"Unknown", "Tardy", "Skip", "HALF_DAY", ""})
    void testRejectInvalidStatus(String invalidStatus) {
        assertThrows(ValidationException.class, () -> {
            new Attendance("STU-100", LocalDate.now(), invalidStatus);
        });
    }

    @Test
    @DisplayName("Should reject null date or empty student ID")
    void testRejectNullDateOrEmptyStudentId() {
        assertThrows(ValidationException.class, () -> new Attendance("STU-100", null, "Present"));
        assertThrows(ValidationException.class, () -> new Attendance("", LocalDate.now(), "Present"));
        assertThrows(ValidationException.class, () -> new Attendance(null, LocalDate.now(), "Present"));
    }
}
