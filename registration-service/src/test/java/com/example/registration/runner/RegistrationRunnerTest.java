package com.example.registration.runner;

import com.example.registration.service.RegistrationService;
import com.example.registration.publisher.RegistrationPublisher;
import com.example.registration.repository.EventRepository;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.context.ConfigurableApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class RegistrationRunnerTest {
    @Test
    void menuRegistersSixCoursesForFixedStudentWithoutRequestingAnId() {
        var service = mock(RegistrationService.class);
        String output = runMenu(service, "1\n1\n2\n3\n4\n5\n6\n0\n0\n");

        for (int i = 1; i <= 6; i++) {
            verify(service).register("23020666", "IT10" + i, 3);
        }
        assertThat(output).startsWith("=== ĐĂNG KÝ MÔN HỌC ===" + System.lineSeparator()
                + "Họ tên sinh viên: Đào Huy Hoàng" + System.lineSeparator()
                + "MSV: 23020666" + System.lineSeparator());
        assertThat(output).contains("1. Đăng ký môn học mới", "2. Xem lịch sử thông báo", "3. Gửi lại thông báo cũ");
        assertThat(output).doesNotContain("gui-lai", "danh-sach", "tro-giup", "RAM", "queue", "UUID");
    }

    @Test
    void invalidSelectionsDoNotCreateARegistration() {
        var service = mock(RegistrationService.class);
        String output = runMenu(service, "abc\n\n-1\n7\n0\n");
        verifyNoInteractions(service);
        assertThat(output).contains("Vui lòng nhập số từ 0 đến 3");
    }

    @Test
    void sendingFailureDoesNotCloseMenuOrClaimSuccess() {
        var service = mock(RegistrationService.class);
        doThrow(new IllegalStateException("Vui lòng kiểm tra kết nối và thử lại sau."))
                .when(service).register("23020666", "IT101", 3);
        String output = runMenu(service, "1\n1\n2\n0\n0\n");
        verify(service).register("23020666", "IT102", 3);
        assertThat(output).contains("Vui lòng kiểm tra kết nối").doesNotContain("Đăng ký thành công");
    }

    @Test
    void historyAndNumericResendUseTheSameStoredMessage() {
        var publisher = mock(RegistrationPublisher.class);
        var service = new RegistrationService(new EventRepository(), publisher);
        // Đăng ký một môn, trở về, xem lịch sử, gửi lại thông báo số 1, rồi thoát.
        String output = runMenu(service, "1\n1\n0\n2\n3\n1\n0\n");
        var event = service.history().get(0);

        verify(publisher, times(2)).publish(event);
        assertThat(service.history()).hasSize(1);
        assertThat(output).contains("Thông báo số 1:", "Mã thông báo: " + event.eventId(),
                "MSV: 23020666", "Mã môn: IT101", "Tên môn: Lập trình cơ bản",
                "Đã gửi lại thông báo đăng ký môn học.");
        assertThat(output).doesNotContain("UUID", "|", "RAM", "queue");
    }

    @Test
    void emptyHistoryExplainsHowToCreateFirstMessage() {
        var service = new RegistrationService(new EventRepository(), mock(RegistrationPublisher.class));
        String output = runMenu(service, "2\n3\n0\n");
        assertThat(output).contains("Bạn chưa có thông báo nào. Hãy đăng ký môn học trước.");
        assertThat(output).doesNotContain("Chọn số thứ tự của thông báo muốn gửi lại");
    }

    @Test
    void endOfInputInCourseSubmenuClosesApplication() {
        String output = runMenu(mock(RegistrationService.class), "1\n");
        assertThat(output).contains("Danh sách môn học:", "Cảm ơn bạn đã sử dụng chương trình");
    }

    private String runMenu(RegistrationService service, String input) {
        var originalIn = System.in;
        var originalOut = System.out;
        var output = new ByteArrayOutputStream();
        var context = mock(ConfigurableApplicationContext.class);
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            new RegistrationRunner(service, context).run();
            verify(context).close();
            return output.toString(StandardCharsets.UTF_8);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
    }
}
