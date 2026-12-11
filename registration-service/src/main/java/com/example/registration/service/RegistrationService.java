package com.example.registration.service;

import com.example.common.catalog.CourseCatalog;
import com.example.common.console.EventDisplay;
import com.example.common.event.CourseRegisteredEvent;
import com.example.registration.publisher.RegistrationPublisher;
import com.example.registration.repository.EventRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class RegistrationService {
    private final EventRepository repository;
    private final RegistrationPublisher publisher;

    public RegistrationService(EventRepository repository, RegistrationPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    public CourseRegisteredEvent register(String studentId, String courseCode, int credits) {
        CourseRegisteredEvent event = new CourseRegisteredEvent(UUID.randomUUID(), studentId, courseCode, credits);
        repository.save(event);
        System.out.printf("Đang gửi yêu cầu đăng ký môn %s...%n", CourseCatalog.nameOf(event.courseCode()));
        publisher.publish(event);
        System.out.println("\nĐăng ký môn học thành công.");
        EventDisplay.printDetails(event);
        return event;
    }

    public CourseRegisteredEvent replay(String id) {
        List<CourseRegisteredEvent> events = repository.findAll();
        CourseRegisteredEvent event;
        if ("cuoi".equalsIgnoreCase(id)) {
            if (events.isEmpty()) {
                throw new IllegalArgumentException("Bạn chưa có đăng ký nào để gửi lại.");
            }
            event = events.get(events.size() - 1);
        } else {
            UUID eventId;
            try {
                eventId = UUID.fromString(id);
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException("Mã thông báo không hợp lệ.");
            }
            event = repository.findById(eventId).orElseThrow(
                    () -> new IllegalArgumentException("Không tìm thấy thông báo tương ứng."));
        }
        System.out.printf("Đang gửi lại yêu cầu đăng ký môn %s...%n", CourseCatalog.nameOf(event.courseCode()));
        publisher.publish(event);
        System.out.println("\nĐã gửi lại thông báo đăng ký môn học.");
        EventDisplay.printDetails(event);
        return event;
    }

    public List<CourseRegisteredEvent> history() {
        return repository.findAll();
    }
}
