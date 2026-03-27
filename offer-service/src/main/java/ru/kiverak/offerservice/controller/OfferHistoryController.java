package ru.kiverak.offerservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import ru.kiverak.offerservice.dto.OfferDto;
import ru.kiverak.offerservice.dto.OfferHistoryDto;
import ru.kiverak.offerservice.service.OfferHistoryService;

import java.util.UUID;

@RestController
@RequestMapping("/api/offerHistory")
@RequiredArgsConstructor
public class OfferHistoryController {

    private final OfferHistoryService offerHistoryService;

    @GetMapping("/all")
    public Page<OfferHistoryDto> getAll(@RequestParam(defaultValue = "0") int page,
                                        @RequestParam(defaultValue = "10") int size,
                                        @RequestParam(required = false, defaultValue = "ASC") String order,
                                        @RequestParam(required = false) UUID offerId
    ) {
        return offerHistoryService.getAll(page, size, order, offerId);
    }

    @GetMapping("/{id}")
    public OfferHistoryDto getById(@PathVariable UUID id) {
        return offerHistoryService.getById(id);
    }

}
