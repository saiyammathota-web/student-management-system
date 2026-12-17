package com.sms.service;

import com.sms.model.Course;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class CourseService {
    private final Map<Integer, Course> courses = new LinkedHashMap<>();
    private int nextId = 1;

    /** Returns null when a course with the same code already exists. */
    public Course add(String code, String name, int credits) {
        if (findByCode(code) != null) {
            return null;
        }
        Course course = new Course(nextId++, code, name, credits);
        courses.put(course.getId(), course);
        return course;
    }

    public Collection<Course> getAll() {
        return courses.values();
    }

    public Course getById(int id) {
        return courses.get(id);
    }

    public Course findByCode(String code) {
        return courses.values().stream()
                .filter(c -> c.getCode().equalsIgnoreCase(code.trim()))
                .findFirst()
                .orElse(null);
    }

    /** Returns false when the course does not exist or the new code is taken. */
    public boolean update(int id, String code, String name, int credits) {
        Course course = courses.get(id);
        if (course == null) {
            return false;
        }
        for (Course other : courses.values()) {
            if (other.getId() != id && other.getCode().equalsIgnoreCase(code.trim())) {
                return false;
            }
        }
        course.setCode(code);
        course.setName(name);
        course.setCredits(credits);
        return true;
    }

    public boolean delete(int id) {
        return courses.remove(id) != null;
    }
}
