package com.studentmanagement.repository;

import com.studentmanagement.model.Student;

import java.util.List;

/**
 * Repository interface for Student persistence operations.
 */
public interface StudentRepository extends Repository<Student, String> {

    /**
     * Searches students by matching substring against ID, name, email, or department.
     *
     * @param query search text
     * @return matching students
     */
    List<Student> search(String query);
}
