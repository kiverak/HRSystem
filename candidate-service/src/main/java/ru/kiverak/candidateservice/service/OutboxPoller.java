package ru.kiverak.candidateservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.kiverak.candidateservice.model.OutboxEvent;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPoller {

    private static final int MAX_RETRIES = 10;
    private static final int BATCH_SIZE = 100;

    private final OutboxEventService outboxService;
    private final OutboxProcessor outboxProcessor;

    @Scheduled(fixedDelay = 1000)
    public void processOutbox() {
        List<OutboxEvent> events = outboxService.getUnprocessedEvents(MAX_RETRIES, BATCH_SIZE);

        for (OutboxEvent event : events) {
            outboxProcessor.processSingleEvent(event, MAX_RETRIES);
        }
    }
}
