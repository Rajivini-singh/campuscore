package com.studentmanagement;

import com.studentmanagement.exception.DuplicateStudentException;
import com.studentmanagement.exception.StudentNotFoundException;
import com.studentmanagement.exception.ValidationException;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.service.StudentServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StudentService & Student Model Unit Tests")
class StudentServiceTest {

    private StudentService studentService;

    @BeforeEach
    void setUp() {
        studentService = new StudentServiceImpl();
        studentService.clear();
    }

    @Test
    @DisplayName("Should add a valid student successfully")
    void testAddStudentSuccess() {
        Student student = new Student("STU-100", "Alice", "Smith", "alice.smith@campus.edu", "Computer Science", "Semester 1");
        Student saved = studentService.addStudent(student);

        assertNotNull(saved);
        assertEquals("STU-100", saved.getStudentId());
        assertEquals(1, studentService.getTotalStudentCount());
        assertTrue(studentService.existsById("STU-100"));
    }

    @Test
    @DisplayName("Should prevent duplicate student IDs by throwing DuplicateStudentException")
    void testPreventDuplicateStudentId() {
        Student s1 = new Student("STU-100", "Alice", "Smith", "alice.smith@campus.edu", "Computer Science", "Semester 1");
        Student s2 = new Student("STU-100", "Bob", "Jones", "bob.jones@campus.edu", "Electrical Engineering", "Semester 2");

        studentService.addStudent(s1);

        DuplicateStudentException ex = assertThrows(DuplicateStudentException.class, () -> studentService.addStudent(s2));
        assertEquals("STU-100", ex.getStudentId());
        assertEquals(1, studentService.getTotalStudentCount());
    }

    @Test
    @DisplayName("Should update an existing student's details")
    void testUpdateStudentSuccess() {
        Student s = new Student("STU-100", "Alice", "Smith", "alice.smith@campus.edu", "Computer Science", "Semester 1");
        studentService.addStudent(s);

        s.setLastName("Johnson");
        s.setDepartment("Information Technology");
        s.setSemester("Semester 2");

        Student updated = studentService.updateStudent(s);
        assertEquals("Johnson", updated.getLastName());
        assertEquals("Information Technology", updated.getDepartment());
        assertEquals("Semester 2", updated.getSemester());

        Optional<Student> retrieved = studentService.findById("STU-100");
        assertTrue(retrieved.isPresent());
        assertEquals("Johnson", retrieved.get().getLastName());
    }

    @Test
    @DisplayName("Should throw StudentNotFoundException when updating non-existent student")
    void testUpdateNonExistentStudent() {
        Student nonExistent = new Student("STU-999", "Ghost", "User", "ghost@campus.edu", "Civil Engineering", "Semester 4");
        assertThrows(StudentNotFoundException.class, () -> studentService.updateStudent(nonExistent));
    }

    @Test
    @DisplayName("Should delete a student successfully")
    void testDeleteStudentSuccess() {
        Student s = new Student("STU-100", "Alice", "Smith", "alice.smith@campus.edu", "Computer Science", "Semester 1");
        studentService.addStudent(s);
        assertEquals(1, studentService.getTotalStudentCount());

        boolean deleted = studentService.deleteStudent("STU-100");
        assertTrue(deleted);
        assertEquals(0, studentService.getTotalStudentCount());
        assertFalse(studentService.existsById("STU-100"));
    }

    @Test
    @DisplayName("Should throw StudentNotFoundException when deleting non-existent student")
    void testDeleteNonExistentStudent() {
        assertThrows(StudentNotFoundException.class, () -> studentService.deleteStudent("STU-999"));
    }

    @Test
    @DisplayName("Should search students by ID, Name, and Department accurately")
    void testSearchStudents() {
        studentService.addStudent(new Student("STU-101", "Emma", "Watson", "emma.watson@campus.edu", "Computer Science", "Semester 3"));
        studentService.addStudent(new Student("STU-102", "John", "Doe", "john.doe@campus.edu", "Mechanical Engineering", "Semester 2"));
        studentService.addStudent(new Student("STU-103", "Emma", "Stone", "emma.stone@campus.edu", "Business Administration", "Semester 4"));

        // Search by first name
        List<Student> emmas = studentService.searchStudents("Emma");
        assertEquals(2, emmas.size());

        // Search by ID
        List<Student> byId = studentService.searchStudents("102");
        assertEquals(1, byId.size());
        assertEquals("John Doe", byId.get(0).getFullName());

        // Search by department
        List<Student> cs = studentService.searchStudents("Computer Science");
        assertEquals(1, cs.size());
        assertEquals("STU-101", cs.get(0).getStudentId());

        // Search with empty query returns all
        assertEquals(3, studentService.searchStudents("").size());
    }

    @ParameterizedTest(name = "Should reject invalid email format: {0}")
    @ValueSource(strings = {"invalid-email", "test@", "@domain.com", "user@domain", "user@.com"})
    void testInvalidEmailRejection(String invalidEmail) {
        assertThrows(ValidationException.class, () -> {
            new Student("STU-1", "Test", "User", invalidEmail, "Computer Science", "Semester 1");
        });
    }

    @ParameterizedTest(name = "Should reject invalid semester: {0}")
    @ValueSource(strings = {"Semester 0", "Semester 9", "Semester 12", "Fall", "Year 1", ""})
    void testInvalidSemesterRejection(String invalidSemester) {
        assertThrows(ValidationException.class, () -> {
            new Student("STU-1", "Test", "User", "test@campus.edu", "Computer Science", invalidSemester);
        });
    }

    @Test
    @DisplayName("Should reject empty required fields")
    void testEmptyRequiredFields() {
        // Empty student ID
        assertThrows(ValidationException.class, () -> new Student("", "First", "Last", "test@campus.edu", "CS", "Semester 1"));

        // Empty first name
        assertThrows(ValidationException.class, () -> new Student("STU-1", "", "Last", "test@campus.edu", "CS", "Semester 1"));

        // Empty last name
        assertThrows(ValidationException.class, () -> new Student("STU-1", "First", "", "test@campus.edu", "CS", "Semester 1"));

        // Empty department
        assertThrows(ValidationException.class, () -> new Student("STU-1", "First", "Last", "test@campus.edu", "", "Semester 1"));

        // Null student entity
        assertThrows(ValidationException.class, () -> studentService.addStudent(null));
    }
}
