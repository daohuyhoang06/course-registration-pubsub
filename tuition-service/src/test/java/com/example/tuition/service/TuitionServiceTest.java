package com.example.tuition.service;

import com.example.common.event.CourseRegisteredEvent;
import com.example.tuition.repository.ProcessedEventRepository;
import com.example.tuition.repository.TuitionRepository;
import java.util.UUID;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TuitionServiceTest {
    @Test
    void concurrentDuplicateDeliveriesOnlyChargeOnce() {
        var repository = new TuitionRepository();
        var service = new TuitionService(repository, new ProcessedEventRepository(), 500000);
        var event = new CourseRegisteredEvent(UUID.randomUUID(), "SV01", "INT101", 3);
        IntStream.range(0, 10).parallel().forEach(i -> service.process(event));
        assertThat(repository.totalFor("SV01")).isEqualTo(1500000);
    }

    @Test
    void differentEventsAccumulateForCorrectStudent() {
        var repository = new TuitionRepository();
        var service = new TuitionService(repository, new ProcessedEventRepository(), 500000);
        service.process(new CourseRegisteredEvent(UUID.randomUUID(), "SV01", "INT101", 3));
        service.process(new CourseRegisteredEvent(UUID.randomUUID(), "SV01", "INT102", 2));
        service.process(new CourseRegisteredEvent(UUID.randomUUID(), "SV02", "INT101", 3));
        assertThat(repository.totalFor("SV01")).isEqualTo(2500000);
        assertThat(repository.totalFor("SV02")).isEqualTo(1500000);
    }
}
