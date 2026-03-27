package ru.kiverak.offerservice.mapper;

import ru.kiverak.offerservice.dto.OfferHistoryDto;
import ru.kiverak.offerservice.model.OfferHistory;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class OfferHistoryMapper {

    public static OfferHistoryDto toDto(OfferHistory entity) {
        if (entity == null) {
            return null;
        }
        return new OfferHistoryDto(
                entity.getId(),
                entity.getOfferId(),
                entity.getStatus() != null ? entity.getStatus().name() : null,
                entity.getActionDate() != null ? LocalDateTime.ofInstant(entity.getActionDate(), ZoneId.systemDefault()) : null
        );
    }

}
