package edu.college.attendance.config;

import edu.college.attendance.model.*;
import edu.college.attendance.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;

@Configuration
@Profile("demo")
public class DemoData {
    @Bean
    CommandLineRunner seedDemoData(StudentRepository students, TeacherRepository teachers, UserRepository users,
                                  SubjectRepository subjects, StudentSubjectRepository assignments,
                                  AttendanceSessionRepository sessions, AttendanceRecordRepository records,
                                  PasswordEncoder encoder,
                                  @Value("${app.demo.teacher-password}") String teacherPassword,
                                  @Value("${app.demo.student-password}") String studentPassword) {
        return args -> {
            if (users.count() > 0) return;
            Teacher teacher = teachers.save(new Teacher("Dr. Ananya Rao", "teacher", "Computer Science"));
            users.save(new AppUser("teacher", encoder.encode(teacherPassword), Role.TEACHER));

            List<Student> sampleStudents = List.of(
                    new Student("Aarav Kulkarni", "1AI23CS001", 3, "AIML"),
                    new Student("Diya Sharma", "1AI23CS002", 3, "AIML"),
                    new Student("Ishaan Rao", "1AI23CS003", 3, "AIML"),
                    new Student("Meera Nair", "1AI23CS004", 3, "AIML"),
                    new Student("Kabir Shetty", "1AI23CS005", 3, "AIML"),
                    new Student("Ananya Das", "1AI23CS006", 3, "AIML"),
                    new Student("Vivaan Joshi", "1AI23CS007", 3, "AIML"),
                    new Student("Sara Khan", "1AI23CS008", 3, "AIML"),
                    new Student("Arjun Patil", "1AI23CS009", 3, "AIML"),
                    new Student("Nisha Reddy", "1AI23CS010", 3, "AIML"));
            sampleStudents = students.saveAll(sampleStudents);

            List<Subject> sampleSubjects = subjects.saveAll(List.of(
                    new Subject("Object-Oriented Programming with Java", "BCS302"),
                    new Subject("Data Structures and Applications", "BCS303"),
                    new Subject("Discrete Mathematical Structures", "BCS304"),
                    new Subject("Digital Design and Computer Organization", "BCS305"),
                    new Subject("Biology for Engineers", "BBOK307")));
            for (Student student : sampleStudents) {
                users.save(new AppUser(student.getUsn(), encoder.encode(studentPassword), Role.STUDENT));
                for (Subject subject : sampleSubjects) assignments.save(new StudentSubject(student, subject));
            }
            teachers.flush();

            int[][] attendanceByStudent = {
                    {9, 8, 9, 8, 9}, {8, 9, 8, 8, 8}, {7, 8, 7, 7, 8}, {6, 7, 6, 7, 6},
                    {9, 9, 8, 9, 8}, {8, 8, 9, 8, 8}, {7, 7, 8, 7, 7}, {6, 6, 7, 6, 6},
                    {10, 9, 10, 9, 10}, {5, 6, 5, 6, 5}
            };
            for (int subjectIndex = 0; subjectIndex < sampleSubjects.size(); subjectIndex++) {
                Subject subject = sampleSubjects.get(subjectIndex);
                for (int classIndex = 0; classIndex < 10; classIndex++) {
                    LocalDate date = LocalDate.now().minusDays(10 - classIndex);
                    AttendanceSession session = sessions.save(new AttendanceSession(subject, date, teacher.getUsername()));
                    for (int studentIndex = 0; studentIndex < sampleStudents.size(); studentIndex++) {
                        boolean present = classIndex < attendanceByStudent[studentIndex][subjectIndex];
                        records.save(new AttendanceRecord(session, sampleStudents.get(studentIndex), present));
                    }
                }
            }
        };
    }
}
