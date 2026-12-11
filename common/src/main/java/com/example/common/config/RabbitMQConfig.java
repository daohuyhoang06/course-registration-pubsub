package com.example.common.config;

import com.example.common.constant.RabbitMQConstants;
import java.util.ArrayList;
import java.util.List;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarable;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class RabbitMQConfig {
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter("com.example.common.event");
    }

    @Bean
    public Declarables rabbitTopology(@Value("${app.demo.shared-queue:false}") boolean sharedQueue) {
        FanoutExchange exchange = new FanoutExchange(RabbitMQConstants.EXCHANGE, true, false);
        FanoutExchange failedExchange = new FanoutExchange(RabbitMQConstants.DEAD_LETTER_EXCHANGE, true, false);
        Queue failedQueue = QueueBuilder.durable(RabbitMQConstants.DEAD_LETTER_QUEUE).build();
        List<Declarable> declarations = new ArrayList<>(List.of(exchange, failedExchange, failedQueue,
                BindingBuilder.bind(failedQueue).to(failedExchange)));

        // Mỗi ứng dụng đều tạo sẵn ba queue, kể cả khi subscriber chưa chạy.
        List<String> queueNames = new ArrayList<>(List.of(RabbitMQConstants.EMAIL_QUEUE,
                RabbitMQConstants.TUITION_QUEUE, RabbitMQConstants.TIMETABLE_QUEUE));
        if (sharedQueue) {
            queueNames.add(RabbitMQConstants.SHARED_QUEUE);
        }
        for (String name : queueNames) {
            Queue queue = QueueBuilder.durable(name)
                    .deadLetterExchange(RabbitMQConstants.DEAD_LETTER_EXCHANGE).build();
            declarations.add(queue);
            declarations.add(BindingBuilder.bind(queue).to(exchange));
        }
        return new Declarables(declarations);
    }
}
