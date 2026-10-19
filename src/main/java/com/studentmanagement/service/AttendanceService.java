package com.studentmanagement.service;

import com.studentmanagement.model.Attendance;
import com.studentmanagement.model.Student;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface specifying contract for student attendance operations.
 * Demonstrates Abstraction by separating roll-call tracking and statistical computations.
 */
public interface AttendanceService {

    /**
     * Records or updates a daily attendance record for a student.
     *
     * @param attendance the attendance record
     * @return the saved attendance record
     * @throws com.studentmanagement.exception.ValidationException if attendance data is invalid
     */
    Attendance recordAttendance(Attendance attendance);

    /**
     * Updates an existing attendance record.
     *
     * @param attendance updated attendance
     * @return updated attendance
     */
    Attendance updateAttendance(Attendance attendance);

    /**
     * Retrieves the complete attendance history for a specific student.
     *
     * @param studentId student ID
     * @return list of attendance records for the student
     */
    List<Attendance> getAttendanceHistory(String studentId);

    /**
     * Retrieves all student attendance records for a specific date.
     *
     * @param date the date
     * @return list of attendance records on that date
     */
    List<Attendance> getAttendanceForDate(LocalDate date);

    /**
     * Calculates the attendance percentage for an individual student.
     * Formula: ((Present Count + 0.5 * Late Count) / Total Recorded Sessions) * 100
     *
     * @param studentId student ID
     * @return attendance percentage (0.0 to 100.0)
     */
    double calculateStudentAttendancePercentage(String studentId);

    /**
     * Calculates the institutional attendance percentage across all recorded sessions.
     *
     * @return overall attendance percentage
     */
    double calculateOverallAttendancePercentage();

    /**
     * Records attendance as 'Present' for all specified students on a given date.
     *
     * @param date target date
     * @param students list of students
     */
    void markAllPresent(LocalDate date, List<Student> students);

    /**
     * Deletes all attendance records for a student (e.g. upon student deletion).
     *
     * @param studentId student ID
     */
    void deleteAllAttendanceForStudent(String studentId);

    /**
     * Clears all attendance records.
     */
    void clear();
}
