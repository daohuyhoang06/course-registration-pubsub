package com.example.common.catalog;

import java.util.List;

public final class CourseCatalog {
    public static final List<Course> COURSES = List.of(
            new Course("IT101", "Lập trình cơ bản", 3),
            new Course("IT102", "Lập trình hướng đối tượng", 3),
            new Course("IT103", "Cấu trúc dữ liệu và giải thuật", 3),
            new Course("IT104", "Cơ sở dữ liệu", 3),
            new Course("IT105", "Mạng máy tính", 3),
            new Course("IT106", "Hệ điều hành", 3)
    );

    private CourseCatalog() {
    }

    public static String nameOf(String courseCode) {
        return COURSES.stream()
                .filter(course -> course.code().equals(courseCode))
                .map(Course::name)
                .findFirst()
                .orElse(courseCode);
    }

    public record Course(String code, String name, int credits) {
    }
}
