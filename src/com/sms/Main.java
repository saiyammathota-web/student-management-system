package com.sms;

import com.sms.service.AttendanceService;
import com.sms.service.CourseService;
import com.sms.service.EnrollmentService;
import com.sms.service.StudentService;
import com.sms.ui.ConsoleUI;
import com.sms.util.DataSeeder;
import com.sms.util.InputUtil;

public class Main {
    public static void main(String[] args) {
        StudentService studentService = new StudentService();
        CourseService courseService = new CourseService();
        EnrollmentService enrollmentService = new EnrollmentService(courseService);
        AttendanceService attendanceService = new AttendanceService();

        if (InputUtil.confirm("Load sample data for a quick demo? (y/n): ")) {
            DataSeeder.seed(studentService, courseService, enrollmentService, attendanceService);
            System.out.println("Sample data loaded.\n");
        }

        new ConsoleUI(studentService, courseService, enrollmentService, attendanceService).run();
    }
}
