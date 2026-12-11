package com.example.timetable.service;

import com.example.common.catalog.CourseCatalog;
import com.example.common.console.EventDisplay;
import com.example.common.event.CourseRegisteredEvent;
import com.example.timetable.model.RegisteredCourse;
import com.example.timetable.repository.ProcessedEventRepository;
import com.example.timetable.repository.TimetableRepository;
import org.springframework.stereotype.Service;

@Service
public class TimetableService {
    private final TimetableRepository repository;
    private final ProcessedEventRepository processed;

    public TimetableService(TimetableRepository repository, ProcessedEventRepository processed) {
        this.repository = repository;
        this.processed = processed;
    }

    public synchronized boolean process(CourseRegisteredEvent event) {
        if (processed.contains(event.eventId())) {
            System.out.println("\nMôn học trong đăng ký này đã được cập nhật trước đó.");
            EventDisplay.printDetails(event);
            return false;
        }
        repository.add(event.studentId(), new RegisteredCourse(event.courseCode(), event.credits()));
        processed.markProcessed(event.eventId());
        System.out.println("\nĐã cập nhật danh sách môn học.");
        EventDisplay.printDetails(event);
        System.out.println("\nCác môn đã đăng ký:");
        for (var course : repository.findByStudent(event.studentId())) {
            System.out.printf("%nMã môn: %s%nTên môn: %s%nSố tín chỉ: %d%n",
                    course.courseCode(), CourseCatalog.nameOf(course.courseCode()), course.credits());
        }
        return true;
    }
}
