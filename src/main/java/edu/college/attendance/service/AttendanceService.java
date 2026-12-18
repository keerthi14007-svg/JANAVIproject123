package edu.college.attendance.service;

import edu.college.attendance.model.*;
import edu.college.attendance.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class AttendanceService {
    private final AttendanceSessionRepository sessions;
    private final AttendanceRecordRepository records;
    private final StudentSubjectRepository assignments;
    private final StudentRepository students;
    private final SubjectRepository subjects;
    private final int threshold;

    public AttendanceService(AttendanceSessionRepository sessions, AttendanceRecordRepository records,
                             StudentSubjectRepository assignments, StudentRepository students,
                             SubjectRepository subjects, @Value("${app.attendance.threshold:75}") int threshold) {
        this.sessions = sessions;
        this.records = records;
        this.assignments = assignments;
        this.students = students;
        this.subjects = subjects;
        if (threshold < 1 || threshold >= 100) {
            throw new IllegalArgumentException("Attendance threshold must be between 1 and 99 percent.");
        }
        this.threshold = threshold;
    }

    @Transactional(readOnly = true)
    public List<AttendanceSummary> summariesFor(Student student) {
        return assignments.findByStudentId(student.getId()).stream()
                .map(assignment -> summary(student, assignment.getSubject()))
                .sorted(Comparator.comparing(s -> s.getSubject().getCode()))
                .toList();
    }

    @Transactional(readOnly = true)
    public AttendanceSummary summary(Student student, Subject subject) {
        List<AttendanceRecord> matching = records.findByStudentId(student.getId()).stream()
                .filter(record -> record.getSession().getSubject().getId().equals(subject.getId()))
                .toList();
        long attended = matching.stream().filter(AttendanceRecord::isPresent).count();
        return new AttendanceSummary(student, subject, matching.size(), attended, threshold);
    }

    @Transactional(readOnly = true)
    public List<AttendanceSummary> summariesForAllStudents() {
        return students.findAll().stream()
                .flatMap(student -> summariesFor(student).stream())
                .toList();
    }

    public long shortageStudentCount() {
        return students.findAll().stream()
                .filter(student -> summariesFor(student).stream().anyMatch(AttendanceSummary::isShortage))
                .count();
    }

    public List<AttendanceRecord> recordsForSubject(Long subjectId) {
        return records.findBySessionSubjectId(subjectId);
    }

    @Transactional
    public void markAttendance(Long subjectId, LocalDate date, String teacher, Set<Long> presentIds) {
        Subject subject = subjects.findById(subjectId)
                .orElseThrow(() -> new IllegalArgumentException("Select a valid subject."));
        if (date == null || date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Choose a valid class date (today or earlier).");
        }
        if (sessions.findBySubjectIdAndSessionDate(subjectId, date).isPresent()) {
            throw new IllegalArgumentException("Attendance has already been saved for this subject and date.");
        }

        List<StudentSubject> registered = assignments.findBySubjectId(subjectId);
        if (registered.isEmpty()) throw new IllegalArgumentException("Assign students to this subject before marking attendance.");
        AttendanceSession session = sessions.save(new AttendanceSession(subject, date, teacher));
        for (StudentSubject assignment : registered) {
            Student student = assignment.getStudent();
            records.save(new AttendanceRecord(session, student, presentIds.contains(student.getId())));
        }
    }

    public int getThreshold() { return threshold; }
}
