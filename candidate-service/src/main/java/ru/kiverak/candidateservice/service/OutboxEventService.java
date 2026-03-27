package ru.kiverak.candidateservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kiverak.candidateservice.model.OutboxEvent;
import ru.kiverak.candidateservice.repository.OutboxEventRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OutboxEventService {
    private final OutboxEventRepository outboxRepository;

    @Transactional(readOnly = true)
    public List<OutboxEvent> getUnprocessedEvents(int maxRetries, int limit) {
        return outboxRepository.findUnprocessedEvents(maxRetries, limit);
    }
}
