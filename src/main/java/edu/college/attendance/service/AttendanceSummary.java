package edu.college.attendance.service;

import edu.college.attendance.model.Subject;
import edu.college.attendance.model.Student;

public class AttendanceSummary {
    private final Student student;
    private final Subject subject;
    private final long totalClasses;
    private final long attended;
    private final long absent;
    private final double percentage;
    private final long classesNeeded;
    private final int threshold;

    public AttendanceSummary(Student student, Subject subject, long totalClasses, long attended, int threshold) {
        this.student = student;
        this.subject = subject;
        this.threshold = threshold;
        this.totalClasses = totalClasses;
        this.attended = attended;
        this.absent = totalClasses - attended;
        this.percentage = totalClasses == 0 ? 0 : attended * 100.0 / totalClasses;
        this.classesNeeded = calculateClassesNeeded(totalClasses, attended, threshold);
    }

    static long calculateClassesNeeded(long total, long attended, int threshold) {
        if (total == 0 || attended * 100.0 / total >= threshold) return 0;
        // Solve (attended + future) / (total + future) >= threshold / 100.
        double required = (threshold * total - attended * 100.0) / (100.0 - threshold);
        return (long) Math.ceil(required);
    }

    public Student getStudent() { return student; }
    public Subject getSubject() { return subject; }
    public long getTotalClasses() { return totalClasses; }
    public long getAttended() { return attended; }
    public long getAbsent() { return absent; }
    public double getPercentage() { return percentage; }
    public long getClassesNeeded() { return classesNeeded; }
    public boolean isShortage() { return totalClasses > 0 && percentage < threshold; }
}
