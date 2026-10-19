package com.studentmanagement.util;

import com.studentmanagement.model.Attendance;
import com.studentmanagement.model.Marks;
import com.studentmanagement.model.Student;
import com.studentmanagement.service.AttendanceService;
import com.studentmanagement.service.MarksService;
import com.studentmanagement.service.ServiceRegistry;
import com.studentmanagement.service.StudentService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility for seeding realistic demonstration data for college presentations, viva, and grading.
 * Enforces data consistency across students, course marks, and attendance.
 * Guarantees that existing records are never overwritten and duplicates are prevented.
 */
public final class DemoDataSeeder {

    public record SeederResult(int studentsAdded, int studentsSkipped, int marksAdded, int attendanceAdded) {
        public String getSummaryMessage() {
            return String.format(
                    "Demonstration Dataset Loaded Successfully!\n\n" +
                    "• Students Added: %d (Skipped existing: %d)\n" +
                    "• Subject Marks Added: %d\n" +
                    "• Attendance Records Added: %d\n\n" +
                    "Existing user records were fully preserved without duplication.",
                    studentsAdded, studentsSkipped, marksAdded, attendanceAdded
            );
        }
    }

    private DemoDataSeeder() {
        // Utility class
    }

    /**
     * Seeds realistic demo data into the configured services.
     *
     * @return SeederResult summarizing actions taken
     */
    public static SeederResult seedDemoData() {
        return seedDemoData(
                ServiceRegistry.getStudentService(),
                ServiceRegistry.getMarksService(),
                ServiceRegistry.getAttendanceService()
        );
    }

    public static SeederResult seedDemoData(StudentService studentService, MarksService marksService, AttendanceService attendanceService) {
        int studentsAdded = 0;
        int studentsSkipped = 0;
        int marksAdded = 0;
        int attendanceAdded = 0;

        List<Student> demoStudents = getDemoStudents();

        for (Student s : demoStudents) {
            if (!studentService.existsById(s.getStudentId())) {
                studentService.addStudent(s);
                studentsAdded++;
            } else {
                studentsSkipped++;
            }
        }

        List<Marks> demoMarks = getDemoMarks();
        for (Marks m : demoMarks) {
            // Verify student exists before attempting to save marks
            if (studentService.existsById(m.getStudentId())) {
                boolean alreadyRecorded = marksService.getMarksForStudent(m.getStudentId()).stream()
                        .anyMatch(existing -> existing.getSubjectCode().equalsIgnoreCase(m.getSubjectCode())
                                && existing.getExamType().equalsIgnoreCase(m.getExamType()));
                if (!alreadyRecorded) {
                    marksService.addMarks(m);
                    marksAdded++;
                }
            }
        }

        List<Attendance> demoAttendance = getDemoAttendance();
        for (Attendance a : demoAttendance) {
            if (studentService.existsById(a.getStudentId())) {
                boolean alreadyRecorded = attendanceService.getAttendanceHistory(a.getStudentId()).stream()
                        .anyMatch(existing -> existing.getDate().equals(a.getDate()));
                if (!alreadyRecorded) {
                    attendanceService.recordAttendance(a);
                    attendanceAdded++;
                }
            }
        }

        return new SeederResult(studentsAdded, studentsSkipped, marksAdded, attendanceAdded);
    }

    public static List<Student> getDemoStudents() {
        List<Student> list = new ArrayList<>();
        list.add(new Student("STU-1001", "Alex", "Morgan", "alex.morgan@campus.edu", "Computer Science", "Semester 4", LocalDate.of(2024, 8, 15), "Active"));
        list.add(new Student("STU-1002", "Elena", "Rostova", "elena.rostova@campus.edu", "Computer Science", "Semester 4", LocalDate.of(2024, 8, 15), "Active"));
        list.add(new Student("STU-1003", "Marcus", "Chen", "marcus.chen@campus.edu", "Electrical Engineering", "Semester 6", LocalDate.of(2023, 8, 20), "Active"));
        list.add(new Student("STU-1004", "Sophia", "Patel", "sophia.patel@campus.edu", "Business Administration", "Semester 2", LocalDate.of(2025, 8, 18), "Active"));
        list.add(new Student("STU-1005", "David", "Kim", "david.kim@campus.edu", "Information Technology", "Semester 6", LocalDate.of(2023, 8, 20), "Active"));
        return list;
    }

    public static List<Marks> getDemoMarks() {
        List<Marks> list = new ArrayList<>();
        // STU-1001: Alex Morgan (High Achiever)
        list.add(new Marks("STU-1001", "CS201", "Data Structures & Algorithms", "Midterm Exam", 92.0, 100.0));
        list.add(new Marks("STU-1001", "CS204", "Object-Oriented Programming (Java)", "Final Exam", 95.0, 100.0));
        list.add(new Marks("STU-1001", "MATH205", "Discrete Mathematics", "Assignment 1", 88.0, 100.0));

        // STU-1002: Elena Rostova (Strong CS)
        list.add(new Marks("STU-1002", "CS201", "Data Structures & Algorithms", "Midterm Exam", 86.0, 100.0));
        list.add(new Marks("STU-1002", "CS204", "Object-Oriented Programming (Java)", "Final Exam", 91.0, 100.0));
        list.add(new Marks("STU-1002", "MATH205", "Discrete Mathematics", "Assignment 1", 84.0, 100.0));

        // STU-1003: Marcus Chen (Electrical Engineering)
        list.add(new Marks("STU-1003", "EE301", "Digital Signal Processing", "Midterm Exam", 78.5, 100.0));
        list.add(new Marks("STU-1003", "EE304", "Microcontroller Architectures", "Final Exam", 82.0, 100.0));
        list.add(new Marks("STU-1003", "ENG202", "Electromagnetic Fields", "Lab Practical", 75.0, 100.0));

        // STU-1004: Sophia Patel (Business Administration)
        list.add(new Marks("STU-1004", "MGT101", "Principles of Management", "Midterm Exam", 89.0, 100.0));
        list.add(new Marks("STU-1004", "MKT201", "Marketing Strategy", "Project Presentation", 94.0, 100.0));
        list.add(new Marks("STU-1004", "ACC102", "Financial Accounting", "Quiz 1", 81.0, 100.0));

        // STU-1005: David Kim (Information Technology)
        list.add(new Marks("STU-1005", "IT301", "Cloud Computing Architectures", "Midterm Exam", 87.0, 100.0));
        list.add(new Marks("STU-1005", "IT305", "Network Security & Cryptography", "Final Exam", 90.5, 100.0));
        list.add(new Marks("STU-1005", "CS210", "Relational Database Systems", "Lab Exam", 83.0, 100.0));
        return list;
    }

    public static List<Attendance> getDemoAttendance() {
        List<Attendance> list = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        LocalDate twoDaysAgo = today.minusDays(2);

        // STU-1001 (Consistent Attendance)
        list.add(new Attendance("STU-1001", "Alex Morgan", "Computer Science", today, "Present", "On time"));
        list.add(new Attendance("STU-1001", "Alex Morgan", "Computer Science", yesterday, "Present", "On time"));
        list.add(new Attendance("STU-1001", "Alex Morgan", "Computer Science", twoDaysAgo, "Present", "On time"));

        // STU-1002
        list.add(new Attendance("STU-1002", "Elena Rostova", "Computer Science", today, "Present", "On time"));
        list.add(new Attendance("STU-1002", "Elena Rostova", "Computer Science", yesterday, "Late", "Arrived 10 min late"));
        list.add(new Attendance("STU-1002", "Elena Rostova", "Computer Science", twoDaysAgo, "Present", "On time"));

        // STU-1003
        list.add(new Attendance("STU-1003", "Marcus Chen", "Electrical Engineering", today, "Present", "On time"));
        list.add(new Attendance("STU-1003", "Marcus Chen", "Electrical Engineering", yesterday, "Absent", "Medical leave"));
        list.add(new Attendance("STU-1003", "Marcus Chen", "Electrical Engineering", twoDaysAgo, "Present", "On time"));

        // STU-1004
        list.add(new Attendance("STU-1004", "Sophia Patel", "Business Administration", today, "Present", "On time"));
        list.add(new Attendance("STU-1004", "Sophia Patel", "Business Administration", yesterday, "Present", "On time"));
        list.add(new Attendance("STU-1004", "Sophia Patel", "Business Administration", twoDaysAgo, "Excused", "Campus leadership conference"));

        // STU-1005
        list.add(new Attendance("STU-1005", "David Kim", "Information Technology", today, "Present", "On time"));
        list.add(new Attendance("STU-1005", "David Kim", "Information Technology", yesterday, "Present", "On time"));
        list.add(new Attendance("STU-1005", "David Kim", "Information Technology", twoDaysAgo, "Present", "On time"));
        return list;
    }
}
