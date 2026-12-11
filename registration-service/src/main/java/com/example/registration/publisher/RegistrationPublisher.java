package com.example.registration.publisher;

import com.example.common.constant.RabbitMQConstants;
import com.example.common.event.CourseRegisteredEvent;
import java.util.concurrent.TimeUnit;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RegistrationPublisher {
    private final RabbitTemplate rabbitTemplate;

    public RegistrationPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(CourseRegisteredEvent event) {
        // CorrelationData mới cho mỗi lần gửi; eventId vẫn giữ nguyên khi gửi lại.
        CorrelationData correlation = new CorrelationData();
        try {
            rabbitTemplate.convertAndSend(RabbitMQConstants.EXCHANGE, "", event, message -> {
                message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                message.getMessageProperties().setMessageId(event.eventId().toString());
                return message;
            }, correlation);
            CorrelationData.Confirm confirm = correlation.getFuture().get(10, TimeUnit.SECONDS);
            if (!confirm.isAck() || correlation.getReturned() != null) {
                throw new IllegalStateException("Chưa thể chuyển yêu cầu đăng ký đến nơi xử lý.");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Yêu cầu đăng ký đã bị gián đoạn. Vui lòng thử lại sau.", exception);
        } catch (Exception exception) {
            throw new IllegalStateException("Chưa thể xác nhận đăng ký thành công. "
                    + "Vui lòng kiểm tra kết nối, sau đó chọn mục Gửi lại thông báo cũ để thử lại.", exception);
        }
    }
}
