package ru.kiverak.candidateservice.dto;

import jakarta.validation.constraints.*;

public record CandidateDto(

        @NotBlank(message = "Имя кандидата обязательно")
        @Size(min = 2, max = 100, message = "Имя должно быть от 2 до 100 символов")
        String name,

        @NotBlank(message = "Уровень обязателен")
        @Pattern(regexp = "JUNIOR|MIDDLE|SENIOR|LEAD",
                message = "Уровень должен быть одним из: JUNIOR, MIDDLE, SENIOR, LEAD")
        String level,

        @Min(value = 0, message = "Опыт не может быть отрицательным")
        @Max(value = 50, message = "Опыт не может превышать 50 лет")
        Integer experience,

        @Positive(message = "Зарплата должна быть положительной")
        @Min(value = 10000, message = "Минимальная зарплата — 10 000")
        Integer salary
) {
}
