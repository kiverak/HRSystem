package ru.kiverak.candidateservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.kiverak.candidateservice.dto.CandidateDto;
import ru.kiverak.candidateservice.service.CandidateService;

@RestController
@RequestMapping("/api/candidate")
@RequiredArgsConstructor
public class CandidateController {

    private final CandidateService candidateService;

    @GetMapping("/test")
    public void test() {
        System.out.println("test");
    }

    @PostMapping("/create")
    public CandidateDto create(@RequestBody @Valid CandidateDto candidateDto) {
        return candidateService.create(candidateDto);
    }

}
