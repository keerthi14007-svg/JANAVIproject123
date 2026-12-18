package edu.college.attendance.repository;

import edu.college.attendance.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUsnIgnoreCase(String usn);
    boolean existsByUsnIgnoreCase(String usn);
    List<Student> findByNameContainingIgnoreCaseOrUsnContainingIgnoreCaseOrderByName(String name, String usn);
}
