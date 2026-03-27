package ru.kiverak.offerservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import ru.kiverak.offerservice.dto.OfferDto;
import ru.kiverak.offerservice.service.OfferService;

import java.util.UUID;

@RestController
@RequestMapping("/api/offer")
@RequiredArgsConstructor
public class OfferController {

    private final OfferService offerService;

    @GetMapping("/test")
    public void test() {
        System.out.println("test");
    }

    @GetMapping("/all")
    public Page<OfferDto> getAll(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 @RequestParam(required = false, defaultValue = "ASC") String order,
                                 @RequestParam(required = false) Long candidateId
    ) {
        return offerService.getAll(page, size, order, candidateId);
    }

    @GetMapping("/{id}")
    public OfferDto getById(@PathVariable UUID id) {
        return offerService.getById(id);
    }

}
