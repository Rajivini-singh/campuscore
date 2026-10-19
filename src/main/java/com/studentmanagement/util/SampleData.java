package com.studentmanagement.util;

import com.studentmanagement.model.AttendanceEntry;
import com.studentmanagement.model.Student;
import com.studentmanagement.model.SubjectMark;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDate;

/**
 * Utility providing in-memory sample datasets for Phase 1 UI prototyping and testing.
 * NOTE: This data is not persisted to disk; persistent storage will be integrated in Phase 3.
 */
public final class SampleData {

    private SampleData() {
        // Prevent instantiation
    }

    public static ObservableList<Student> getSampleStudents() {
        ObservableList<Student> list = FXCollections.observableArrayList();
        list.add(new Student("STU-1001", "Alex", "Morgan", "alex.morgan@campus.edu", "Computer Science", "Semester 4", LocalDate.of(2024, 8, 15), "Active"));
        list.add(new Student("STU-1002", "Elena", "Rostova", "elena.rostova@campus.edu", "Computer Science", "Semester 4", LocalDate.of(2024, 8, 15), "Active"));
        list.add(new Student("STU-1003", "Marcus", "Chen", "marcus.chen@campus.edu", "Electrical Engineering", "Semester 6", LocalDate.of(2023, 8, 20), "Active"));
        list.add(new Student("STU-1004", "Sophia", "Patel", "sophia.patel@campus.edu", "Business Administration", "Semester 2", LocalDate.of(2025, 8, 18), "Active"));
        list.add(new Student("STU-1005", "David", "Kim", "david.kim@campus.edu", "Computer Science", "Semester 6", LocalDate.of(2023, 8, 20), "Active"));
        list.add(new Student("STU-1006", "Olivia", "Garcia", "olivia.garcia@campus.edu", "Mechanical Engineering", "Semester 4", LocalDate.of(2024, 8, 15), "Active"));
        list.add(new Student("STU-1007", "James", "Wilson", "james.wilson@campus.edu", "Civil Engineering", "Semester 8", LocalDate.of(2022, 8, 10), "Graduating"));
        list.add(new Student("STU-1008", "Amina", "Zahir", "amina.zahir@campus.edu", "Computer Science", "Semester 2", LocalDate.of(2025, 8, 18), "Active"));
        list.add(new Student("STU-1009", "Lucas", "Dubois", "lucas.dubois@campus.edu", "Business Administration", "Semester 4", LocalDate.of(2024, 8, 15), "On Leave"));
        list.add(new Student("STU-1010", "Zoe", "Taylor", "zoe.taylor@campus.edu", "Information Technology", "Semester 6", LocalDate.of(2023, 8, 20), "Active"));
        return list;
    }

    public static ObservableList<SubjectMark> getSampleMarksForStudent(String studentId) {
        ObservableList<SubjectMark> list = FXCollections.observableArrayList();
        list.add(new SubjectMark("CS201", "Data Structures & Algorithms", "Midterm Exam", 88.0, 100.0));
        list.add(new SubjectMark("CS204", "Object-Oriented Programming (Java)", "Final Exam", 94.5, 100.0));
        list.add(new SubjectMark("MATH205", "Discrete Mathematics", "Assignment 1", 82.0, 100.0));
        list.add(new SubjectMark("ENG102", "Technical Communication", "Project Presentation", 90.0, 100.0));
        list.add(new SubjectMark("CS210", "Database Systems", "Lab Assessment", 76.5, 100.0));
        return list;
    }

    public static ObservableList<AttendanceEntry> getSampleAttendance(LocalDate date) {
        LocalDate targetDate = date != null ? date : LocalDate.now();
        ObservableList<AttendanceEntry> list = FXCollections.observableArrayList();
        list.add(new AttendanceEntry("STU-1001", "Alex Morgan", "Computer Science", targetDate, "Present", "On time"));
        list.add(new AttendanceEntry("STU-1002", "Elena Rostova", "Computer Science", targetDate, "Present", "On time"));
        list.add(new AttendanceEntry("STU-1003", "Marcus Chen", "Electrical Engineering", targetDate, "Present", "On time"));
        list.add(new AttendanceEntry("STU-1004", "Sophia Patel", "Business Administration", targetDate, "Late", "Arrived 15 min late"));
        list.add(new AttendanceEntry("STU-1005", "David Kim", "Computer Science", targetDate, "Absent", "Medical notice submitted"));
        list.add(new AttendanceEntry("STU-1006", "Olivia Garcia", "Mechanical Engineering", targetDate, "Present", "On time"));
        list.add(new AttendanceEntry("STU-1007", "James Wilson", "Civil Engineering", targetDate, "Present", "On time"));
        list.add(new AttendanceEntry("STU-1008", "Amina Zahir", "Computer Science", targetDate, "Excused", "University sports event"));
        list.add(new AttendanceEntry("STU-1009", "Lucas Dubois", "Business Administration", targetDate, "Absent", "Unexcused"));
        list.add(new AttendanceEntry("STU-1010", "Zoe Taylor", "Information Technology", targetDate, "Present", "On time"));
        return list;
    }
}
