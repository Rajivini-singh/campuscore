package com.studentmanagement.service;

import com.studentmanagement.model.Student;

import java.util.List;
import java.util.Optional;

/**
 * Service interface specifying contract for student operations.
 * Demonstrates Abstraction by decoupling business rules from presentation and storage.
 */
public interface StudentService {

    /**
     * Adds a new student to the system.
     *
     * @param student the student to add
     * @return the saved student
     * @throws com.studentmanagement.exception.ValidationException if student data is invalid
     * @throws com.studentmanagement.exception.DuplicateStudentException if a student with the same ID exists
     */
    Student addStudent(Student student);

    /**
     * Retrieves an unmodifiable list of all registered students.
     *
     * @return list of students
     */
    List<Student> getAllStudents();

    /**
     * Finds a student by their unique student ID.
     *
     * @param studentId the student ID
     * @return Optional containing student if found, empty otherwise
     */
    Optional<Student> findById(String studentId);

    /**
     * Searches students by matching a query substring against student ID, name, email, or department.
     *
     * @param query search text
     * @return matching students list
     */
    List<Student> searchStudents(String query);

    /**
     * Updates an existing student's profile details.
     *
     * @param student student with updated values
     * @return updated student
     * @throws com.studentmanagement.exception.StudentNotFoundException if student does not exist
     * @throws com.studentmanagement.exception.ValidationException if updated values are invalid
     */
    Student updateStudent(Student student);

    /**
     * Deletes a student from the system by their ID.
     *
     * @param studentId the ID of the student to remove
     * @return true if removed, false otherwise
     * @throws com.studentmanagement.exception.StudentNotFoundException if student does not exist
     */
    boolean deleteStudent(String studentId);

    /**
     * Checks if a student ID is already registered.
     *
     * @param studentId the ID to verify
     * @return true if exists, false otherwise
     */
    boolean existsById(String studentId);

    /**
     * Returns the total count of registered students.
     *
     * @return count of students
     */
    int getTotalStudentCount();

    /**
     * Clears all students (useful for testing and reset operations).
     */
    void clear();
}
