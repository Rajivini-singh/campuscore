package com.studentmanagement;

import com.studentmanagement.model.Student;
import com.studentmanagement.repository.JsonFileAttendanceRepository;
import com.studentmanagement.repository.JsonFileMarksRepository;
import com.studentmanagement.repository.JsonFileStudentRepository;
import com.studentmanagement.service.AttendanceServiceImpl;
import com.studentmanagement.service.MarksServiceImpl;
import com.studentmanagement.service.StudentServiceImpl;
import com.studentmanagement.util.DemoDataSeeder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DemoDataSeeder Verification Tests")
class DemoDataSeederTest {

    @Test
    @DisplayName("Should successfully seed demo students, marks, and attendance records")
    void testSeedDemoDataSuccess(@TempDir Path tempDir) {
        JsonFileStudentRepository studentRepo = new JsonFileStudentRepository(tempDir.resolve("students.json"));
        JsonFileMarksRepository marksRepo = new JsonFileMarksRepository(tempDir.resolve("marks.json"));
        JsonFileAttendanceRepository attRepo = new JsonFileAttendanceRepository(tempDir.resolve("attendance.json"));

        StudentServiceImpl studentService = new StudentServiceImpl(studentRepo);
        MarksServiceImpl marksService = new MarksServiceImpl(marksRepo, studentRepo);
        AttendanceServiceImpl attendanceService = new AttendanceServiceImpl(attRepo, studentRepo);
        studentService.setAssociatedRepositories(marksRepo, attRepo);

        DemoDataSeeder.SeederResult result1 = DemoDataSeeder.seedDemoData(studentService, marksService, attendanceService);

        assertEquals(5, result1.studentsAdded());
        assertEquals(0, result1.studentsSkipped());
        assertTrue(result1.marksAdded() > 0);
        assertTrue(result1.attendanceAdded() > 0);

        assertEquals(5, studentRepo.count());
        assertTrue(studentRepo.existsById("STU-1001"));
        assertTrue(studentRepo.existsById("STU-1005"));

        // Seeding a second time must NOT duplicate records
        DemoDataSeeder.SeederResult result2 = DemoDataSeeder.seedDemoData(studentService, marksService, attendanceService);
        assertEquals(0, result2.studentsAdded());
        assertEquals(5, result2.studentsSkipped());
        assertEquals(0, result2.marksAdded());
        assertEquals(0, result2.attendanceAdded());

        // Count must remain unchanged
        assertEquals(5, studentRepo.count());
    }

    @Test
    @DisplayName("Should preserve existing user records when seeding demo data")
    void testPreserveExistingUserRecords(@TempDir Path tempDir) {
        JsonFileStudentRepository studentRepo = new JsonFileStudentRepository(tempDir.resolve("students.json"));
        JsonFileMarksRepository marksRepo = new JsonFileMarksRepository(tempDir.resolve("marks.json"));
        JsonFileAttendanceRepository attRepo = new JsonFileAttendanceRepository(tempDir.resolve("attendance.json"));

        StudentServiceImpl studentService = new StudentServiceImpl(studentRepo);
        MarksServiceImpl marksService = new MarksServiceImpl(marksRepo, studentRepo);
        AttendanceServiceImpl attendanceService = new AttendanceServiceImpl(attRepo, studentRepo);

        // Pre-existing student
        Student existing = new Student("STU-9999", "PreExisting", "User", "pre@campus.edu", "Computer Science", "Semester 1");
        studentService.addStudent(existing);

        DemoDataSeeder.SeederResult result = DemoDataSeeder.seedDemoData(studentService, marksService, attendanceService);

        assertEquals(5, result.studentsAdded());
        assertEquals(6, studentRepo.count());
        assertTrue(studentRepo.existsById("STU-9999"));
        assertEquals("PreExisting", studentRepo.findById("STU-9999").get().getFirstName());
    }
}
