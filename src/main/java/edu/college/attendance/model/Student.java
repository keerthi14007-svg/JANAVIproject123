package edu.college.attendance.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Pattern(regexp = "[A-Za-z0-9-]{3,20}", message = "Use 3–20 letters, numbers or hyphens.")
    @Column(unique = true, nullable = false)
    private String usn;

    @Min(1)
    @Max(8)
    private int semester;

    @NotBlank
    @Size(max = 80)
    private String department;

    protected Student() {}

    public Student(String name, String usn, int semester, String department) {
        this.name = name;
        this.usn = usn;
        this.semester = semester;
        this.department = department;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUsn() { return usn; }
    public void setUsn(String usn) { this.usn = usn; }
    public int getSemester() { return semester; }
    public void setSemester(int semester) { this.semester = semester; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}
