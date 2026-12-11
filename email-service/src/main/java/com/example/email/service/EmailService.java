package com.example.email.service;

import com.example.common.console.EventDisplay;
import com.example.common.event.CourseRegisteredEvent;
import com.example.email.repository.ProcessedEventRepository;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final ProcessedEventRepository processed;

    public EmailService(ProcessedEventRepository processed) {
        this.processed = processed;
    }

    public synchronized boolean process(CourseRegisteredEvent event) {
        if (processed.contains(event.eventId())) {
            System.out.println("\nEmail xác nhận cho đăng ký này đã được gửi trước đó.");
            EventDisplay.printDetails(event);
            return false;
        }
        System.out.println("\nĐã gửi email xác nhận đăng ký môn học.");
        EventDisplay.printDetails(event);
        processed.markProcessed(event.eventId());
        return true;
    }
}
