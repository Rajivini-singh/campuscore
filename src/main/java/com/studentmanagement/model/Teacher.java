package com.studentmanagement.model;

import com.studentmanagement.exception.ValidationException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Concrete entity representing a faculty teacher in the institution.
 * Demonstrates Inheritance (extends Person) and Polymorphism.
 */
public class Teacher extends Person {

    private String department;
    private String specialization;
    private final List<String> assignedCourses = new ArrayList<>();

    public Teacher(String employeeId, String firstName, String lastName, String email,
                   String department, String specialization) {
        super(employeeId, firstName, lastName, email);
        setDepartment(department);
        setSpecialization(specialization);
    }

    // ==========================================
    // Polymorphic Method Implementations
    // ==========================================

    @Override
    public String getRole() {
        return "Teacher";
    }

    @Override
    public String getDetails() {
        return String.format("Teacher [ID: %s, Name: %s, Dept: %s, Specialization: %s, Courses: %d]",
                getEmployeeId(), getFullName(), department, specialization, assignedCourses.size());
    }

    // ==========================================
    // Encapsulation & Validations
    // ==========================================

    public String getEmployeeId() {
        return getId();
    }

    public void setEmployeeId(String employeeId) {
        setId(employeeId);
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new ValidationException("department", "Department cannot be empty.");
        }
        this.department = department.trim();
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization != null ? specialization.trim() : "";
    }

    public List<String> getAssignedCourses() {
        return Collections.unmodifiableList(assignedCourses);
    }

    public void assignCourse(String courseCode) {
        if (courseCode != null && !courseCode.trim().isEmpty() && !assignedCourses.contains(courseCode.trim())) {
            assignedCourses.add(courseCode.trim());
        }
    }

    public void removeCourse(String courseCode) {
        if (courseCode != null) {
            assignedCourses.remove(courseCode.trim());
        }
    }
}
