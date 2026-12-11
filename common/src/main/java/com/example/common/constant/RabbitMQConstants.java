package com.example.common.constant;

public final class RabbitMQConstants {
    public static final String EXCHANGE = "course.registered";
    public static final String EMAIL_QUEUE = "course.email.queue";
    public static final String TUITION_QUEUE = "course.tuition.queue";
    public static final String TIMETABLE_QUEUE = "course.timetable.queue";
    public static final String SHARED_QUEUE = "course.shared.queue";
    public static final String DEAD_LETTER_EXCHANGE = "course.failed";
    public static final String DEAD_LETTER_QUEUE = "course.failed.queue";

    private RabbitMQConstants() {
    }
}
