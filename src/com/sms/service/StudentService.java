package com.sms.service;

import com.sms.model.Student;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StudentService {
    private final Map<Integer, Student> students = new LinkedHashMap<>();
    private int nextId = 1;

    public Student add(String firstName, String lastName, String email, String department) {
        Student student = new Student(nextId++, firstName, lastName, email, department);
        students.put(student.getId(), student);
        return student;
    }

    public Collection<Student> getAll() {
        return students.values();
    }

    public Student getById(int id) {
        return students.get(id);
    }

    public boolean update(int id, String firstName, String lastName, String email, String department) {
        Student student = students.get(id);
        if (student == null) {
            return false;
        }
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        student.setDepartment(department);
        return true;
    }

    public boolean delete(int id) {
        return students.remove(id) != null;
    }

    public List<Student> search(String nameQuery, String departmentQuery) {
        String name = nameQuery == null ? "" : nameQuery.trim().toLowerCase();
        String department = departmentQuery == null ? "" : departmentQuery.trim().toLowerCase();
        return students.values().stream()
                .filter(s -> name.isEmpty() || s.getFullName().toLowerCase().contains(name))
                .filter(s -> department.isEmpty() || s.getDepartment().toLowerCase().contains(department))
                .collect(Collectors.toList());
    }
}
