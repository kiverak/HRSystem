package ru.kiverak.calculationservice.dto;

public record CandidateDto(
        Long id,
        String name,
        String level,
        Integer experience,
        Integer salary
) {
}
