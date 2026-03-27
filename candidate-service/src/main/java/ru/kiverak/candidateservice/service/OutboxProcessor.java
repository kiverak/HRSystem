package ru.kiverak.candidateservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kiverak.candidateservice.model.OutboxEvent;
import ru.kiverak.candidateservice.repository.OutboxEventRepository;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxProcessor {

    private final OutboxEventRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topics.candidateCreatedDlqTopic}")
    private String candidateCreatedDlqTopic;

    @Transactional
    public void processSingleEvent(OutboxEvent event, int maxRetries) {
        try {
            kafkaTemplate.send(
                    event.getTopic(),
                    event.getAggregateId().toString(),
                    event.getPayload()
            ).get(10, TimeUnit.SECONDS);

            event.setProcessed(true);
            event.setProcessedAt(Instant.now());
            event.setErrorMessage(null);
            event.setRetryCount(0);

            log.info("Outbox event sent successfully: {} {} (id={})",
                    event.getAggregateType(), event.getAggregateId(), event.getId());

        } catch (Exception e) {
            log.error("Failed to send outbox event id={}", event.getId(), e);

            String errorMsg = e.getMessage() != null
                    ? e.getMessage().substring(0, Math.min(500, e.getMessage().length()))
                    : "Unknown error";
            event.incrementRetryCount(errorMsg);

            if (event.getRetryCount() >= maxRetries) {
                log.warn("Event {} reached max retries ({}). Moving to DLQ.", event.getId(), maxRetries);
                try {
                    moveToDlq(event, e);
                    event.markAsProcessed();
                    event.setErrorMessage("Moved to DLQ after " + maxRetries + " retries. Original error: " + errorMsg);
                } catch (Exception dlqEx) {
                    log.error("Failed to move event {} to DLQ! It will be retried again.", event.getId(), dlqEx);
                }
            }
        }

        outboxRepository.save(event);
    }

    private void moveToDlq(OutboxEvent event, Exception originalException) throws ExecutionException, InterruptedException, TimeoutException {
        try {
            Map<String, Object> dlqPayload = new HashMap<>();

            dlqPayload.put("originalPayload", event.getPayload());
            dlqPayload.put("originalTopic", event.getTopic());
            dlqPayload.put("aggregateType", event.getAggregateType());
            dlqPayload.put("aggregateId", event.getAggregateId());
            dlqPayload.put("eventType", event.getEventType());
            dlqPayload.put("retryCount", event.getRetryCount());
            dlqPayload.put("errorMessage", originalException.getMessage());
            dlqPayload.put("failedAt", Instant.now());

            String dlqJson = objectMapper.writeValueAsString(dlqPayload);

            kafkaTemplate.send(
                    candidateCreatedDlqTopic,
                    event.getAggregateId().toString(),
                    dlqJson
            ).get(10, TimeUnit.SECONDS);

            log.info("Event {} successfully moved to DLQ topic: {}", event.getId(), candidateCreatedDlqTopic);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send to DLQ", e);
        }
    }
}
