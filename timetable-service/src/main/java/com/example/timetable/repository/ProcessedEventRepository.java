package com.example.timetable.repository;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class ProcessedEventRepository {
    private final Set<UUID> processed = new HashSet<>();

    public synchronized boolean contains(UUID eventId) {
        return processed.contains(eventId);
    }

    public synchronized void markProcessed(UUID eventId) {
        processed.add(eventId);
    }
}
