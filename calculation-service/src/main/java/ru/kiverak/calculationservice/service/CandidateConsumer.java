package ru.kiverak.calculationservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import ru.kiverak.calculationservice.dto.CandidateCreatedEvent;

@Slf4j
@Service
@RequiredArgsConstructor
public class CandidateConsumer {

    private final CalculationService calculationService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${kafka.topics.candidateCreatedTopic}",
            groupId = "candidate-calculator-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleCandidateCreated(String payload, Acknowledgment ack) throws JsonProcessingException {
        try {
            CandidateCreatedEvent event = objectMapper.readValue(payload, CandidateCreatedEvent.class);
            log.info("Received CandidateCreatedEvent: {}", event);
            processEvent(event);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to parse payload: {}", payload, e);
            throw e;
        }
    }

    @KafkaListener(
            topics = "${kafka.topics.candidateCreatedDlqTopic}",
            groupId = "candidate-dlq-group"
    )
    public void handleDlq(String payload, Acknowledgment ack) {
        log.warn("=== DLQ MESSAGE RECEIVED === Payload: {}", payload);
        ack.acknowledge();
    }

    private void processEvent(CandidateCreatedEvent event) {
        calculationService.calculateAndSave(event);
    }
}
