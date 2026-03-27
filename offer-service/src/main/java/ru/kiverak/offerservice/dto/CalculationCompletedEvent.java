package ru.kiverak.offerservice.dto;

public record CalculationCompletedEvent(
        String topic,
        Long candidateId,
        CalculationDto calculationDto
) {
}
