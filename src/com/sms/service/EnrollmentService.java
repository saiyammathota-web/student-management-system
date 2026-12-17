package com.sms.service;

import com.sms.model.Course;
import com.sms.model.Enrollment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;

public class EnrollmentService {
    private static final Map<String, Double> GRADE_POINTS;

    static {
        Map<String, Double> points = new HashMap<>();
        points.put("A", 4.0);
        points.put("A-", 3.7);
        points.put("B+", 3.3);
        points.put("B", 3.0);
        points.put("B-", 2.7);
        points.put("C+", 2.3);
        points.put("C", 2.0);
        points.put("C-", 1.7);
        points.put("D+", 1.3);
        points.put("D", 1.0);
        points.put("D-", 0.7);
        points.put("F", 0.0);
        GRADE_POINTS = Collections.unmodifiableMap(points);
    }

    private final List<Enrollment> enrollments = new ArrayList<>();
    private final CourseService courseService;

    public EnrollmentService(CourseService courseService) {
        this.courseService = courseService;
    }

    public boolean enroll(int studentId, int courseId, String semester) {
        if (find(studentId, courseId) != null) {
            return false;
        }
        enrollments.add(new Enrollment(studentId, courseId, semester, null));
        return true;
    }

    public Enrollment find(int studentId, int courseId) {
        return enrollments.stream()
                .filter(e -> e.getStudentId() == studentId && e.getCourseId() == courseId)
                .findFirst()
                .orElse(null);
    }

    /** Pass null grade to clear a previously recorded grade. */
    public boolean setGrade(int studentId, int courseId, String grade) {
        if (grade != null && !isValidGrade(grade)) {
            return false;
        }
        Enrollment enrollment = find(studentId, courseId);
        if (enrollment == null) {
            return false;
        }
        enrollment.setGrade(grade == null ? null : grade.toUpperCase());
        return true;
    }

    public List<Enrollment> getByStudent(int studentId) {
        return enrollments.stream()
                .filter(e -> e.getStudentId() == studentId)
                .collect(java.util.stream.Collectors.toList());
    }

    public List<Enrollment> getByCourse(int courseId) {
        return enrollments.stream()
                .filter(e -> e.getCourseId() == courseId)
                .collect(java.util.stream.Collectors.toList());
    }

    public boolean remove(int studentId, int courseId) {
        return enrollments.removeIf(e -> e.getStudentId() == studentId && e.getCourseId() == courseId);
    }

    public void deleteByStudent(int studentId) {
        enrollments.removeIf(e -> e.getStudentId() == studentId);
    }

    public void deleteByCourse(int courseId) {
        enrollments.removeIf(e -> e.getCourseId() == courseId);
    }

    /** Credit-weighted GPA across graded enrollments; empty when nothing is graded. */
    public OptionalDouble calculateGpa(int studentId) {
        double earnedPoints = 0.0;
        double totalCredits = 0.0;
        for (Enrollment enrollment : getByStudent(studentId)) {
            if (enrollment.getGrade() == null) {
                continue;
            }
            Course course = courseService.getById(enrollment.getCourseId());
            if (course == null || course.getCredits() <= 0) {
                continue;
            }
            double credits = course.getCredits();
            earnedPoints += GRADE_POINTS.get(enrollment.getGrade()) * credits;
            totalCredits += credits;
        }
        return totalCredits == 0.0
                ? OptionalDouble.empty()
                : OptionalDouble.of(earnedPoints / totalCredits);
    }

    public static boolean isValidGrade(String grade) {
        return grade != null && GRADE_POINTS.containsKey(grade.toUpperCase());
    }

    public static Set<String> validGrades() {
        return GRADE_POINTS.keySet();
    }
}
