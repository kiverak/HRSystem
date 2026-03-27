package ru.kiverak.calculationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import ru.kiverak.calculationservice.dto.CalculationCompletedEvent;
import ru.kiverak.calculationservice.dto.CalculationDto;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventPoller {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topics.calculationCompletedDlqTopic}")
    private String calculationCompletedDlqTopic;

    public void sendEvent(CalculationCompletedEvent event, int maxRetries) {
        CalculationDto dto = event.calculationDto();

        if (dto.getRetryCount() >= maxRetries) {
            log.warn("Event {} reached max retries ({}). Moving to DLQ.", event.candidateId(), maxRetries);
            try {
                moveToDlq(event, new RuntimeException("Max retries reached"));
            } catch (Exception e) {
                log.error("Failed to move event {} to DLQ!", event.candidateId(), e);
            }
            return;
        }

        try {
            kafkaTemplate.send(
                    event.topic(),
                    event.candidateId().toString(),
                    objectMapper.writeValueAsString(dto)
            ).get(10, TimeUnit.SECONDS);

            log.info("Calculation event sent successfully: id={})", event.candidateId());

        } catch (Exception e) {
            log.error("Failed to send event id={}", event.candidateId(), e);

            try {
                moveToDlq(event, e);
            } catch (Exception dlqEx) {
                log.error("Failed to move event {} to DLQ!", event.candidateId(), dlqEx);
            }
        }
    }

    private void moveToDlq(CalculationCompletedEvent event, Exception originalException) {
        try {
            Map<String, Object> dlqPayload = new HashMap<>();

            dlqPayload.put("originalPayload", event.calculationDto().toString());
            dlqPayload.put("originalTopic", event.topic());
            dlqPayload.put("aggregateId", event.candidateId());
            dlqPayload.put("retryCount", event.calculationDto().getRetryCount());
            dlqPayload.put("errorMessage", originalException.getMessage());
            dlqPayload.put("failedAt", Instant.now());

            String dlqJson = objectMapper.writeValueAsString(dlqPayload);

            kafkaTemplate.send(
                    calculationCompletedDlqTopic,
                    event.candidateId().toString(),
                    dlqJson
            ).get(10, TimeUnit.SECONDS);

            log.info("Event {} successfully moved to DLQ topic: {}", event.candidateId(), calculationCompletedDlqTopic);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send to DLQ", e);
        }
    }
}
