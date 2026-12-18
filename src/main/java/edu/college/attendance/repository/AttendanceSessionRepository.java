package edu.college.attendance.repository;

import edu.college.attendance.model.AttendanceSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceSessionRepository extends JpaRepository<AttendanceSession, Long> {
    Optional<AttendanceSession> findBySubjectIdAndSessionDate(Long subjectId, LocalDate sessionDate);
    List<AttendanceSession> findTop8ByOrderBySessionDateDesc();
    List<AttendanceSession> findBySubjectIdOrderBySessionDateDesc(Long subjectId);
}
