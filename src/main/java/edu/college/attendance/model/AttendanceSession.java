package edu.college.attendance.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "attendance_sessions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"subject_id", "session_date"}))
public class AttendanceSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Subject subject;

    @Column(name = "session_date", nullable = false)
    private LocalDate sessionDate;

    @Column(nullable = false)
    private String markedBy;

    protected AttendanceSession() {}

    public AttendanceSession(Subject subject, LocalDate sessionDate, String markedBy) {
        this.subject = subject;
        this.sessionDate = sessionDate;
        this.markedBy = markedBy;
    }

    public Long getId() { return id; }
    public Subject getSubject() { return subject; }
    public LocalDate getSessionDate() { return sessionDate; }
    public String getMarkedBy() { return markedBy; }
}
