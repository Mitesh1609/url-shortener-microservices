package com.example.consumer;

import com.example.model.Click;
import com.example.service.AnalyticsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class ClickEventConsumer {

    @Autowired
    private AnalyticsService analyticsService;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${analytics.batch-size}")
    private int batchSize;

    private final List<Click> clickBuffer = new ArrayList<>();

    @KafkaListener(topics = "click-events", groupId = "analytics-group")
    public void consumeClickEvent(String message) {
        try {
            // Parse JSON to Map first (since we don't have ClickEvent class here)
            Map<String, Object> eventMap = objectMapper.readValue(message, Map.class);

            Click click = new Click();
            click.setShortCode((String) eventMap.get("shortCode"));
            click.setLongUrl((String) eventMap.get("longUrl"));
            Object clickedAtObj = eventMap.get("clickedAt");
            if (clickedAtObj instanceof List) {
                @SuppressWarnings("unchecked")
                List<Integer> dateParts = (List<Integer>) clickedAtObj;
                if (dateParts.size() >= 7) {
                    LocalDateTime clickedAt = LocalDateTime.of(
                            dateParts.get(0), // year
                            dateParts.get(1), // month
                            dateParts.get(2), // day
                            dateParts.get(3), // hour
                            dateParts.get(4), // minute
                            dateParts.get(5)  // second
                    );
                    click.setClickedAt(clickedAt);
                }
            }
            click.setIpAddress((String) eventMap.get("ipAddress"));
            click.setUserAgent((String) eventMap.get("userAgent"));
            click.setReferrer((String) eventMap.get("referrer"));
            log.info("consumed click event - {} ",click);
            // Add to buffer
            synchronized (clickBuffer) {
                clickBuffer.add(click);

                // Flush if batch size reached
                if (clickBuffer.size() >= batchSize) {
                    flushBuffer();
                }
            }

        } catch (Exception e) {
            System.err.println("Error processing click event: " + e.getMessage());
        }
    }

    // Flush buffer every 5 seconds (even if not full)
    @Scheduled(fixedDelayString = "${analytics.batch-interval-ms}")
    public void scheduledFlush() {
        flushBuffer();
    }

    private void flushBuffer() {
        synchronized (clickBuffer) {
            if (!clickBuffer.isEmpty()) {
                List<Click> toSave = new ArrayList<>(clickBuffer);
                clickBuffer.clear();
                analyticsService.saveClicksBatch(toSave);
            }
        }
    }
}
