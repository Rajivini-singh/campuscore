package com.studentmanagement.service;

import com.studentmanagement.exception.StudentNotFoundException;
import com.studentmanagement.exception.ValidationException;
import com.studentmanagement.model.Attendance;
import com.studentmanagement.model.Student;
import com.studentmanagement.repository.AttendanceRepository;
import com.studentmanagement.repository.JsonFileAttendanceRepository;
import com.studentmanagement.repository.StudentRepository;

import java.time.LocalDate;
import java.util.*;

/**
 * Concrete implementation of AttendanceService backed by persistent AttendanceRepository.
 * Manages daily roll-call records, duplicate prevention per student-date, and percentage calculations.
 */
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository repository;
    private StudentRepository studentRepository;

    public AttendanceServiceImpl() {
        this(new JsonFileAttendanceRepository());
    }

    public AttendanceServiceImpl(AttendanceRepository repository) {
        this.repository = Objects.requireNonNull(repository, "AttendanceRepository must not be null.");
    }

    public AttendanceServiceImpl(AttendanceRepository repository, StudentRepository studentRepository) {
        this.repository = Objects.requireNonNull(repository, "AttendanceRepository must not be null.");
        this.studentRepository = studentRepository;
    }

    public void setStudentRepository(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public AttendanceRepository getRepository() {
        return repository;
    }

    @Override
    public synchronized Attendance recordAttendance(Attendance attendance) {
        if (attendance == null) {
            throw new ValidationException("attendance", "Attendance entity cannot be null.");
        }
        String studentId = attendance.getStudentId();
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new ValidationException("studentId", "Student ID is required for recording attendance.");
        }

        // Validate referential integrity: student must exist
        if (studentRepository != null && !studentRepository.existsById(studentId.trim())) {
            throw new StudentNotFoundException(studentId.trim());
        }

        return repository.save(attendance);
    }

    @Override
    public synchronized Attendance updateAttendance(Attendance attendance) {
        return recordAttendance(attendance);
    }

    @Override
    public synchronized List<Attendance> getAttendanceHistory(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return repository.findByStudentId(studentId.trim());
    }

    @Override
    public synchronized List<Attendance> getAttendanceForDate(LocalDate date) {
        if (date == null) {
            return Collections.emptyList();
        }
        return repository.findByDate(date);
    }

    @Override
    public synchronized double calculateStudentAttendancePercentage(String studentId) {
        List<Attendance> history = getAttendanceHistory(studentId);
        if (history.isEmpty()) {
            return 0.0;
        }

        int present = 0;
        int lateOrExcused = 0;

        for (Attendance a : history) {
            String s = a.getStatus();
            if ("Present".equalsIgnoreCase(s)) {
                present++;
            } else if ("Late".equalsIgnoreCase(s) || "Excused".equalsIgnoreCase(s)) {
                lateOrExcused++;
            }
        }

        double score = present + (0.5 * lateOrExcused);
        return (score / history.size()) * 100.0;
    }

    @Override
    public synchronized double calculateOverallAttendancePercentage() {
        List<Attendance> allRecords = repository.findAll();
        if (allRecords.isEmpty()) {
            return 0.0;
        }

        double totalWeightedPresent = 0.0;
        for (Attendance a : allRecords) {
            String s = a.getStatus();
            if ("Present".equalsIgnoreCase(s)) {
                totalWeightedPresent += 1.0;
            } else if ("Late".equalsIgnoreCase(s) || "Excused".equalsIgnoreCase(s)) {
                totalWeightedPresent += 0.5;
            }
        }

        return (totalWeightedPresent / allRecords.size()) * 100.0;
    }

    @Override
    public synchronized void markAllPresent(LocalDate date, List<Student> students) {
        if (date == null || students == null) return;
        for (Student s : students) {
            Attendance att = new Attendance(
                    s.getStudentId(),
                    s.getFullName(),
                    s.getDepartment(),
                    date,
                    "Present",
                    "Marked present in roll-call"
            );
            recordAttendance(att);
        }
    }

    @Override
    public synchronized void deleteAllAttendanceForStudent(String studentId) {
        repository.deleteByStudentId(studentId);
    }

    @Override
    public synchronized void clear() {
        repository.clear();
    }
}
