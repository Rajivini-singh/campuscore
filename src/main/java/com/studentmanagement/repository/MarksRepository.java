package com.studentmanagement.repository;

import com.studentmanagement.model.Marks;

import java.util.List;

/**
 * Repository interface for Marks persistence operations.
 */
public interface MarksRepository extends Repository<Marks, String> {

    /**
     * Retrieves all marks recorded for a specific student.
     *
     * @param studentId the student ID
     * @return list of marks
     */
    List<Marks> findByStudentId(String studentId);

    /**
     * Deletes marks for a student by subject code.
     *
     * @param studentId student ID
     * @param subjectCode subject code
     * @return true if deleted, false otherwise
     */
    boolean deleteByStudentIdAndSubjectCode(String studentId, String subjectCode);

    /**
     * Deletes all marks associated with a student.
     *
     * @param studentId student ID
     */
    void deleteByStudentId(String studentId);
}
