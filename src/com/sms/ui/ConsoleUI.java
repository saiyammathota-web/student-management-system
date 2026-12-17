package com.sms.ui;

import com.sms.model.AttendanceRecord;
import com.sms.model.AttendanceStatus;
import com.sms.model.Course;
import com.sms.model.Enrollment;
import com.sms.model.Student;
import com.sms.service.AttendanceService;
import com.sms.service.CourseService;
import com.sms.service.EnrollmentService;
import com.sms.service.StudentService;
import com.sms.util.InputUtil;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

public class ConsoleUI {
    private final StudentService studentService;
    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final AttendanceService attendanceService;

    public ConsoleUI(StudentService studentService,
                     CourseService courseService,
                     EnrollmentService enrollmentService,
                     AttendanceService attendanceService) {
        this.studentService = studentService;
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
        this.attendanceService = attendanceService;
    }

    public void run() {
        while (true) {
            printHeader("STUDENT MANAGEMENT SYSTEM");
            System.out.println("1. Students");
            System.out.println("2. Courses");
            System.out.println("3. Enrollments & Grades");
            System.out.println("4. Attendance");
            System.out.println("0. Exit");
            int choice = InputUtil.readInt("Choose an option: ", 0, 4);
            switch (choice) {
                case 1 -> studentsMenu();
                case 2 -> coursesMenu();
                case 3 -> enrollmentsMenu();
                case 4 -> attendanceMenu();
                case 0 -> {
                    System.out.println("\nGoodbye!");
                    return;
                }
                default -> {
                }
            }
        }
    }

    // ---------- Students ----------

    private void studentsMenu() {
        while (true) {
            printHeader("STUDENTS");
            System.out.println("1. Add student");
            System.out.println("2. List all students");
            System.out.println("3. View student details");
            System.out.println("4. Update student");
            System.out.println("5. Delete student");
            System.out.println("6. Search / filter students");
            System.out.println("0. Back");
            int choice = InputUtil.readInt("Choose an option: ", 0, 6);
            switch (choice) {
                case 1 -> addStudent();
                case 2 -> listStudents();
                case 3 -> viewStudentDetails();
                case 4 -> updateStudent();
                case 5 -> deleteStudent();
                case 6 -> searchStudents();
                case 0 -> {
                    return;
                }
                default -> {
                }
            }
        }
    }

    private void addStudent() {
        System.out.println("\n-- Add Student --");
        String firstName = InputUtil.readLine("First name: ");
        String lastName = InputUtil.readLine("Last name: ");
        String email = InputUtil.readLine("Email: ");
        String department = InputUtil.readLine("Department: ");
        if (firstName.isEmpty() || lastName.isEmpty()) {
            System.out.println("First name and last name are required.");
            InputUtil.pause();
            return;
        }
        if (department.isEmpty()) {
            department = "Undeclared";
        }
        Student student = studentService.add(firstName, lastName, email, department);
        System.out.println("Student added with ID " + student.getId() + ".");
        InputUtil.pause();
    }

    private void listStudents() {
        System.out.println("\n-- All Students --");
        printStudentTable(studentService.getAll());
        InputUtil.pause();
    }

    private void viewStudentDetails() {
        System.out.println("\n-- Student Details --");
        Student student = requireStudent(InputUtil.readInt("Student ID: "));
        if (student == null) {
            InputUtil.pause();
            return;
        }
        System.out.println("ID: " + student.getId());
        System.out.println("Name: " + student.getFullName());
        System.out.println("Email: " + student.getEmail());
        System.out.println("Department: " + student.getDepartment());
        System.out.println();
        printTranscript(student.getId());
        System.out.println();
        printAttendance(student.getId(), null);
        InputUtil.pause();
    }

    private void updateStudent() {
        System.out.println("\n-- Update Student --");
        int id = InputUtil.readInt("Student ID: ");
        Student student = studentService.getById(id);
        if (student == null) {
            System.out.println("Student not found.");
            InputUtil.pause();
            return;
        }
        System.out.println("Editing " + student.getFullName() + ". Press Enter to keep a value.");
        String firstName = InputUtil.readLine("First name [" + student.getFirstName() + "]: ");
        String lastName = InputUtil.readLine("Last name [" + student.getLastName() + "]: ");
        String email = InputUtil.readLine("Email [" + student.getEmail() + "]: ");
        String department = InputUtil.readLine("Department [" + student.getDepartment() + "]: ");
        boolean updated = studentService.update(id,
                firstName.isEmpty() ? student.getFirstName() : firstName,
                lastName.isEmpty() ? student.getLastName() : lastName,
                email.isEmpty() ? student.getEmail() : email,
                department.isEmpty() ? student.getDepartment() : department);
        System.out.println(updated ? "Student updated." : "Update failed.");
        InputUtil.pause();
    }

    private void deleteStudent() {
        System.out.println("\n-- Delete Student --");
        int id = InputUtil.readInt("Student ID: ");
        Student student = studentService.getById(id);
        if (student == null) {
            System.out.println("Student not found.");
            InputUtil.pause();
            return;
        }
        System.out.println("About to delete: " + student.getFullName());
        if (!InputUtil.confirm("Are you sure? (y/n): ")) {
            System.out.println("Cancelled.");
            InputUtil.pause();
            return;
        }
        enrollmentService.deleteByStudent(id);
        attendanceService.deleteByStudent(id);
        boolean deleted = studentService.delete(id);
        System.out.println(deleted
                ? "Student deleted (enrollments and attendance records removed)."
                : "Delete failed.");
        InputUtil.pause();
    }

    private void searchStudents() {
        System.out.println("\n-- Search / Filter Students --");
        System.out.println("(Leave a field blank to ignore it.)");
        String name = InputUtil.readLine("Name contains: ");
        String department = InputUtil.readLine("Department contains: ");
        List<Student> results = studentService.search(name, department);
        System.out.println("\nMatching students: " + results.size());
        printStudentTable(results);
        InputUtil.pause();
    }

    // ---------- Courses ----------

    private void coursesMenu() {
        while (true) {
            printHeader("COURSES");
            System.out.println("1. Add course");
            System.out.println("2. List all courses");
            System.out.println("3. Update course");
            System.out.println("4. Delete course");
            System.out.println("0. Back");
            int choice = InputUtil.readInt("Choose an option: ", 0, 4);
            switch (choice) {
                case 1 -> addCourse();
                case 2 -> listCourses();
                case 3 -> updateCourse();
                case 4 -> deleteCourse();
                case 0 -> {
                    return;
                }
                default -> {
                }
            }
        }
    }

    private void addCourse() {
        System.out.println("\n-- Add Course --");
        String code = InputUtil.readLine("Course code (e.g., CS101): ").toUpperCase();
        String name = InputUtil.readLine("Course name: ");
        int credits = InputUtil.readInt("Credits: ", 1, 12);
        if (code.isEmpty() || name.isEmpty()) {
            System.out.println("Code and name are required.");
            InputUtil.pause();
            return;
        }
        Course course = courseService.add(code, name, credits);
        System.out.println(course == null
                ? "A course with code " + code + " already exists."
                : "Course added with ID " + course.getId() + ".");
        InputUtil.pause();
    }

    private void listCourses() {
        System.out.println("\n-- All Courses --");
        printCourseTable(courseService.getAll());
        InputUtil.pause();
    }

    private void updateCourse() {
        System.out.println("\n-- Update Course --");
        int id = InputUtil.readInt("Course ID: ");
        Course course = courseService.getById(id);
        if (course == null) {
            System.out.println("Course not found.");
            InputUtil.pause();
            return;
        }
        System.out.println("Editing " + course.getCode() + " - " + course.getName() + ". Press Enter to keep a value.");
        String code = InputUtil.readLine("Code [" + course.getCode() + "]: ").toUpperCase();
        String name = InputUtil.readLine("Name [" + course.getName() + "]: ");
        String creditText = InputUtil.readLine("Credits [" + course.getCredits() + "]: ");
        int credits = course.getCredits();
        if (!creditText.isEmpty()) {
            try {
                credits = Integer.parseInt(creditText);
            } catch (NumberFormatException e) {
                System.out.println("Invalid credit value; keeping the old one.");
            }
        }
        boolean updated = courseService.update(id,
                code.isEmpty() ? course.getCode() : code,
                name.isEmpty() ? course.getName() : name,
                credits);
        System.out.println(updated ? "Course updated." : "Update failed (check that the code is unique).");
        InputUtil.pause();
    }

    private void deleteCourse() {
        System.out.println("\n-- Delete Course --");
        int id = InputUtil.readInt("Course ID: ");
        Course course = courseService.getById(id);
        if (course == null) {
            System.out.println("Course not found.");
            InputUtil.pause();
            return;
        }
        System.out.println("About to delete: " + course.getCode() + " - " + course.getName());
        if (!InputUtil.confirm("Are you sure? (y/n): ")) {
            System.out.println("Cancelled.");
            InputUtil.pause();
            return;
        }
        enrollmentService.deleteByCourse(id);
        attendanceService.deleteByCourse(id);
        boolean deleted = courseService.delete(id);
        System.out.println(deleted
                ? "Course deleted (its enrollments and attendance records were removed)."
                : "Delete failed.");
        InputUtil.pause();
    }

    // ---------- Enrollments and grades ----------

    private void enrollmentsMenu() {
        while (true) {
            printHeader("ENROLLMENTS & GRADES");
            System.out.println("1. Enroll student in course");
            System.out.println("2. Assign / update grade");
            System.out.println("3. View student transcript & GPA");
            System.out.println("4. View course roster");
            System.out.println("5. Remove enrollment");
            System.out.println("0. Back");
            int choice = InputUtil.readInt("Choose an option: ", 0, 5);
            switch (choice) {
                case 1 -> enrollStudent();
                case 2 -> assignGrade();
                case 3 -> viewTranscript();
                case 4 -> viewCourseRoster();
                case 5 -> removeEnrollment();
                case 0 -> {
                    return;
                }
                default -> {
                }
            }
        }
    }

    private void enrollStudent() {
        System.out.println("\n-- Enroll Student --");
        int studentId = InputUtil.readInt("Student ID: ");
        if (requireStudent(studentId) == null) {
            InputUtil.pause();
            return;
        }
        int courseId = InputUtil.readInt("Course ID: ");
        if (requireCourse(courseId) == null) {
            InputUtil.pause();
            return;
        }
        String semester = InputUtil.readLine("Semester (e.g., Fall 2026): ");
        if (semester.isEmpty()) {
            semester = "N/A";
        }
        boolean enrolled = enrollmentService.enroll(studentId, courseId, semester);
        System.out.println(enrolled
                ? "Enrollment added."
                : "That student is already enrolled in this course.");
        InputUtil.pause();
    }

    private void assignGrade() {
        System.out.println("\n-- Assign / Update Grade --");
        int studentId = InputUtil.readInt("Student ID: ");
        int courseId = InputUtil.readInt("Course ID: ");
        Enrollment enrollment = enrollmentService.find(studentId, courseId);
        if (enrollment == null) {
            System.out.println("No matching enrollment found.");
            InputUtil.pause();
            return;
        }
        String grade = readGrade();
        boolean saved = enrollmentService.setGrade(studentId, courseId, grade);
        System.out.println(saved
                ? (grade == null ? "Grade cleared." : "Grade saved: " + grade)
                : "Could not save the grade.");
        InputUtil.pause();
    }

    private void viewTranscript() {
        System.out.println("\n-- Student Transcript --");
        Student student = requireStudent(InputUtil.readInt("Student ID: "));
        if (student == null) {
            InputUtil.pause();
            return;
        }
        System.out.println("Student: " + student.getFullName() + " (ID " + student.getId() + ")");
        System.out.println();
        printTranscript(student.getId());
        InputUtil.pause();
    }

    private void viewCourseRoster() {
        System.out.println("\n-- Course Roster --");
        Course course = requireCourse(InputUtil.readInt("Course ID: "));
        if (course == null) {
            InputUtil.pause();
            return;
        }
        System.out.println(course.getCode() + " - " + course.getName() + " (" + course.getCredits() + " credits)");
        List<Enrollment> enrollments = enrollmentService.getByCourse(course.getId());
        if (enrollments.isEmpty()) {
            System.out.println("No students enrolled.");
        } else {
            for (Enrollment enrollment : enrollments) {
                Student student = studentService.getById(enrollment.getStudentId());
                String name = student == null ? "(deleted student)" : student.getFullName();
                System.out.printf("  Student %-4d | %-22s | %-12s | Grade: %s%n",
                        enrollment.getStudentId(), name, enrollment.getSemester(),
                        enrollment.getGrade() == null ? "-" : enrollment.getGrade());
            }
        }
        InputUtil.pause();
    }

    private void removeEnrollment() {
        System.out.println("\n-- Remove Enrollment --");
        int studentId = InputUtil.readInt("Student ID: ");
        int courseId = InputUtil.readInt("Course ID: ");
        Enrollment enrollment = enrollmentService.find(studentId, courseId);
        if (enrollment == null) {
            System.out.println("No matching enrollment found.");
            InputUtil.pause();
            return;
        }
        Student student = studentService.getById(studentId);
        Course course = courseService.getById(courseId);
        String label = (student == null ? "Student " + studentId : student.getFullName())
                + " / " + (course == null ? "Course " + courseId : course.getCode());
        if (!InputUtil.confirm("Remove enrollment for " + label + "? (y/n): ")) {
            System.out.println("Cancelled.");
            InputUtil.pause();
            return;
        }
        System.out.println(enrollmentService.remove(studentId, courseId)
                ? "Enrollment removed."
                : "Remove failed.");
        InputUtil.pause();
    }

    // ---------- Attendance ----------

    private void attendanceMenu() {
        while (true) {
            printHeader("ATTENDANCE");
            System.out.println("1. Mark attendance");
            System.out.println("2. View records by student");
            System.out.println("3. View records by course");
            System.out.println("4. View records for a student in a course");
            System.out.println("5. Attendance summary");
            System.out.println("0. Back");
            int choice = InputUtil.readInt("Choose an option: ", 0, 5);
            switch (choice) {
                case 1 -> markAttendance();
                case 2 -> viewAttendanceByStudent();
                case 3 -> viewAttendanceByCourse();
                case 4 -> viewAttendanceByStudentAndCourse();
                case 5 -> printAttendanceSummary();
                case 0 -> {
                    return;
                }
                default -> {
                }
            }
        }
    }

    private void markAttendance() {
        System.out.println("\n-- Mark Attendance --");
        int studentId = InputUtil.readInt("Student ID: ");
        if (requireStudent(studentId) == null) {
            InputUtil.pause();
            return;
        }
        int courseId = InputUtil.readInt("Course ID: ");
        if (requireCourse(courseId) == null) {
            InputUtil.pause();
            return;
        }
        java.time.LocalDate date = InputUtil.readDate("Date");
        AttendanceStatus status = InputUtil.readEnum("Status", AttendanceStatus.class);
        AttendanceRecord existing = attendanceService.find(studentId, courseId, date);
        attendanceService.mark(studentId, courseId, date, status);
        System.out.println(existing == null ? "Attendance recorded." : "Attendance updated.");
        InputUtil.pause();
    }

    private void viewAttendanceByStudent() {
        System.out.println("\n-- Attendance by Student --");
        Student student = requireStudent(InputUtil.readInt("Student ID: "));
        if (student == null) {
            InputUtil.pause();
            return;
        }
        System.out.println("Student: " + student.getFullName());
        printAttendance(student.getId(), null);
        InputUtil.pause();
    }

    private void viewAttendanceByCourse() {
        System.out.println("\n-- Attendance by Course --");
        Course course = requireCourse(InputUtil.readInt("Course ID: "));
        if (course == null) {
            InputUtil.pause();
            return;
        }
        System.out.println("Course: " + course.getCode() + " - " + course.getName());
        printAttendance(null, course.getId());
        InputUtil.pause();
    }

    private void viewAttendanceByStudentAndCourse() {
        System.out.println("\n-- Attendance by Student and Course --");
        int studentId = InputUtil.readInt("Student ID: ");
        int courseId = InputUtil.readInt("Course ID: ");
        System.out.println("Student " + studentId + " / Course " + courseId);
        printAttendance(studentId, courseId);
        InputUtil.pause();
    }

    private void printAttendanceSummary() {
        System.out.println("\n-- Attendance Summary --");
        System.out.println("1. For a student");
        System.out.println("2. For a course");
        System.out.println("3. For a student in a course");
        int scope = InputUtil.readInt("Choose scope: ", 1, 3);
        List<AttendanceRecord> records;
        if (scope == 1) {
            Student student = requireStudent(InputUtil.readInt("Student ID: "));
            if (student == null) {
                InputUtil.pause();
                return;
            }
            records = attendanceService.getByStudent(student.getId());
        } else if (scope == 2) {
            Course course = requireCourse(InputUtil.readInt("Course ID: "));
            if (course == null) {
                InputUtil.pause();
                return;
            }
            records = attendanceService.getByCourse(course.getId());
        } else {
            records = attendanceService.getByStudentAndCourse(
                    InputUtil.readInt("Student ID: "), InputUtil.readInt("Course ID: "));
        }
        if (records.isEmpty()) {
            System.out.println("No attendance records found.");
        } else {
            AttendanceService.Stats stats = attendanceService.summarize(records);
            System.out.printf("Records: %d | Present: %d | Absent: %d | Late: %d%n",
                    stats.total, stats.present, stats.absent, stats.late);
            System.out.printf("Attendance rate: %.1f%% (Present + Late count as attended)%n", stats.rate());
        }
        InputUtil.pause();
    }

    // ---------- Shared helpers ----------

    private Student requireStudent(int id) {
        Student student = studentService.getById(id);
        if (student == null) {
            System.out.println("Student not found.");
        }
        return student;
    }

    private Course requireCourse(int id) {
        Course course = courseService.getById(id);
        if (course == null) {
            System.out.println("Course not found.");
        }
        return course;
    }

    private String readGrade() {
        List<String> grades = EnrollmentService.validGrades().stream().sorted().collect(Collectors.toList());
        String options = String.join(", ", grades);
        while (true) {
            String grade = InputUtil.readLine("Grade (" + options + ", or blank to clear): ").toUpperCase();
            if (grade.isEmpty() || grade.equals("NONE")) {
                return null;
            }
            if (EnrollmentService.isValidGrade(grade)) {
                return grade;
            }
            System.out.println("Invalid grade. Choose one of: " + options);
        }
    }

    private void printTranscript(int studentId) {
        List<Enrollment> enrollments = enrollmentService.getByStudent(studentId);
        System.out.println("Enrollments:");
        if (enrollments.isEmpty()) {
            System.out.println("  None.");
        } else {
            System.out.println("  " + String.format("%-10s | %-28s | %-4s | %-12s | %s",
                    "Code", "Course", "Cred", "Semester", "Grade"));
            for (Enrollment enrollment : enrollments) {
                Course course = courseService.getById(enrollment.getCourseId());
                String code = course == null ? "?" : course.getCode();
                String name = course == null ? "(deleted course)" : course.getName();
                String credits = course == null ? "?" : String.valueOf(course.getCredits());
                System.out.println("  " + String.format("%-10s | %-28s | %-4s | %-12s | %s",
                        code, name, credits, enrollment.getSemester(),
                        enrollment.getGrade() == null ? "-" : enrollment.getGrade()));
            }
        }
        OptionalDouble gpa = enrollmentService.calculateGpa(studentId);
        System.out.println("GPA: " + (gpa.isPresent() ? String.format("%.2f", gpa.getAsDouble()) : "N/A"));
    }

    private void printAttendance(Integer studentId, Integer courseId) {
        List<AttendanceRecord> records;
        if (studentId != null && courseId != null) {
            records = attendanceService.getByStudentAndCourse(studentId, courseId);
        } else if (studentId != null) {
            records = attendanceService.getByStudent(studentId);
        } else if (courseId != null) {
            records = attendanceService.getByCourse(courseId);
        } else {
            records = new ArrayList<>();
        }
        System.out.println("Attendance:");
        if (records.isEmpty()) {
            System.out.println("  None recorded.");
            return;
        }
        records.stream()
                .sorted(Comparator.comparing(AttendanceRecord::getDate)
                        .thenComparingInt(AttendanceRecord::getStudentId))
                .forEach(record -> System.out.println("  " + record));
        AttendanceService.Stats stats = attendanceService.summarize(records);
        System.out.printf("  Present: %d | Absent: %d | Late: %d | Attendance rate: %.1f%%%n",
                stats.present, stats.absent, stats.late, stats.rate());
    }

    private void printStudentTable(Collection<Student> students) {
        String line = "----------------------------------------------------------------------------";
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        System.out.println(line);
        System.out.println(String.format("%-4s | %-22s | %-30s | %s", "ID", "Name", "Email", "Department"));
        System.out.println(line);
        for (Student student : students) {
            System.out.println(student);
        }
        System.out.println(line);
    }

    private void printCourseTable(Collection<Course> courses) {
        String line = "----------------------------------------------------------------------------";
        if (courses.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }
        System.out.println(line);
        System.out.println(String.format("%-4s | %-10s | %-30s | %s", "ID", "Code", "Name", "Credits"));
        System.out.println(line);
        for (Course course : courses) {
            System.out.println(course);
        }
        System.out.println(line);
    }

    private void printHeader(String title) {
        System.out.println("\n========================================");
        System.out.println(title);
        System.out.println("========================================");
    }
}
