package com.example.registration.runner;

import com.example.common.catalog.CourseCatalog;
import com.example.common.console.EventDisplay;
import com.example.common.event.CourseRegisteredEvent;
import com.example.registration.service.RegistrationService;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class RegistrationRunner implements CommandLineRunner {
    private static final String STUDENT_NAME = "Đào Huy Hoàng";
    private static final String STUDENT_ID = "23020666";
    private final RegistrationService service;
    private final ConfigurableApplicationContext context;

    public RegistrationRunner(RegistrationService service, ConfigurableApplicationContext context) {
        this.service = service;
        this.context = context;
    }

    @Override
    public void run(String... args) {
        System.out.println("=== ĐĂNG KÝ MÔN HỌC ===");
        System.out.println("Họ tên sinh viên: " + STUDENT_NAME);
        System.out.println("MSV: " + STUDENT_ID);
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
        try {
            boolean running = true;
            while (running) {
                System.out.println("\n1. Đăng ký môn học mới");
                System.out.println("2. Xem lịch sử thông báo");
                System.out.println("3. Gửi lại thông báo cũ");
                System.out.println("0. Thoát");
                switch (readChoice(scanner, 3)) {
                    case 1 -> running = registerCourses(scanner);
                    case 2 -> showHistory();
                    case 3 -> running = resendEvent(scanner);
                    default -> running = false;
                }
            }
            System.out.println("Cảm ơn bạn đã sử dụng chương trình đăng ký môn học!");
        } finally {
            context.close();
        }
    }

    private boolean registerCourses(Scanner scanner) {
        while (true) {
            printCourses();
            int choice = readChoice(scanner, CourseCatalog.COURSES.size());
            if (choice <= 0) {
                return choice == 0;
            }
            var course = CourseCatalog.COURSES.get(choice - 1);
            try {
                service.register(STUDENT_ID, course.code(), course.credits());
            } catch (IllegalArgumentException | IllegalStateException exception) {
                System.out.println(exception.getMessage());
            }
        }
    }

    private List<CourseRegisteredEvent> showHistory() {
        List<CourseRegisteredEvent> events = service.history();
        System.out.println("\n=== LỊCH SỬ THÔNG BÁO ===");
        if (events.isEmpty()) {
            System.out.println("Bạn chưa có thông báo nào. Hãy đăng ký môn học trước.");
        }
        for (int i = 0; i < events.size(); i++) {
            System.out.printf("%nThông báo số %d:%n", i + 1);
            EventDisplay.printDetails(events.get(i));
        }
        return events;
    }

    private boolean resendEvent(Scanner scanner) {
        List<CourseRegisteredEvent> events = showHistory();
        if (events.isEmpty()) {
            return true;
        }
        System.out.println("\nChọn số thứ tự của thông báo muốn gửi lại.");
        System.out.println("0. Quay lại menu chính");
        int choice = readChoice(scanner, events.size());
        if (choice <= 0) {
            return choice == 0;
        }
        try {
            service.replay(events.get(choice - 1).eventId().toString());
        } catch (IllegalArgumentException | IllegalStateException exception) {
            System.out.println(exception.getMessage());
        }
        return true;
    }

    // -1 báo kết thúc đầu vào để cả menu con và menu chính thoát an toàn.
    private int readChoice(Scanner scanner, int maximum) {
        while (true) {
            System.out.print("Lựa chọn của bạn: ");
            if (!scanner.hasNextLine()) {
                return -1;
            }
            try {
                int choice = Integer.parseInt(scanner.nextLine().strip());
                if (choice >= 0 && choice <= maximum) {
                    return choice;
                }
            } catch (NumberFormatException ignored) {
                // Hướng dẫn chung cho cả nhập chữ, số ngoài phạm vi và dòng trống.
            }
            System.out.printf("Vui lòng nhập số từ 0 đến %d.%n", maximum);
        }
    }

    private void printCourses() {
        System.out.println("\nDanh sách môn học:");
        System.out.printf("%-5s %-10s %-36s %s%n", "Chọn", "Mã môn", "Tên môn học", "Số tín chỉ");
        for (int i = 0; i < CourseCatalog.COURSES.size(); i++) {
            var course = CourseCatalog.COURSES.get(i);
            System.out.printf("%-5d %-10s %-36s %d%n", i + 1, course.code(), course.name(), course.credits());
        }
        System.out.println("0. Quay lại menu chính");
    }
}
