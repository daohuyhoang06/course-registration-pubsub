package com.example.timetable.service;

import com.example.common.event.CourseRegisteredEvent;
import com.example.timetable.model.RegisteredCourse;
import com.example.timetable.repository.ProcessedEventRepository;
import com.example.timetable.repository.TimetableRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TimetableServiceTest {
    @Test
    void replayDoesNotAddCourseTwiceAndStudentsHaveSeparateTimetables() {
        var repository = new TimetableRepository();
        var service = new TimetableService(repository, new ProcessedEventRepository());
        var event = new CourseRegisteredEvent(UUID.randomUUID(), "SV01", "INT101", 3);
        assertThat(service.process(event)).isTrue();
        assertThat(service.process(event)).isFalse();
        service.process(new CourseRegisteredEvent(UUID.randomUUID(), "SV01", "INT102", 2));
        service.process(new CourseRegisteredEvent(UUID.randomUUID(), "SV02", "INT103", 4));
        assertThat(repository.findByStudent("SV01")).containsExactly(
                new RegisteredCourse("INT101", 3), new RegisteredCourse("INT102", 2));
        assertThat(repository.findByStudent("SV02")).containsExactly(new RegisteredCourse("INT103", 4));
    }
}
