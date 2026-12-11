package com.example.email.service;

import com.example.common.event.CourseRegisteredEvent;
import com.example.email.repository.ProcessedEventRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EmailServiceTest {
    @Test
    void repeatedEventIsSkippedInSameProcess() {
        var service = new EmailService(new ProcessedEventRepository());
        var event = new CourseRegisteredEvent(UUID.randomUUID(), "SV01", "INT101", 3);
        assertThat(service.process(event)).isTrue();
        assertThat(service.process(event)).isFalse();
    }
}
