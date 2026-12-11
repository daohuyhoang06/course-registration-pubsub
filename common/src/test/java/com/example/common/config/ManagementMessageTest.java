package com.example.common.config;

import com.example.common.event.CourseRegisteredEvent;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import static org.assertj.core.api.Assertions.assertThat;

class ManagementMessageTest {
    @Test
    void jsonFromManagementUiDoesNotRequireJavaTypeHeaders() {
        UUID id = UUID.randomUUID();
        String json = """
                {"eventId":"%s","studentId":"23020666","courseCode":"IT101","credits":3}
                """.formatted(id);
        var properties = new MessageProperties();
        properties.setContentType("application/json");
        // Listener suy ra kiểu tham số từ phương thức receive, không cần header __TypeId__.
        properties.setInferredArgumentType(CourseRegisteredEvent.class);
        var message = new Message(json.getBytes(StandardCharsets.UTF_8), properties);

        assertThat(new RabbitMQConfig().messageConverter().fromMessage(message))
                .isEqualTo(new CourseRegisteredEvent(id, "23020666", "IT101", 3));
    }
}
