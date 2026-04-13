package com.s21.devops.sample.bookingservice.Statistics;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.s21.devops.sample.bookingservice.Communication.BookingStatisticsMessage;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
public class QueueProducer {
    @Value("${fanout.exchange}")
    private String fanoutExchange;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private MeterRegistry meterRegistry;

    private ObjectMapper objectMapper = new ObjectMapper();
    
    private Counter rabbitMqSentMessagesCounter;

    @PostConstruct
    public void init() {
        // Инициализация счетчика для отправленных сообщений в RabbitMQ
        rabbitMqSentMessagesCounter = Counter.builder("rabbitmq.messages.sent")
                .description("Количество отправленных сообщений в RabbitMQ")
                .tag("service", "booking-service")
                .tag("exchange", fanoutExchange)
                .register(meterRegistry);
    }

    public void putStatistics(BookingStatisticsMessage bookingStatisticsMessage) throws JsonProcessingException {
        System.out.println("Sending message...");
        rabbitTemplate.setExchange(fanoutExchange);
        rabbitTemplate.convertAndSend(objectMapper.writeValueAsString(bookingStatisticsMessage));
        System.out.println("Message was sent successfully!");
        
        // Инкрементируем счетчик при успешной отправке сообщения
        rabbitMqSentMessagesCounter.increment();
    }
}
