// src/main/java/com/urlshortener/service/KafkaProducerService.java

package com.urlshortener.service;

import com.urlshortener.model.ClickEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class KafkaProducerService {

    @Autowired
    private KafkaTemplate<String, ClickEvent> kafkaTemplate;

    @Value("${kafka.topic.click-events}")
    private String topicName;

    public void publishClickEvent(ClickEvent event) {
        CompletableFuture<SendResult<String, ClickEvent>> future =
                kafkaTemplate.send(topicName, event.getShortCode(), event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                System.out.println("Sent event: " + event.getShortCode());
            } else {
                System.err.println("Failed to send event: " + ex.getMessage());
            }
        });
    }
}