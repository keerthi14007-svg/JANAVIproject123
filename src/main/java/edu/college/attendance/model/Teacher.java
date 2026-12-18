package edu.college.attendance.model;

import jakarta.persistence.*;

@Entity
@Table(name = "teachers")
public class Teacher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String username;

    private String department;

    protected Teacher() {}

    public Teacher(String name, String username, String department) {
        this.name = name;
        this.username = username;
        this.department = department;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getUsername() { return username; }
    public String getDepartment() { return department; }
}
