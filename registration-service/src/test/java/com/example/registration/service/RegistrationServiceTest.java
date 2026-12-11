package com.example.registration.service;

import com.example.registration.publisher.RegistrationPublisher;
import com.example.registration.repository.EventRepository;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class RegistrationServiceTest {
    @Test
    void replayUsesOriginalEventInsteadOfGeneratingNewUuid() {
        var publisher = mock(RegistrationPublisher.class);
        var service = new RegistrationService(new EventRepository(), publisher);
        var event = service.register("SV01", "INT101", 3);

        assertThat(service.replay(event.eventId().toString())).isSameAs(event);
        assertThat(service.replay("cuoi")).isSameAs(event);
        verify(publisher, times(3)).publish(event);
        assertThat(service.history()).containsExactly(event);
    }

    @Test
    void eventRemainsAvailableIfBrokerIsUnavailable() {
        var publisher = mock(RegistrationPublisher.class);
        doThrow(new IllegalStateException("Không kết nối được RabbitMQ.")).when(publisher).publish(any());
        var service = new RegistrationService(new EventRepository(), publisher);

        assertThatIllegalStateException().isThrownBy(() -> service.register("SV01", "INT101", 3));
        assertThat(service.history()).hasSize(1);
    }
}
