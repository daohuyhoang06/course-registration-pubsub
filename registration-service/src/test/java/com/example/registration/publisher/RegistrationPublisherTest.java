package com.example.registration.publisher;

import com.example.common.constant.RabbitMQConstants;
import com.example.common.event.CourseRegisteredEvent;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.ReturnedMessage;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

class RegistrationPublisherTest {
    @Test
    void publishMarksMessagePersistentAndWaitsForBrokerAck() {
        var template = mock(RabbitTemplate.class);
        var event = new CourseRegisteredEvent(UUID.randomUUID(), "SV01", "INT101", 3);
        doAnswer(invocation -> {
            MessagePostProcessor processor = invocation.getArgument(3);
            Message message = processor.postProcessMessage(new Message(new byte[0], new MessageProperties()));
            assertThat(message.getMessageProperties().getDeliveryMode()).isEqualTo(MessageDeliveryMode.PERSISTENT);
            assertThat(message.getMessageProperties().getMessageId()).isEqualTo(event.eventId().toString());
            CorrelationData correlation = invocation.getArgument(4);
            correlation.getFuture().complete(new CorrelationData.Confirm(true, null));
            return null;
        }).when(template).convertAndSend(eq(RabbitMQConstants.EXCHANGE), eq(""), eq(event),
                any(MessagePostProcessor.class), any(CorrelationData.class));

        new RegistrationPublisher(template).publish(event);
    }

    @Test
    void returnedMessageIsFailureEvenIfExchangeAcknowledgesPublish() {
        var template = mock(RabbitTemplate.class);
        var event = new CourseRegisteredEvent(UUID.randomUUID(), "SV01", "INT101", 3);
        doAnswer(invocation -> {
            CorrelationData correlation = invocation.getArgument(4);
            correlation.setReturned(new ReturnedMessage(new Message(new byte[0], new MessageProperties()),
                    312, "NO_ROUTE", RabbitMQConstants.EXCHANGE, ""));
            correlation.getFuture().complete(new CorrelationData.Confirm(true, null));
            return null;
        }).when(template).convertAndSend(eq(RabbitMQConstants.EXCHANGE), eq(""), eq(event),
                any(MessagePostProcessor.class), any(CorrelationData.class));

        assertThatIllegalStateException().isThrownBy(() -> new RegistrationPublisher(template).publish(event));
    }
}
