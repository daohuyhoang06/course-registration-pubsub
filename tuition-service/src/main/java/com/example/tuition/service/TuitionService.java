package com.example.tuition.service;

import com.example.common.console.EventDisplay;
import com.example.common.event.CourseRegisteredEvent;
import com.example.tuition.repository.ProcessedEventRepository;
import com.example.tuition.repository.TuitionRepository;
import java.text.NumberFormat;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TuitionService {
    private final TuitionRepository repository;
    private final ProcessedEventRepository processed;
    private final long pricePerCredit;

    public TuitionService(TuitionRepository repository, ProcessedEventRepository processed,
                          @Value("${app.tuition-per-credit:500000}") long pricePerCredit) {
        if (pricePerCredit <= 0) {
            throw new IllegalArgumentException("Đơn giá tín chỉ phải lớn hơn 0.");
        }
        this.repository = repository;
        this.processed = processed;
        this.pricePerCredit = pricePerCredit;
    }

    // Khóa chung cho bước kiểm tra trùng, cập nhật tiền và đánh dấu đã xử lý.
    public synchronized boolean process(CourseRegisteredEvent event) {
        if (processed.contains(event.eventId())) {
            System.out.println("\nHọc phí cho đăng ký này đã được ghi nhận trước đó.");
            EventDisplay.printDetails(event);
            System.out.printf("Tổng học phí không thay đổi: %s đồng.%n", money(repository.totalFor(event.studentId())));
            return false;
        }
        long amount = Math.multiplyExact((long) event.credits(), pricePerCredit);
        long total = repository.add(event.studentId(), amount);
        processed.markProcessed(event.eventId());
        System.out.println("\nĐã ghi nhận học phí đăng ký môn học.");
        EventDisplay.printDetails(event);
        System.out.printf("Đơn giá mỗi tín chỉ: %s đồng.%nHọc phí môn học: %s đồng.%nTổng học phí: %s đồng.%n",
                money(pricePerCredit), money(amount), money(total));
        return true;
    }

    private String money(long value) {
        return NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(value);
    }
}
