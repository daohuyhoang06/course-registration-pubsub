package com.example.tuition.repository;

import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Repository;

@Repository
public class TuitionRepository {
    private final Map<String, Long> totals = new HashMap<>();

    public synchronized long add(String studentId, long amount) {
        long total = Math.addExact(totalFor(studentId), amount);
        totals.put(studentId, total);
        return total;
    }

    public synchronized long totalFor(String studentId) {
        return totals.getOrDefault(studentId, 0L);
    }
}
