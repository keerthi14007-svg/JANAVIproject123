package edu.college.attendance.controller;

import edu.college.attendance.repository.*;
import edu.college.attendance.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/teacher")
public class ReportController {
    private final StudentRepository students;
    private final SubjectRepository subjects;
    private final AttendanceService attendance;

    public ReportController(StudentRepository students, SubjectRepository subjects, AttendanceService attendance) {
        this.students = students;
        this.subjects = subjects;
        this.attendance = attendance;
    }

    @GetMapping("/reports")
    public String reports(@RequestParam(required = false) Long subjectId, Model model) {
        model.addAttribute("students", students.findAll());
        model.addAttribute("subjects", subjects.findAllByOrderByCodeAsc());
        model.addAttribute("selectedSubject", subjectId);
        model.addAttribute("summaries", attendance.summariesForAllStudents().stream()
                .filter(s -> subjectId == null || s.getSubject().getId().equals(subjectId)).toList());
        model.addAttribute("threshold", attendance.getThreshold());
        return "teacher/reports";
    }

    @GetMapping("/alerts")
    public String alerts(Model model) {
        model.addAttribute("summaries", attendance.summariesForAllStudents().stream()
                .filter(AttendanceSummary::isShortage).toList());
        model.addAttribute("threshold", attendance.getThreshold());
        return "teacher/alerts";
    }
}
