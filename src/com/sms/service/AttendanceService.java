package com.sms.service;

import com.sms.model.AttendanceRecord;
import com.sms.model.AttendanceStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AttendanceService {
    private final List<AttendanceRecord> records = new ArrayList<>();

    /** Marking the same student/course/date again updates the existing record. */
    public void mark(int studentId, int courseId, LocalDate date, AttendanceStatus status) {
        AttendanceRecord existing = find(studentId, courseId, date);
        if (existing != null) {
            existing.setStatus(status);
        } else {
            records.add(new AttendanceRecord(studentId, courseId, date, status));
        }
    }

    public AttendanceRecord find(int studentId, int courseId, LocalDate date) {
        return records.stream()
                .filter(r -> r.getStudentId() == studentId
                        && r.getCourseId() == courseId
                        && r.getDate().equals(date))
                .findFirst()
                .orElse(null);
    }

    public List<AttendanceRecord> getByStudent(int studentId) {
        return records.stream()
                .filter(r -> r.getStudentId() == studentId)
                .collect(java.util.stream.Collectors.toList());
    }

    public List<AttendanceRecord> getByCourse(int courseId) {
        return records.stream()
                .filter(r -> r.getCourseId() == courseId)
                .collect(java.util.stream.Collectors.toList());
    }

    public List<AttendanceRecord> getByStudentAndCourse(int studentId, int courseId) {
        return records.stream()
                .filter(r -> r.getStudentId() == studentId && r.getCourseId() == courseId)
                .collect(java.util.stream.Collectors.toList());
    }

    public void deleteByStudent(int studentId) {
        records.removeIf(r -> r.getStudentId() == studentId);
    }

    public void deleteByCourse(int courseId) {
        records.removeIf(r -> r.getCourseId() == courseId);
    }

    public Stats summarize(List<AttendanceRecord> records) {
        int present = 0;
        int absent = 0;
        int late = 0;
        for (AttendanceRecord record : records) {
            switch (record.getStatus()) {
                case PRESENT -> present++;
                case ABSENT -> absent++;
                case LATE -> late++;
            }
        }
        return new Stats(present, absent, late);
    }

    public static class Stats {
        public final int present;
        public final int absent;
        public final int late;
        public final int total;

        private Stats(int present, int absent, int late) {
            this.present = present;
            this.absent = absent;
            this.late = late;
            this.total = present + absent + late;
        }

        /** Present and Late both count as attended. */
        public double rate() {
            return total == 0 ? 0.0 : 100.0 * (present + late) / total;
        }
    }
}
