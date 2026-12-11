package com.example.common.config;

import com.example.common.constant.RabbitMQConstants;
import com.example.common.event.CourseRegisteredEvent;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.Queue;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class RabbitMQConfigTest {
    private final RabbitMQConfig config = new RabbitMQConfig();

    @Test
    void normalTopologyHasThreeDurableSubscriberQueuesAndDeadLetterQueue() {
        var topology = config.rabbitTopology(false);
        assertThat(topology.getDeclarablesByType(Queue.class)).hasSize(4).allSatisfy(queue -> {
            assertThat(queue.isDurable()).isTrue();
            assertThat(queue.isExclusive()).isFalse();
            assertThat(queue.isAutoDelete()).isFalse();
        });
        assertThat(topology.getDeclarablesByType(FanoutExchange.class)).hasSize(2)
                .allSatisfy(exchange -> assertThat(exchange.isDurable()).isTrue());
    }

    @Test
    void sharedQueueIsAddedOnlyInDemoMode() {
        assertThat(config.rabbitTopology(true).getDeclarablesByType(Queue.class))
                .extracting(Queue::getName).contains(RabbitMQConstants.SHARED_QUEUE);
        assertThat(config.rabbitTopology(false).getDeclarablesByType(Queue.class))
                .extracting(Queue::getName).doesNotContain(RabbitMQConstants.SHARED_QUEUE);
    }

    @Test
    void jsonRoundTripPreservesUuidAndPayload() {
        var event = new CourseRegisteredEvent(UUID.randomUUID(), "sv01", "int101", 3);
        var converter = config.messageConverter();
        Message message = converter.toMessage(event, new MessageProperties());
        assertThat(converter.fromMessage(message)).isEqualTo(event);
        assertThat(event.studentId()).isEqualTo("SV01");
    }

    @Test
    void invalidCreditsAreRejected() {
        assertThatIllegalArgumentException().isThrownBy(
                () -> new CourseRegisteredEvent(UUID.randomUUID(), "SV01", "INT101", 0));
    }
}
