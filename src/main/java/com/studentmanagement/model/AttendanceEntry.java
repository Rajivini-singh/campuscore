package com.studentmanagement.model;

import java.time.LocalDate;

/**
 * AttendanceEntry entity representing daily student roll-call.
 * Extends Attendance to provide backward compatibility with Phase 1 views.
 */
public class AttendanceEntry extends Attendance {

    public AttendanceEntry(String studentId, String studentName, String department, LocalDate date, String status, String remarks) {
        super(studentId, studentName, department, date, status, remarks);
    }
}
