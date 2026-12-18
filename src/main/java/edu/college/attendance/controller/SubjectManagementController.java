package edu.college.attendance.controller;

import edu.college.attendance.model.*;
import edu.college.attendance.repository.*;
import edu.college.attendance.service.SubjectService;
import edu.college.attendance.service.SubjectOverview;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/teacher/subjects")
public class SubjectManagementController {
    private final SubjectRepository subjects;
    private final StudentRepository students;
    private final StudentSubjectRepository assignments;
    private final SubjectService subjectService;

    public SubjectManagementController(SubjectRepository subjects, StudentRepository students,
                                       StudentSubjectRepository assignments, SubjectService subjectService) {
        this.subjects = subjects;
        this.students = students;
        this.assignments = assignments;
        this.subjectService = subjectService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("subjects", subjects.findAllByOrderByCodeAsc().stream()
                .map(subject -> new SubjectOverview(subject, assignments.findBySubjectId(subject.getId()).size())).toList());
        model.addAttribute("students", students.findAll());
        model.addAttribute("subjectForm", new Subject("", ""));
        model.addAttribute("assignments", assignments.findAll());
        return "teacher/subjects";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("subjectForm") Subject form, BindingResult result,
                       Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("subjects", subjects.findAllByOrderByCodeAsc().stream()
                    .map(subject -> new SubjectOverview(subject, assignments.findBySubjectId(subject.getId()).size())).toList());
            model.addAttribute("students", students.findAll());
            model.addAttribute("assignments", assignments.findAll());
            return "teacher/subjects";
        }
        try {
            form.setCode(form.getCode().trim().toUpperCase());
            form.setName(form.getName().trim());
            subjects.save(form);
            flash.addFlashAttribute("success", "Subject saved.");
        } catch (DataIntegrityViolationException ex) {
            flash.addFlashAttribute("error", "That subject code is already in use.");
        }
        return "redirect:/teacher/subjects";
    }

    @PostMapping("/assign")
    public String assign(@RequestParam Long studentId, @RequestParam Long subjectId, RedirectAttributes flash) {
        try {
            subjectService.assign(students.findById(studentId).orElseThrow(),
                    subjects.findById(subjectId).orElseThrow());
            flash.addFlashAttribute("success", "Student assigned to subject.");
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/teacher/subjects";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes flash) {
        subjectService.delete(id);
        flash.addFlashAttribute("success", "Subject and related attendance history removed.");
        return "redirect:/teacher/subjects";
    }
}
