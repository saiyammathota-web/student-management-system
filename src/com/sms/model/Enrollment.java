package com.sms.model;

public class Enrollment {
    private final int studentId;
    private final int courseId;
    private String semester;
    private String grade;

    public Enrollment(int studentId, int courseId, String semester, String grade) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.semester = semester;
        this.grade = grade;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    @Override
    public String toString() {
        return String.format("Student %-4d | Course %-4d | %-10s | Grade: %s",
                studentId, courseId, semester, grade == null ? "-" : grade);
    }
}
