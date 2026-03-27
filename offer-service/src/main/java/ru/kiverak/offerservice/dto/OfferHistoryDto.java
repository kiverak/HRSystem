package ru.kiverak.offerservice.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record OfferHistoryDto(
        UUID id,
        UUID offerId,
        String status,
        LocalDateTime actionDate
) {
}
