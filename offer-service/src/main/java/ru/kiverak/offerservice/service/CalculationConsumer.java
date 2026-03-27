package ru.kiverak.offerservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;
import ru.kiverak.offerservice.dto.CalculationDto;

@Slf4j
@Service
@RequiredArgsConstructor
public class CalculationConsumer {

    private final OfferHandlingService offerHandlingService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "${kafka.topics.calculationCompletedTopic}",
            groupId = "offer-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void handleCandidateCreated(String payload, Acknowledgment ack) throws JsonProcessingException {
        try {
            CalculationDto event = objectMapper.readValue(payload, CalculationDto.class);
            log.info("Received CalculationCompletedEvent: {}", event);
            offerHandlingService.createOrUpdateOffer(event);
            ack.acknowledge();
        } catch (Exception e) {
            log.error("Failed to parse payload: {}", payload, e);
            throw e;
        }
    }

    @KafkaListener(
            topics = "${kafka.topics.calculationCompletedDlqTopic}",
            groupId = "candidate-dlq-group"
    )
    public void handleDlq(String payload, Acknowledgment ack) {
        log.warn("=== DLQ MESSAGE RECEIVED === Payload: {}", payload);
        ack.acknowledge();
    }

}
