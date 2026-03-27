package ru.kiverak.offerservice.dto;

import ru.kiverak.offerservice.enums.ExperienceLevel;

import java.util.UUID;

public record OfferDto(
        UUID id,
        String name,
        Long candidateId,
        ExperienceLevel level,
        Integer salary
) {
}
