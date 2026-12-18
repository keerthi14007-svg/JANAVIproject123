package edu.college.attendance.repository;

import edu.college.attendance.model.StudentSubject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentSubjectRepository extends JpaRepository<StudentSubject, Long> {
    List<StudentSubject> findByStudentId(Long studentId);
    List<StudentSubject> findBySubjectId(Long subjectId);
    boolean existsByStudentIdAndSubjectId(Long studentId, Long subjectId);
}
