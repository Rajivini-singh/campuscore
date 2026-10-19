package com.studentmanagement;

import com.studentmanagement.exception.ValidationException;
import com.studentmanagement.model.Marks;
import com.studentmanagement.service.MarksService;
import com.studentmanagement.service.MarksServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("MarksService & Marks Model Unit Tests")
class MarksServiceTest {

    private MarksService marksService;

    @BeforeEach
    void setUp() {
        marksService = new MarksServiceImpl();
        marksService.clear();
    }

    @Test
    @DisplayName("Should add and retrieve marks for a student successfully")
    void testAddAndRetrieveMarks() {
        Marks m1 = new Marks("STU-100", "CS101", "Introduction to Programming", "Midterm Exam", 85.0, 100.0);
        Marks m2 = new Marks("STU-100", "MATH101", "Calculus I", "Final Exam", 90.0, 100.0);

        marksService.addMarks(m1);
        marksService.addMarks(m2);

        List<Marks> marks = marksService.getMarksForStudent("STU-100");
        assertEquals(2, marks.size());
        assertEquals("CS101", marks.get(0).getSubjectCode());
        assertEquals("MATH101", marks.get(1).getSubjectCode());
    }

    @Test
    @DisplayName("Should correctly calculate average marks for a student")
    void testCalculateAverageMarks() {
        // 80% and 90% -> Average should be exactly 85.0%
        marksService.addMarks(new Marks("STU-100", "CS101", "Intro to CS", "Final Exam", 80.0, 100.0));
        marksService.addMarks(new Marks("STU-100", "MATH101", "Calculus", "Final Exam", 90.0, 100.0));

        double avg = marksService.calculateAverageMarks("STU-100");
        assertEquals(85.0, avg, 0.001);
        assertEquals("A", marksService.determineOverallGrade(avg));
    }

    @Test
    @DisplayName("Should return 0.0 average when student has no marks")
    void testCalculateAverageNoMarks() {
        double avg = marksService.calculateAverageMarks("STU-999");
        assertEquals(0.0, avg, 0.001);
    }

    @Test
    @DisplayName("Should correctly calculate institutional average across all students")
    void testInstitutionalAverage() {
        // Student 1: 80%
        marksService.addMarks(new Marks("STU-101", "CS101", "CS", "Final", 80.0, 100.0));
        // Student 2: 100%
        marksService.addMarks(new Marks("STU-102", "CS101", "CS", "Final", 100.0, 100.0));

        double instAvg = marksService.calculateInstitutionalAverage();
        assertEquals(90.0, instAvg, 0.001);
    }

    @Test
    @DisplayName("Should correctly assign letter grades across percentage bands")
    void testGradeCalculations() {
        assertEquals("A+", Marks.calculateGradeLetter(95.0));
        assertEquals("A+", Marks.calculateGradeLetter(90.0));
        assertEquals("A", Marks.calculateGradeLetter(85.0));
        assertEquals("A", Marks.calculateGradeLetter(80.0));
        assertEquals("B+", Marks.calculateGradeLetter(78.0));
        assertEquals("B", Marks.calculateGradeLetter(72.0));
        assertEquals("C", Marks.calculateGradeLetter(65.0));
        assertEquals("D", Marks.calculateGradeLetter(52.0));
        assertEquals("F", Marks.calculateGradeLetter(45.0));
        assertEquals("F", Marks.calculateGradeLetter(0.0));
    }

    @Test
    @DisplayName("Should reject negative marks score")
    void testRejectNegativeScore() {
        assertThrows(ValidationException.class, () -> {
            new Marks("STU-100", "CS101", "Intro", "Exam", -5.0, 100.0);
        });
    }

    @Test
    @DisplayName("Should reject marks score exceeding maximum score")
    void testRejectScoreExceedingMax() {
        assertThrows(ValidationException.class, () -> {
            new Marks("STU-100", "CS101", "Intro", "Exam", 105.0, 100.0);
        });
    }

    @Test
    @DisplayName("Should reject non-positive maximum score")
    void testRejectNonPositiveMaxScore() {
        assertThrows(ValidationException.class, () -> {
            new Marks("STU-100", "CS101", "Intro", "Exam", 50.0, 0.0);
        });
        assertThrows(ValidationException.class, () -> {
            new Marks("STU-100", "CS101", "Intro", "Exam", 50.0, -10.0);
        });
    }

    @Test
    @DisplayName("Should reject empty subject code or subject name")
    void testRejectEmptySubjectData() {
        assertThrows(ValidationException.class, () -> {
            new Marks("STU-100", "", "Subject Name", "Exam", 50.0, 100.0);
        });
        assertThrows(ValidationException.class, () -> {
            new Marks("STU-100", "CS101", "", "Exam", 50.0, 100.0);
        });
    }

    @Test
    @DisplayName("Should delete marks for a student")
    void testDeleteMarks() {
        marksService.addMarks(new Marks("STU-100", "CS101", "Intro", "Exam", 80.0, 100.0));
        marksService.addMarks(new Marks("STU-100", "MATH101", "Calculus", "Exam", 90.0, 100.0));

        boolean removed = marksService.deleteMarks("STU-100", "CS101");
        assertTrue(removed);

        List<Marks> remaining = marksService.getMarksForStudent("STU-100");
        assertEquals(1, remaining.size());
        assertEquals("MATH101", remaining.get(0).getSubjectCode());
    }
}
