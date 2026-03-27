package ru.kiverak.calculationservice.dto;

import ru.kiverak.calculationservice.enums.ExperienceLevel;

import java.time.Instant;

public record CandidateCreatedEvent(
        Long candidateId,
        String name,
        ExperienceLevel level,
        Integer experience,
        Integer salary,
        Instant createdAt
) {}
