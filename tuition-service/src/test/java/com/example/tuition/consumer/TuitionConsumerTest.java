package com.example.tuition.consumer;

import com.example.common.event.CourseRegisteredEvent;
import com.example.tuition.service.TuitionService;
import com.rabbitmq.client.Channel;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;

import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class TuitionConsumerTest {
    @Test
    void ackOccursAfterProcessingIncludingDuplicate() throws Exception {
        var service = mock(TuitionService.class); // false cũng là xử lý xong (event trùng).
        var channel = mock(Channel.class);
        var event = new CourseRegisteredEvent(UUID.randomUUID(), "SV01", "INT101", 3);
        MessageProperties properties = new MessageProperties();
        properties.setDeliveryTag(7);

        new TuitionConsumer(service).receive(event, new Message(new byte[0], properties), channel);
        var order = inOrder(service, channel);
        order.verify(service).process(event);
        order.verify(channel).basicAck(7, false);
    }

    @Test
    void failedProcessingDoesNotAck() {
        var service = mock(TuitionService.class);
        var channel = mock(Channel.class);
        var event = new CourseRegisteredEvent(UUID.randomUUID(), "SV01", "INT101", 3);
        doThrow(new IllegalStateException("Lỗi xử lý.")).when(service).process(event);
        assertThatIllegalStateException().isThrownBy(() -> new TuitionConsumer(service)
                .receive(event, new Message(new byte[0], new MessageProperties()), channel));
        verifyNoInteractions(channel);
    }
}
