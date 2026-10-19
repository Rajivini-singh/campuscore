package com.studentmanagement.model;

/**
 * SubjectMark entity representing course evaluation marks.
 * Extends Marks to provide backward compatibility with Phase 1 views.
 */
public class SubjectMark extends Marks {

    public SubjectMark(String subjectCode, String subjectName, String examType, double score, double maxScore) {
        super(subjectCode, subjectName, examType, score, maxScore);
    }

    public SubjectMark(String studentId, String subjectCode, String subjectName, String examType, double score, double maxScore) {
        super(studentId, subjectCode, subjectName, examType, score, maxScore);
    }
}
