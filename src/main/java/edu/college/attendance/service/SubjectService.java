package edu.college.attendance.service;

import edu.college.attendance.model.*;
import edu.college.attendance.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubjectService {
    private final SubjectRepository subjects;
    private final StudentSubjectRepository assignments;
    private final AttendanceSessionRepository sessions;
    private final AttendanceRecordRepository records;

    public SubjectService(SubjectRepository subjects, StudentSubjectRepository assignments,
                          AttendanceSessionRepository sessions, AttendanceRecordRepository records) {
        this.subjects = subjects;
        this.assignments = assignments;
        this.sessions = sessions;
        this.records = records;
    }

    public void assign(Student student, Subject subject) {
        if (assignments.existsByStudentIdAndSubjectId(student.getId(), subject.getId())) {
            throw new IllegalArgumentException("That student is already assigned to this subject.");
        }
        assignments.save(new StudentSubject(student, subject));
    }

    @Transactional
    public void delete(Long subjectId) {
        for (AttendanceSession session : sessions.findBySubjectIdOrderBySessionDateDesc(subjectId)) {
            records.deleteAll(records.findBySessionId(session.getId()));
            sessions.delete(session);
        }
        assignments.deleteAll(assignments.findBySubjectId(subjectId));
        subjects.deleteById(subjectId);
    }
}
