package ru.kiverak.candidateservice.dto;

import ru.kiverak.candidateservice.enums.ExperienceLevel;

import java.time.Instant;

public record CandidateCreatedEvent(
        Long candidateId,
        String name,
        ExperienceLevel level,
        Integer experience,
        Integer salary,
        Instant createdAt
) {}
