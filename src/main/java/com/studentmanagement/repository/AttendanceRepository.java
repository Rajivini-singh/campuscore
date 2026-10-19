package com.studentmanagement.repository;

import com.studentmanagement.model.Attendance;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for Attendance persistence operations.
 */
public interface AttendanceRepository extends Repository<Attendance, String> {

    /**
     * Retrieves all attendance records for a specific student.
     *
     * @param studentId the student ID
     * @return list of attendance records
     */
    List<Attendance> findByStudentId(String studentId);

    /**
     * Retrieves all attendance records for a specific date.
     *
     * @param date the date
     * @return list of attendance records on that date
     */
    List<Attendance> findByDate(LocalDate date);

    /**
     * Deletes all attendance records associated with a student.
     *
     * @param studentId student ID
     */
    void deleteByStudentId(String studentId);
}
