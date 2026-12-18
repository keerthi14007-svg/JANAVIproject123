package edu.college.attendance.controller;

import edu.college.attendance.model.*;
import edu.college.attendance.repository.*;
import edu.college.attendance.service.AttendanceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Set;

@Controller
@RequestMapping("/teacher/attendance")
public class AttendanceController {
    private final SubjectRepository subjects;
    private final StudentSubjectRepository assignments;
    private final AttendanceSessionRepository sessions;
    private final AttendanceRecordRepository records;
    private final AttendanceService attendance;

    public AttendanceController(SubjectRepository subjects, StudentSubjectRepository assignments,
                                AttendanceSessionRepository sessions, AttendanceRecordRepository records,
                                AttendanceService attendance) {
        this.subjects = subjects;
        this.assignments = assignments;
        this.sessions = sessions;
        this.records = records;
        this.attendance = attendance;
    }

    @GetMapping
    public String mark(@RequestParam(required = false) Long subjectId, @RequestParam(required = false) LocalDate date,
                       Model model) {
        model.addAttribute("subjects", subjects.findAllByOrderByCodeAsc());
        model.addAttribute("selectedSubject", subjectId);
        model.addAttribute("date", date == null ? LocalDate.now() : date);
        model.addAttribute("registeredStudents", subjectId == null ? java.util.List.of()
                : assignments.findBySubjectId(subjectId).stream().map(StudentSubject::getStudent).toList());
        model.addAttribute("alreadyMarked", subjectId != null && sessions.findBySubjectIdAndSessionDate(
                subjectId, date == null ? LocalDate.now() : date).isPresent());
        model.addAttribute("history", sessions.findTop8ByOrderBySessionDateDesc());
        return "teacher/attendance";
    }

    @PostMapping("/save")
    public String save(@RequestParam Long subjectId, @RequestParam LocalDate date,
                       @RequestParam(required = false) Set<Long> presentIds,
                       org.springframework.security.core.Authentication auth, RedirectAttributes flash) {
        try {
            attendance.markAttendance(subjectId, date, auth.getName(), presentIds == null ? Set.of() : presentIds);
            flash.addFlashAttribute("success", "Attendance saved for " + date + ".");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/teacher/attendance?subjectId=" + subjectId + "&date=" + date;
    }
}
