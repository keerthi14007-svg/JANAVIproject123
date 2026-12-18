package edu.college.attendance.service;

import edu.college.attendance.model.Subject;

public class SubjectOverview {
    private final Subject subject;
    private final long studentCount;

    public SubjectOverview(Subject subject, long studentCount) {
        this.subject = subject;
        this.studentCount = studentCount;
    }

    public Subject getSubject() { return subject; }
    public long getStudentCount() { return studentCount; }
}
