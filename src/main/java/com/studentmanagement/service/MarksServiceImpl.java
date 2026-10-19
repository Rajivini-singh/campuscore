package com.studentmanagement.service;

import com.studentmanagement.exception.StudentNotFoundException;
import com.studentmanagement.exception.ValidationException;
import com.studentmanagement.model.Marks;
import com.studentmanagement.repository.JsonFileMarksRepository;
import com.studentmanagement.repository.MarksRepository;
import com.studentmanagement.repository.StudentRepository;

import java.util.*;

/**
 * Concrete implementation of MarksService backed by persistent MarksRepository.
 * Enforces student reference validation, scoring range checks, and GPA calculations.
 */
public class MarksServiceImpl implements MarksService {

    private final MarksRepository repository;
    private StudentRepository studentRepository;

    public MarksServiceImpl() {
        this(new JsonFileMarksRepository());
    }

    public MarksServiceImpl(MarksRepository repository) {
        this.repository = Objects.requireNonNull(repository, "MarksRepository must not be null.");
    }

    public MarksServiceImpl(MarksRepository repository, StudentRepository studentRepository) {
        this.repository = Objects.requireNonNull(repository, "MarksRepository must not be null.");
        this.studentRepository = studentRepository;
    }

    public void setStudentRepository(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public MarksRepository getRepository() {
        return repository;
    }

    @Override
    public synchronized Marks addMarks(Marks marks) {
        if (marks == null) {
            throw new ValidationException("marks", "Marks entity cannot be null.");
        }
        String studentId = marks.getStudentId();
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new ValidationException("studentId", "Student ID is required for recording marks.");
        }

        // Validate referential integrity: student must exist
        if (studentRepository != null && !studentRepository.existsById(studentId.trim())) {
            throw new StudentNotFoundException(studentId.trim());
        }

        return repository.save(marks);
    }

    @Override
    public synchronized Marks updateMarks(Marks marks) {
        return addMarks(marks);
    }

    @Override
    public synchronized List<Marks> getMarksForStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            return Collections.emptyList();
        }
        return repository.findByStudentId(studentId.trim());
    }

    @Override
    public synchronized double calculateAverageMarks(String studentId) {
        List<Marks> marks = getMarksForStudent(studentId);
        if (marks.isEmpty()) {
            return 0.0;
        }

        double totalPct = 0.0;
        for (Marks m : marks) {
            totalPct += m.getPercentage();
        }
        return totalPct / marks.size();
    }

    @Override
    public synchronized double calculateInstitutionalAverage() {
        List<Marks> allMarks = repository.findAll();
        if (allMarks.isEmpty()) {
            return 0.0;
        }

        double totalPct = 0.0;
        for (Marks m : allMarks) {
            totalPct += m.getPercentage();
        }
        return totalPct / allMarks.size();
    }

    @Override
    public String determineOverallGrade(double averagePercentage) {
        return Marks.calculateGradeLetter(averagePercentage);
    }

    @Override
    public synchronized boolean deleteMarks(String studentId, String subjectCode) {
        return repository.deleteByStudentIdAndSubjectCode(studentId, subjectCode);
    }

    @Override
    public synchronized void deleteAllMarksForStudent(String studentId) {
        repository.deleteByStudentId(studentId);
    }

    @Override
    public synchronized void clear() {
        repository.clear();
    }
}
