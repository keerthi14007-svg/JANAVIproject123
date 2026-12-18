package edu.college.attendance.controller;

import edu.college.attendance.model.Student;
import edu.college.attendance.model.AppUser;
import edu.college.attendance.model.Role;
import edu.college.attendance.repository.StudentRepository;
import edu.college.attendance.repository.UserRepository;
import edu.college.attendance.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/teacher/students")
public class StudentManagementController {
    private final StudentRepository students;
    private final StudentService studentService;
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public StudentManagementController(StudentRepository students, StudentService studentService,
                                       UserRepository users, PasswordEncoder passwordEncoder) {
        this.students = students;
        this.studentService = studentService;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q, @RequestParam(required = false) Long edit,
                       Model model) {
        model.addAttribute("students", studentService.search(q));
        model.addAttribute("query", q);
        model.addAttribute("studentForm", edit == null ? new Student("", "", 3, "AIML")
                : students.findById(edit).orElse(new Student("", "", 3, "AIML")));
        model.addAttribute("studentId", edit);
        model.addAttribute("editing", edit != null);
        return "teacher/students";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("studentForm") Student form, BindingResult result,
                       @RequestParam(required = false) Long id, Model model, RedirectAttributes flash) {
        if (result.hasErrors()) {
            model.addAttribute("students", studentService.search(""));
            model.addAttribute("query", "");
            model.addAttribute("studentId", id);
            model.addAttribute("editing", id != null);
            return "teacher/students";
        }
        try {
            Student student = id == null ? form : students.findById(id).orElseThrow();
            String previousUsn = id == null ? null : student.getUsn();
            String normalizedUsn = form.getUsn().trim().toUpperCase();
            if (users.existsByUsernameIgnoreCase(normalizedUsn)
                    && (previousUsn == null || !previousUsn.equalsIgnoreCase(normalizedUsn))) {
                flash.addFlashAttribute("error", "That USN is already used by an account.");
                return "redirect:/teacher/students";
            }
            student.setName(form.getName().trim());
            student.setUsn(normalizedUsn);
            student.setSemester(form.getSemester());
            student.setDepartment(form.getDepartment().trim());
            students.saveAndFlush(student);
            if (id == null) {
                String initialPassword = java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 12);
                users.save(new AppUser(normalizedUsn, passwordEncoder.encode(initialPassword), Role.STUDENT));
                flash.addFlashAttribute("success", "Student added. Share this one-time initial password securely: "
                        + initialPassword);
            } else if (previousUsn != null && !previousUsn.equalsIgnoreCase(normalizedUsn)) {
                users.findByUsernameIgnoreCase(previousUsn).ifPresent(user -> {
                    user.setUsername(normalizedUsn);
                    users.save(user);
                });
                flash.addFlashAttribute("success", "Student updated. Their login username is now the new USN.");
            } else {
                flash.addFlashAttribute("success", "Student updated.");
            }
        } catch (DataIntegrityViolationException ex) {
            flash.addFlashAttribute("error", "That USN is already registered.");
        }
        return "redirect:/teacher/students";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes flash) {
        studentService.delete(id);
        flash.addFlashAttribute("success", "Student and their attendance records were removed.");
        return "redirect:/teacher/students";
    }
}
