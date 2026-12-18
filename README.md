# Student Attendance and Shortage Alert System

A beginner-friendly full-stack college microproject for BCS302 Object-Oriented Programming with Java. Teachers manage students, subjects, class sessions and reports. Students sign in to see only their own subject-wise attendance and shortage guidance.

## Technology

- Java 17, Spring Boot 3, Spring MVC, Spring Security, Spring Data JPA and Bean Validation
- Thymeleaf server-rendered pages, Bootstrap 5, custom responsive CSS and Chart.js
- H2 file database for an immediately runnable demo; MySQL profile for a college database
- Maven

## Run the demo

Install a JDK 17+ and Maven 3.8+, then run these commands from the project directory:

```bash
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). The default `demo` profile creates a local file database under `./data/` and seeds ten students, five subjects, assignments and ten class sessions per subject. Demo records include 90%, 80%, 70%, 60% and lower attendance examples. The database survives restarts; remove `./data/` only when you want to reset the demo.

**Demo sign-in**

| Role | Username | Password |
|---|---|---|
| Teacher | `teacher` | `teacher123` |
| Student | `1AI23CS001` (or any seeded USN) | `student123` |

These are demo-only credentials, stored as BCrypt hashes in the local development database. Override them with `DEMO_TEACHER_PASSWORD` and `DEMO_STUDENT_PASSWORD` before starting the demo. Do not use demo credentials or the H2 console in a deployed environment.

## Use MySQL

Create a database (or let the default JDBC URL create it) and provide database credentials through environment variables. `DB_URL` can override the default JDBC URL:

```sql
CREATE DATABASE attendance_db;
```

macOS/Linux:

```bash
export SPRING_PROFILES_ACTIVE=mysql
export DB_URL='jdbc:mysql://localhost:3306/attendance_db?useSSL=false&serverTimezone=UTC'
export DB_USERNAME='root'
export DB_PASSWORD='your-local-mysql-password'
export APP_INITIAL_TEACHER_PASSWORD='choose-a-strong-password'
mvn spring-boot:run
```

The optional `APP_INITIAL_TEACHER_PASSWORD` creates the first `teacher` account once if it does not exist. Set a strong value and keep it private. Without it, the MySQL profile does not create an account with a default password. Student accounts created by a signed-in teacher receive a one-time generated password shown in the confirmation message; share it with that student securely. The demo profile alone seeds the sample class data. For a real deployment, replace Hibernate's prototype `ddl-auto=update` with reviewed schema migrations, configure HTTPS and secrets, and disable development-only endpoints.

## Main pages and behavior

- **Teacher dashboard:** database-backed totals, live average attendance chart and recent sessions.
- **Students:** create, search, update and remove student records. USNs are validated and unique; new student accounts use generated one-time passwords.
- **Subjects:** create and remove subjects, assign students, and view enrolments.
- **Mark attendance:** choose a subject and class date, mark present/absent, and review recent sessions. A subject can have only one attendance session per date; the database also enforces that rule.
- **Reports and shortage alerts:** filter subject-wise student reports, print them, and see shortage subjects with the consecutive attended classes needed to reach the configurable 75% threshold (assuming no future absences).
- **Student portal:** a student account is linked by USN and can see only its own attendance records and profile.

## Project structure

```text
src/main/java/edu/college/attendance/
  config/       Security, demo data and optional MySQL first-teacher bootstrap
  controller/   Web routes and page models
  model/        JPA entities for users, students, teachers, subjects and attendance
  repository/   Spring Data database access
  service/      Attendance calculations and management operations
src/main/resources/
  templates/    Thymeleaf pages and shared fragments
  static/css/   Responsive application styles
  application*.properties
src/test/       Focused attendance calculation tests
```

## Attendance calculation

Attendance percentage is `(attended classes / recorded class sessions) × 100`. Classes needed to reach threshold `p` are rounded up from `(p × total classes − attended × 100) / (100 − p)` when the current percentage is below `p`; at or above target, the result is zero. Attendance changes only when a teacher saves a class session.

Run the unit tests with:

```bash
mvn test
```

## Project context

Developed as a 2nd-year, 3rd-semester AIML student microproject for **BCS302 Object-Oriented Programming with Java**. Open the project as a Maven project in IntelliJ IDEA or VS Code.
