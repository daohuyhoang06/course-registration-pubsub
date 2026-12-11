package com.example.common.event;

import java.util.Locale;
import java.util.UUID;

public record CourseRegisteredEvent(UUID eventId, String studentId, String courseCode, int credits) {
    public CourseRegisteredEvent {
        if (eventId == null) {
            throw new IllegalArgumentException("Mã sự kiện không được để trống.");
        }
        if (studentId == null || studentId.isBlank() || courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Mã sinh viên và mã môn không được để trống.");
        }
        if (credits <= 0) {
            throw new IllegalArgumentException("Số tín chỉ phải là số nguyên dương.");
        }
        studentId = studentId.strip().toUpperCase(Locale.ROOT);
        courseCode = courseCode.strip().toUpperCase(Locale.ROOT);
    }
}
