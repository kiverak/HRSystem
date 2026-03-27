package ru.kiverak.offerservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CalculationDto {
        Long candidateId;
        String name;
        Integer level;
        Integer experience;
        Integer salary;
}
