package edu.college.attendance.service;

import edu.college.attendance.model.Student;
import edu.college.attendance.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {
    private final StudentRepository students;
    private final StudentSubjectRepository assignments;
    private final AttendanceRecordRepository records;
    private final UserRepository users;

    public StudentService(StudentRepository students, StudentSubjectRepository assignments,
                          AttendanceRecordRepository records, UserRepository users) {
        this.students = students;
        this.assignments = assignments;
        this.records = records;
        this.users = users;
    }

    public List<Student> search(String query) {
        if (query == null || query.isBlank()) return students.findAll().stream()
                .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName())).toList();
        return students.findByNameContainingIgnoreCaseOrUsnContainingIgnoreCaseOrderByName(query, query);
    }

    @Transactional
    public void delete(Long id) {
        students.findById(id).ifPresent(student ->
                users.findByUsernameIgnoreCase(student.getUsn()).ifPresent(users::delete));
        assignments.deleteAll(assignments.findByStudentId(id));
        records.deleteAll(records.findByStudentId(id));
        students.deleteById(id);
    }
}
