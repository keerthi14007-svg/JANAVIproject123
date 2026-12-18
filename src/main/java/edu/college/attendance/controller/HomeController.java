package edu.college.attendance.controller;

import edu.college.attendance.model.Student;
import edu.college.attendance.repository.*;
import edu.college.attendance.service.AttendanceService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {
    private final StudentRepository students;
    private final TeacherRepository teachers;
    private final AttendanceSessionRepository sessions;
    private final AttendanceService attendance;

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"))) {
            return "redirect:/teacher/dashboard";
        }
        return "redirect:/student/dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/teacher/dashboard")
    public String teacherDashboard(org.springframework.ui.Model model, Authentication auth) {
        var allSummaries = attendance.summariesForAllStudents();
        double average = allSummaries.stream().mapToDouble(s -> s.getPercentage()).average().orElse(0);
        model.addAttribute("studentCount", students.count());
        model.addAttribute("subjectCount", subjectRepository.count());
        model.addAttribute("classCount", sessions.count());
        model.addAttribute("shortageCount", attendance.shortageStudentCount());
        model.addAttribute("averageAttendance", average);
        model.addAttribute("recentSessions", sessions.findTop8ByOrderBySessionDateDesc());
        model.addAttribute("username", auth.getName());
        model.addAttribute("chartLabels", allSummaries.stream().map(s -> s.getSubject().getCode()).distinct().toList());
        model.addAttribute("chartValues", allSummaries.stream().collect(
                java.util.stream.Collectors.groupingBy(s -> s.getSubject().getCode(),
                        java.util.LinkedHashMap::new,
                        java.util.stream.Collectors.averagingDouble(s -> s.getPercentage())))
                .values());
        return "teacher/dashboard";
    }

    private final SubjectRepository subjectRepository;

    public HomeController(StudentRepository students, TeacherRepository teachers,
                          AttendanceSessionRepository sessions, AttendanceService attendance,
                          SubjectRepository subjectRepository) {
        this.students = students;
        this.teachers = teachers;
        this.sessions = sessions;
        this.attendance = attendance;
        this.subjectRepository = subjectRepository;
    }

    @GetMapping("/student/dashboard")
    public String studentDashboard(Authentication auth, org.springframework.ui.Model model) {
        Student student = students.findByUsnIgnoreCase(auth.getName())
                .orElseThrow(() -> new IllegalArgumentException("Student account is not linked to a student record."));
        var summaries = attendance.summariesFor(student);
        model.addAttribute("student", student);
        model.addAttribute("summaries", summaries);
        model.addAttribute("threshold", attendance.getThreshold());
        model.addAttribute("averageAttendance", summaries.stream()
                .mapToDouble(edu.college.attendance.service.AttendanceSummary::getPercentage).average().orElse(0));
        model.addAttribute("totalAttended", summaries.stream().mapToLong(s -> s.getAttended()).sum());
        model.addAttribute("totalAbsent", summaries.stream().mapToLong(s -> s.getAbsent()).sum());
        return "student/dashboard";
    }

    @GetMapping({"/teacher/profile", "/student/profile"})
    public String profile(Authentication auth, org.springframework.ui.Model model) {
        students.findByUsnIgnoreCase(auth.getName()).ifPresent(student -> model.addAttribute("student", student));
        teachers.findByUsername(auth.getName()).ifPresent(teacher -> model.addAttribute("teacher", teacher));
        model.addAttribute("username", auth.getName());
        return "profile";
    }
}
