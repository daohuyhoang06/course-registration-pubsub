package com.example.common.console;

import com.example.common.catalog.CourseCatalog;
import com.example.common.event.CourseRegisteredEvent;

public final class EventDisplay {
    private EventDisplay() {
    }

    public static void printDetails(CourseRegisteredEvent event) {
        System.out.printf("Mã thông báo: %s%nMSV: %s%nMã môn: %s%nTên môn: %s%nSố tín chỉ: %d%n",
                event.eventId(), event.studentId(), event.courseCode(),
                CourseCatalog.nameOf(event.courseCode()), event.credits());
    }
}
