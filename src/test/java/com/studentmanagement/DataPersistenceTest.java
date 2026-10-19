package com.studentmanagement;

import com.studentmanagement.exception.DataPersistenceException;
import com.studentmanagement.exception.DuplicateStudentException;
import com.studentmanagement.exception.StudentNotFoundException;
import com.studentmanagement.exception.ValidationException;
import com.studentmanagement.model.Attendance;
import com.studentmanagement.model.Marks;
import com.studentmanagement.model.Student;
import com.studentmanagement.repository.JsonFileAttendanceRepository;
import com.studentmanagement.repository.JsonFileMarksRepository;
import com.studentmanagement.repository.JsonFileStudentRepository;
import com.studentmanagement.service.AttendanceServiceImpl;
import com.studentmanagement.service.MarksServiceImpl;
import com.studentmanagement.service.StudentServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Phase 3: File-based Data Persistence & Integrity Tests")
class DataPersistenceTest {

    @Test
    @DisplayName("1. App Restart Persistence: Data reloads cleanly across new repository instances")
    void testAppRestartPersistence(@TempDir Path tempDir) {
        Path studentFile = tempDir.resolve("students.json");
        Path marksFile = tempDir.resolve("marks.json");
        Path attFile = tempDir.resolve("attendance.json");

        // First session: Save data
        JsonFileStudentRepository studentRepo1 = new JsonFileStudentRepository(studentFile);
        JsonFileMarksRepository marksRepo1 = new JsonFileMarksRepository(marksFile);
        JsonFileAttendanceRepository attRepo1 = new JsonFileAttendanceRepository(attFile);

        Student student = new Student("STU-101", "Ada", "Lovelace", "ada@campus.edu", "Computer Science", "Semester 1");
        studentRepo1.save(student);

        Marks mark = new Marks("STU-101", "CS101", "Intro to CS", "Midterm", 95.0, 100.0);
        marksRepo1.save(mark);

        Attendance att = new Attendance("STU-101", "Ada Lovelace", "Computer Science", LocalDate.of(2026, 10, 18), "Present", "On time");
        attRepo1.save(att);

        // Verify files exist on disk
        assertTrue(Files.exists(studentFile), "students.json must exist on disk");
        assertTrue(Files.exists(marksFile), "marks.json must exist on disk");
        assertTrue(Files.exists(attFile), "attendance.json must exist on disk");

        // Second session: Simulate app restart by instantiating brand new repositories
        JsonFileStudentRepository studentRepo2 = new JsonFileStudentRepository(studentFile);
        JsonFileMarksRepository marksRepo2 = new JsonFileMarksRepository(marksFile);
        JsonFileAttendanceRepository attRepo2 = new JsonFileAttendanceRepository(attFile);

        assertEquals(1, studentRepo2.count());
        Optional<Student> reloadedStudent = studentRepo2.findById("STU-101");
        assertTrue(reloadedStudent.isPresent());
        assertEquals("Ada", reloadedStudent.get().getFirstName());
        assertEquals("Lovelace", reloadedStudent.get().getLastName());
        assertEquals("ada@campus.edu", reloadedStudent.get().getEmail());

        List<Marks> reloadedMarks = marksRepo2.findByStudentId("STU-101");
        assertEquals(1, reloadedMarks.size());
        assertEquals("CS101", reloadedMarks.get(0).getSubjectCode());
        assertEquals(95.0, reloadedMarks.get(0).getScore());

        List<Attendance> reloadedAtt = attRepo2.findByStudentId("STU-101");
        assertEquals(1, reloadedAtt.size());
        assertEquals("Present", reloadedAtt.get(0).getStatus());
        assertEquals(LocalDate.of(2026, 10, 18), reloadedAtt.get(0).getDate());
    }

    @Test
    @DisplayName("2. Missing Files: Gracefully initializes empty repository without throwing errors")
    void testMissingStorageFilesInitialization(@TempDir Path tempDir) {
        Path nonExistentStudentFile = tempDir.resolve("non_existent_students.json");
        Path nonExistentMarksFile = tempDir.resolve("non_existent_marks.json");
        Path nonExistentAttFile = tempDir.resolve("non_existent_attendance.json");

        assertFalse(Files.exists(nonExistentStudentFile));

        JsonFileStudentRepository studentRepo = new JsonFileStudentRepository(nonExistentStudentFile);
        JsonFileMarksRepository marksRepo = new JsonFileMarksRepository(nonExistentMarksFile);
        JsonFileAttendanceRepository attRepo = new JsonFileAttendanceRepository(nonExistentAttFile);

        assertEquals(0, studentRepo.count());
        assertTrue(studentRepo.findAll().isEmpty());
        assertEquals(0, marksRepo.count());
        assertTrue(marksRepo.findAll().isEmpty());
        assertEquals(0, attRepo.count());
        assertTrue(attRepo.findAll().isEmpty());
    }

    @Test
    @DisplayName("3. Corrupted / Malformed JSON: Throws DataPersistenceException")
    void testMalformedJsonHandling(@TempDir Path tempDir) throws IOException {
        Path corruptedFile = tempDir.resolve("corrupted_students.json");
        Files.writeString(corruptedFile, "{ this is invalid json content !!! ]");

        DataPersistenceException ex = assertThrows(DataPersistenceException.class, () -> {
            new JsonFileStudentRepository(corruptedFile);
        });

        assertTrue(ex.getMessage().contains("Failed to parse") || ex.getMessage().contains("read"));
    }

    @Test
    @DisplayName("4. Cascading Deletion: Deleting a student deletes their marks and attendance records")
    void testCascadingDeletion(@TempDir Path tempDir) {
        Path studentFile = tempDir.resolve("students.json");
        Path marksFile = tempDir.resolve("marks.json");
        Path attFile = tempDir.resolve("attendance.json");

        JsonFileStudentRepository studentRepo = new JsonFileStudentRepository(studentFile);
        JsonFileMarksRepository marksRepo = new JsonFileMarksRepository(marksFile);
        JsonFileAttendanceRepository attRepo = new JsonFileAttendanceRepository(attFile);

        StudentServiceImpl studentService = new StudentServiceImpl(studentRepo);
        studentService.setAssociatedRepositories(marksRepo, attRepo);

        // Add 2 students
        Student s1 = new Student("STU-1", "Alice", "Wong", "alice@campus.edu", "Engineering", "Semester 1");
        Student s2 = new Student("STU-2", "Bob", "Miller", "bob@campus.edu", "Engineering", "Semester 1");
        studentService.addStudent(s1);
        studentService.addStudent(s2);

        // Add marks for both
        marksRepo.save(new Marks("STU-1", "MATH101", "Calculus", "Midterm", 88.0, 100.0));
        marksRepo.save(new Marks("STU-1", "PHY101", "Physics", "Midterm", 92.0, 100.0));
        marksRepo.save(new Marks("STU-2", "MATH101", "Calculus", "Midterm", 75.0, 100.0));

        // Add attendance for both
        attRepo.save(new Attendance("STU-1", "Alice Wong", "Engineering", LocalDate.now(), "Present", "On time"));
        attRepo.save(new Attendance("STU-2", "Bob Miller", "Engineering", LocalDate.now(), "Present", "On time"));

        assertEquals(2, studentRepo.count());
        assertEquals(3, marksRepo.count());
        assertEquals(2, attRepo.count());

        // Delete student 1
        boolean deleted = studentService.deleteStudent("STU-1");
        assertTrue(deleted);

        // Verify student 1 deleted, student 2 remains
        assertEquals(1, studentRepo.count());
        assertFalse(studentRepo.existsById("STU-1"));
        assertTrue(studentRepo.existsById("STU-2"));

        // Verify cascading marks deletion
        List<Marks> s1Marks = marksRepo.findByStudentId("STU-1");
        assertTrue(s1Marks.isEmpty(), "STU-1 marks must be deleted");
        List<Marks> s2Marks = marksRepo.findByStudentId("STU-2");
        assertEquals(1, s2Marks.size(), "STU-2 marks must remain intact");

        // Verify cascading attendance deletion
        List<Attendance> s1Att = attRepo.findByStudentId("STU-1");
        assertTrue(s1Att.isEmpty(), "STU-1 attendance must be deleted");
        List<Attendance> s2Att = attRepo.findByStudentId("STU-2");
        assertEquals(1, s2Att.size(), "STU-2 attendance must remain intact");
    }

    @Test
    @DisplayName("5. Referential Integrity: Disallow saving marks or attendance for non-existent students")
    void testReferentialIntegrityEnforced(@TempDir Path tempDir) {
        Path studentFile = tempDir.resolve("students.json");
        Path marksFile = tempDir.resolve("marks.json");
        Path attFile = tempDir.resolve("attendance.json");

        JsonFileStudentRepository studentRepo = new JsonFileStudentRepository(studentFile);
        JsonFileMarksRepository marksRepo = new JsonFileMarksRepository(marksFile);
        JsonFileAttendanceRepository attRepo = new JsonFileAttendanceRepository(attFile);

        MarksServiceImpl marksService = new MarksServiceImpl(marksRepo, studentRepo);
        AttendanceServiceImpl attendanceService = new AttendanceServiceImpl(attRepo, studentRepo);

        Marks orphanMark = new Marks("NON-EXISTENT", "CS101", "Programming", "Final", 80.0, 100.0);
        assertThrows(StudentNotFoundException.class, () -> marksService.addMarks(orphanMark));

        Attendance orphanAtt = new Attendance("NON-EXISTENT", "Unknown", "None", LocalDate.now(), "Present", "");
        assertThrows(StudentNotFoundException.class, () -> attendanceService.recordAttendance(orphanAtt));
    }

    @Test
    @DisplayName("6. Duplicate Attendance: Records for same student and date are updated rather than duplicated")
    void testDuplicateAttendanceUpdatedNotDuplicated(@TempDir Path tempDir) {
        Path attFile = tempDir.resolve("attendance.json");
        JsonFileAttendanceRepository attRepo = new JsonFileAttendanceRepository(attFile);
        AttendanceServiceImpl attendanceService = new AttendanceServiceImpl(attRepo, null);

        LocalDate testDate = LocalDate.of(2026, 10, 18);
        Attendance att1 = new Attendance("STU-300", "Charlie Brown", "Business", testDate, "Present", "Morning lecture");
        attendanceService.recordAttendance(att1);

        assertEquals(1, attRepo.count());
        assertEquals("Present", attRepo.findByStudentId("STU-300").get(0).getStatus());

        // Update status for the same student on the same date
        Attendance att2 = new Attendance("STU-300", "Charlie Brown", "Business", testDate, "Late", "Delayed traffic");
        attendanceService.recordAttendance(att2);

        // Count must still be 1, but status must be updated to Late
        assertEquals(1, attRepo.count());
        List<Attendance> records = attRepo.findByStudentId("STU-300");
        assertEquals(1, records.size());
        assertEquals("Late", records.get(0).getStatus());
        assertEquals("Delayed traffic", records.get(0).getRemarks());
    }
}
