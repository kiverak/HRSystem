package ru.kiverak.offerservice.mapper;

import ru.kiverak.offerservice.dto.OfferDto;
import ru.kiverak.offerservice.model.Offer;

public class OfferMapper {

    public static OfferDto toDto(Offer entity) {
        if (entity == null) {
            return null;
        }
        return new OfferDto(
                entity.getId(),
                entity.getName(),
                entity.getCandidateId(),
                entity.getLevel(),
                entity.getSalary()
        );
    }

    public static Offer toEntity(OfferDto dto) {
        if (dto == null) {
            return null;
        }
        return Offer.builder()
                .id(dto.id())
                .name(dto.name())
                .candidateId(dto.candidateId())
                .level(dto.level())
                .salary(dto.salary())
                .build();
    }

}
