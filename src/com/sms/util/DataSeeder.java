package com.sms.util;

import com.sms.model.AttendanceStatus;
import com.sms.model.Course;
import com.sms.model.Student;
import com.sms.service.AttendanceService;
import com.sms.service.CourseService;
import com.sms.service.EnrollmentService;
import com.sms.service.StudentService;

import java.time.LocalDate;

public final class DataSeeder {
    private DataSeeder() {
    }

    public static void seed(StudentService studentService,
                            CourseService courseService,
                            EnrollmentService enrollmentService,
                            AttendanceService attendanceService) {
        Student alice = studentService.add("Alice", "Johnson", "alice.johnson@example.com", "Computer Science");
        Student bob = studentService.add("Bob", "Smith", "bob.smith@example.com", "Mathematics");
        Student carol = studentService.add("Carol", "Williams", "carol.w@example.com", "Computer Science");

        Course cs101 = courseService.add("CS101", "Intro to Programming", 4);
        Course cs201 = courseService.add("CS201", "Data Structures", 4);
        Course mth110 = courseService.add("MTH110", "Calculus I", 3);

        enrollmentService.enroll(alice.getId(), cs101.getId(), "Fall 2026");
        enrollmentService.setGrade(alice.getId(), cs101.getId(), "A");
        enrollmentService.enroll(alice.getId(), cs201.getId(), "Fall 2026");
        enrollmentService.setGrade(alice.getId(), cs201.getId(), "B+");
        enrollmentService.enroll(bob.getId(), mth110.getId(), "Fall 2026");
        enrollmentService.setGrade(bob.getId(), mth110.getId(), "B");
        enrollmentService.enroll(carol.getId(), cs101.getId(), "Fall 2026");
        enrollmentService.setGrade(carol.getId(), cs101.getId(), "A-");

        LocalDate firstDay = LocalDate.of(2026, 10, 5);
        LocalDate secondDay = LocalDate.of(2026, 10, 12);
        attendanceService.mark(alice.getId(), cs101.getId(), firstDay, AttendanceStatus.PRESENT);
        attendanceService.mark(alice.getId(), cs101.getId(), secondDay, AttendanceStatus.LATE);
        attendanceService.mark(bob.getId(), mth110.getId(), firstDay, AttendanceStatus.PRESENT);
        attendanceService.mark(carol.getId(), cs101.getId(), firstDay, AttendanceStatus.ABSENT);
    }
}
