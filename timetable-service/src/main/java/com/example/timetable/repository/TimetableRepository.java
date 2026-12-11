package com.example.timetable.repository;

import com.example.timetable.model.RegisteredCourse;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Repository;

@Repository
public class TimetableRepository {
    private final Map<String, Map<String, RegisteredCourse>> coursesByStudent = new HashMap<>();

    public synchronized void add(String studentId, RegisteredCourse course) {
        coursesByStudent.computeIfAbsent(studentId, key -> new LinkedHashMap<>())
                .putIfAbsent(course.courseCode(), course);
    }

    public synchronized List<RegisteredCourse> findByStudent(String studentId) {
        Map<String, RegisteredCourse> courses = coursesByStudent.get(studentId);
        return courses == null ? List.of() : List.copyOf(courses.values());
    }
}
