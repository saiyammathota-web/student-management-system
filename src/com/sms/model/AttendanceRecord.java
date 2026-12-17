package com.sms.model;

import java.time.LocalDate;

public class AttendanceRecord {
    private final int studentId;
    private final int courseId;
    private final LocalDate date;
    private AttendanceStatus status;

    public AttendanceRecord(int studentId, int courseId, LocalDate date, AttendanceStatus status) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.date = date;
        this.status = status;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public LocalDate getDate() {
        return date;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("%s | Student %-4d | Course %-4d | %s", date, studentId, courseId, status);
    }
}
