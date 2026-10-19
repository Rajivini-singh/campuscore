package com.studentmanagement.service;

import com.studentmanagement.model.Attendance;
import com.studentmanagement.model.AttendanceEntry;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.SubjectMark;
import com.studentmanagement.repository.*;
import com.studentmanagement.util.SampleData;

import java.time.LocalDate;

/**
 * Service registry providing centralized access to persistent service instances.
 * Configures dependency injection across repositories and services.
 */
public final class ServiceRegistry {

    private static final StudentRepository studentRepository = new JsonFileStudentRepository();
    private static final MarksRepository marksRepository = new JsonFileMarksRepository();
    private static final AttendanceRepository attendanceRepository = new JsonFileAttendanceRepository();

    private static final StudentServiceImpl studentService = new StudentServiceImpl(studentRepository);
    private static final MarksServiceImpl marksService = new MarksServiceImpl(marksRepository, studentRepository);
    private static final AttendanceServiceImpl attendanceService = new AttendanceServiceImpl(attendanceRepository, studentRepository);

    static {
        // Wire cascading deletion dependencies
        studentService.setAssociatedRepositories(marksRepository, attendanceRepository);
    }

    private ServiceRegistry() {
        // Prevent instantiation
    }

    public static StudentService getStudentService() {
        return studentService;
    }

    public static MarksService getMarksService() {
        return marksService;
    }

    public static AttendanceService getAttendanceService() {
        return attendanceService;
    }

    public static StudentRepository getStudentRepository() {
        return studentRepository;
    }

    public static MarksRepository getMarksRepository() {
        return marksRepository;
    }

    public static AttendanceRepository getAttendanceRepository() {
        return attendanceRepository;
    }

    /**
     * Seeds initial sample records into persistent storage if all datasets are currently empty.
     */
    public static synchronized void seedSampleDataIfEmpty() {
        if (studentRepository.count() == 0) {
            for (Student s : SampleData.getSampleStudents()) {
                studentService.addStudent(s);
                for (SubjectMark m : SampleData.getSampleMarksForStudent(s.getStudentId())) {
                    m.setStudentId(s.getStudentId());
                    marksService.addMarks(m);
                }
            }
            LocalDate today = LocalDate.now();
            for (AttendanceEntry a : SampleData.getSampleAttendance(today)) {
                attendanceService.recordAttendance(a);
            }
        }
    }

    /**
     * Reloads all repositories from persistent disk storage.
     */
    public static synchronized void reloadAll() {
        studentRepository.reload();
        marksRepository.reload();
        attendanceRepository.reload();
    }

    /**
     * Clears all repositories in memory and on disk.
     */
    public static synchronized void clearAll() {
        studentRepository.clear();
        marksRepository.clear();
        attendanceRepository.clear();
    }
}
