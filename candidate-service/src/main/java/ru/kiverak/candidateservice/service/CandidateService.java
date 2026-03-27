package ru.kiverak.candidateservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kiverak.candidateservice.dto.CandidateCreatedEvent;
import ru.kiverak.candidateservice.dto.CandidateDto;
import ru.kiverak.candidateservice.enums.OutboxEventType;
import ru.kiverak.candidateservice.mapper.CandidateMapper;
import ru.kiverak.candidateservice.model.Candidate;
import ru.kiverak.candidateservice.model.OutboxEvent;
import ru.kiverak.candidateservice.repository.CandidateRepository;
import ru.kiverak.candidateservice.repository.OutboxEventRepository;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final CandidateMapper candidateMapper;
    private final OutboxEventRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public CandidateDto create(CandidateDto dto) {
        Candidate candidate = candidateRepository.save(candidateMapper.toEntity(dto));

        CandidateCreatedEvent event = new CandidateCreatedEvent(
                candidate.getId(),
                candidate.getName(),
                candidate.getLevel(),
                candidate.getExperience(),
                candidate.getSalary(),
                Instant.now()
        );

        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setAggregateType("Candidate");
        outboxEvent.setAggregateId(candidate.getId());
        outboxEvent.setEventType(OutboxEventType.CREATE);
        outboxEvent.setPayload(objectMapper.writeValueAsString(event));
        outboxEvent.setTopic("CandidateCreatedEvent");
        outboxEvent.setProcessed(false);
        outboxEvent.setCreatedAt(event.createdAt());

        outboxRepository.save(outboxEvent);

        return candidateMapper.toDto(candidate);
    }

}
