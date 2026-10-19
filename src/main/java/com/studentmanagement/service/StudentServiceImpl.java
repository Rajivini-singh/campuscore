package com.studentmanagement.service;

import com.studentmanagement.exception.DuplicateStudentException;
import com.studentmanagement.exception.StudentNotFoundException;
import com.studentmanagement.exception.ValidationException;
import com.studentmanagement.model.Student;
import com.studentmanagement.repository.AttendanceRepository;
import com.studentmanagement.repository.JsonFileStudentRepository;
import com.studentmanagement.repository.MarksRepository;
import com.studentmanagement.repository.StudentRepository;

import java.util.*;

/**
 * Concrete implementation of StudentService backed by persistent StudentRepository.
 * Manages student validation, duplicate checks, and cascading deletion of associated marks and attendance.
 */
public class StudentServiceImpl implements StudentService {

    private final StudentRepository repository;
    private MarksRepository marksRepository;
    private AttendanceRepository attendanceRepository;

    public StudentServiceImpl() {
        this(new JsonFileStudentRepository());
    }

    public StudentServiceImpl(StudentRepository repository) {
        this.repository = Objects.requireNonNull(repository, "StudentRepository must not be null.");
    }

    public void setAssociatedRepositories(MarksRepository marksRepository, AttendanceRepository attendanceRepository) {
        this.marksRepository = marksRepository;
        this.attendanceRepository = attendanceRepository;
    }

    public StudentRepository getRepository() {
        return repository;
    }

    @Override
    public synchronized Student addStudent(Student student) {
        if (student == null) {
            throw new ValidationException("student", "Student entity cannot be null.");
        }
        String id = student.getStudentId();
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("studentId", "Student ID cannot be empty.");
        }

        if (repository.existsById(id.trim())) {
            throw new DuplicateStudentException(id.trim());
        }

        return repository.save(student);
    }

    @Override
    public synchronized List<Student> getAllStudents() {
        return repository.findAll();
    }

    @Override
    public synchronized Optional<Student> findById(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return Optional.empty();
        }
        return repository.findById(studentId.trim());
    }

    @Override
    public synchronized List<Student> searchStudents(String query) {
        return repository.search(query);
    }

    @Override
    public synchronized Student updateStudent(Student student) {
        if (student == null) {
            throw new ValidationException("student", "Student entity cannot be null.");
        }
        String id = student.getStudentId();
        if (id == null || id.trim().isEmpty()) {
            throw new ValidationException("studentId", "Student ID cannot be empty.");
        }

        if (!repository.existsById(id.trim())) {
            throw new StudentNotFoundException(id.trim());
        }

        return repository.save(student);
    }

    @Override
    public synchronized boolean deleteStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new ValidationException("studentId", "Student ID cannot be empty.");
        }
        String id = studentId.trim();
        if (!repository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }

        // Cascading deletion policy: clean up associated marks and attendance to prevent orphaned records
        if (marksRepository != null) {
            marksRepository.deleteByStudentId(id);
        }
        if (attendanceRepository != null) {
            attendanceRepository.deleteByStudentId(id);
        }

        return repository.deleteById(id);
    }

    @Override
    public synchronized boolean existsById(String studentId) {
        return studentId != null && repository.existsById(studentId.trim());
    }

    @Override
    public synchronized int getTotalStudentCount() {
        return (int) repository.count();
    }

    @Override
    public synchronized void clear() {
        repository.clear();
        if (marksRepository != null) {
            marksRepository.clear();
        }
        if (attendanceRepository != null) {
            attendanceRepository.clear();
        }
    }
}
