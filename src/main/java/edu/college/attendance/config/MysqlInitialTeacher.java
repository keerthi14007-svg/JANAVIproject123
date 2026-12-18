package edu.college.attendance.config;

import edu.college.attendance.model.*;
import edu.college.attendance.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("mysql")
@ConditionalOnProperty("app.initial-teacher-password")
public class MysqlInitialTeacher {
    @Bean
    CommandLineRunner createInitialTeacher(UserRepository users, TeacherRepository teachers,
                                           PasswordEncoder encoder,
                                           @Value("${app.initial-teacher-password}") String password,
                                           @Value("${app.initial-teacher-username:teacher}") String username) {
        return args -> {
            if (users.findByUsernameIgnoreCase(username).isEmpty()) {
                users.save(new AppUser(username, encoder.encode(password), Role.TEACHER));
                teachers.save(new Teacher("College Teacher", username, "Computer Science"));
            }
        };
    }
}
