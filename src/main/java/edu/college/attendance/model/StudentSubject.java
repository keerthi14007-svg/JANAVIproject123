package edu.college.attendance.model;

import jakarta.persistence.*;

@Entity
@Table(name = "student_subjects",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "subject_id"}))
public class StudentSubject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Student student;

    @ManyToOne(optional = false)
    private Subject subject;

    protected StudentSubject() {}

    public StudentSubject(Student student, Subject subject) {
        this.student = student;
        this.subject = subject;
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public Subject getSubject() { return subject; }
}
