package com.studentmanagement.service;

import com.studentmanagement.model.Marks;

import java.util.List;

/**
 * Service interface specifying contract for course marks and academic evaluations.
 * Demonstrates Abstraction by isolating grading algorithms and storage.
 */
public interface MarksService {

    /**
     * Adds an evaluation mark record for a student.
     *
     * @param marks the marks record
     * @return the saved marks record
     * @throws com.studentmanagement.exception.ValidationException if marks parameters are invalid
     */
    Marks addMarks(Marks marks);

    /**
     * Updates an existing marks evaluation for a student.
     *
     * @param marks marks with updated score or details
     * @return updated marks
     * @throws com.studentmanagement.exception.ValidationException if score or data is invalid
     */
    Marks updateMarks(Marks marks);

    /**
     * Retrieves all marks recorded for a specific student.
     *
     * @param studentId the student ID
     * @return list of marks recorded for the student
     */
    List<Marks> getMarksForStudent(String studentId);

    /**
     * Calculates the cumulative average percentage for a specific student across all subjects.
     *
     * @param studentId the student ID
     * @return average score percentage, or 0.0 if no marks recorded
     */
    double calculateAverageMarks(String studentId);

    /**
     * Calculates the institutional average score across all student evaluations.
     *
     * @return institutional average percentage
     */
    double calculateInstitutionalAverage();

    /**
     * Determines overall grade letter based on an average percentage.
     *
     * @param averagePercentage the percentage
     * @return grade letter (A+, A, B+, B, C, D, F)
     */
    String determineOverallGrade(double averagePercentage);

    /**
     * Deletes a mark record for a student.
     *
     * @param studentId student ID
     * @param subjectCode subject code
     * @return true if removed, false otherwise
     */
    boolean deleteMarks(String studentId, String subjectCode);

    /**
     * Deletes all marks for a student (e.g., when a student is deleted).
     *
     * @param studentId student ID
     */
    void deleteAllMarksForStudent(String studentId);

    /**
     * Clears all recorded marks.
     */
    void clear();
}
