package com.example.registration.repository;

import com.example.common.event.CourseRegisteredEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class EventRepository {
    private final Map<UUID, CourseRegisteredEvent> events = new LinkedHashMap<>();

    public synchronized void save(CourseRegisteredEvent event) {
        events.putIfAbsent(event.eventId(), event);
    }

    public synchronized Optional<CourseRegisteredEvent> findById(UUID id) {
        return Optional.ofNullable(events.get(id));
    }

    public synchronized List<CourseRegisteredEvent> findAll() {
        return List.copyOf(events.values());
    }
}
