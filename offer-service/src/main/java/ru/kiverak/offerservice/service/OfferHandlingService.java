package ru.kiverak.offerservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.kiverak.offerservice.dto.CalculationDto;
import ru.kiverak.offerservice.dto.OfferDto;
import ru.kiverak.offerservice.enums.ExperienceLevel;
import ru.kiverak.offerservice.enums.ProposalStatus;
import ru.kiverak.offerservice.model.Offer;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OfferHandlingService {

    private final OfferService offerService;

    public void createOrUpdateOffer(CalculationDto dto) {

        ExperienceLevel level = switch (dto.getExperience()) {
            case 1 -> ExperienceLevel.JUNIOR;
            case 2 -> ExperienceLevel.MIDDLE;
            case 3 -> ExperienceLevel.SENIOR;
            case 4 -> ExperienceLevel.LEAD;
            default -> throw new IllegalArgumentException("Invalid experience level");
        };
        Integer salary = dto.getSalary() + (int) (dto.getSalary() * 0.1);
        OfferDto offerDto = new OfferDto(null, dto.getName(), dto.getCandidateId(), level, salary);

        // TODO тут логика статуса оффера
        ProposalStatus status = ProposalStatus.SUCCESS;

        Optional<Offer> byName = offerService.getByCandidateId(dto.getCandidateId());

        if (byName.isPresent()) {
            Offer offer = byName.get();
            offerDto = offerService.update(offer, offerDto, status);
        } else {
            offerDto = offerService.create(offerDto, status);
        }

        log.info("Offer created or updated: {}", offerDto);
    }
}
