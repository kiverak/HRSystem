package ru.kiverak.calculationservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.kiverak.calculationservice.dto.CalculationDto;
import ru.kiverak.calculationservice.dto.CandidateCreatedEvent;
import ru.kiverak.calculationservice.enums.ExperienceLevel;

@Service
@RequiredArgsConstructor
public class CalculationService {

    private final CacheService cacheService;

    public void calculateAndSave(CandidateCreatedEvent dto) {
        CalculationDto calculationDto = calculate(dto);
        cacheService.cache(calculationDto);
    }

    private CalculationDto calculate(CandidateCreatedEvent dto) {
        return new CalculationDto(
                dto.candidateId(),
                dto.name(),
                calculateLevelRate(dto.level()),
                calculateExperienceRate(dto.experience()),
                calculateSalaryRate(dto.salary()),
                0
        );
    }

    private Integer calculateLevelRate(ExperienceLevel level) {
        return switch (level) {
            case JUNIOR -> 1;
            case MIDDLE -> 2;
            case SENIOR -> 3;
            case LEAD -> 4;
        };
    }

    private Integer calculateExperienceRate(Integer experience) {
        return experience;
    }

    private Integer calculateSalaryRate(Integer salary) {
        return salary;
    }

}
