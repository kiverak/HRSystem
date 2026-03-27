package ru.kiverak.calculationservice.dto;

public record CalculationCompletedEvent(
        String topic,
        Long candidateId,
        CalculationDto calculationDto
) {
}
