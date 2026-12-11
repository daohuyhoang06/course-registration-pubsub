package com.example.email.consumer;

import com.example.common.event.CourseRegisteredEvent;
import com.example.email.service.EmailService;
import com.rabbitmq.client.Channel;
import java.io.IOException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class EmailConsumer implements ApplicationRunner {
    private final EmailService service;

    public EmailConsumer(EmailService service) {
        this.service = service;
    }

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("Chương trình gửi email đã sẵn sàng. Đang chờ đăng ký môn học.");
    }

    @RabbitListener(queues = "${app.consumer-queue}")
    public void receive(CourseRegisteredEvent event, Message message, Channel channel) throws IOException {
        service.process(event);
        channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
    }
}
