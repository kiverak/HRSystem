package ru.kiverak.offerservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kiverak.offerservice.dto.OfferHistoryDto;
import ru.kiverak.offerservice.enums.OfferHistoryStatus;
import ru.kiverak.offerservice.exception.ResourceNotFoundException;
import ru.kiverak.offerservice.mapper.OfferHistoryMapper;
import ru.kiverak.offerservice.model.OfferHistory;
import ru.kiverak.offerservice.repository.OfferHistoryRepository;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OfferHistoryService {

    private final OfferHistoryRepository repository;

    public OfferHistoryDto getById(UUID id) {
        return repository.findById(id).map(OfferHistoryMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("OfferHistory not found: " + id));
    }

    public Page<OfferHistoryDto> getAll(int page, int size, String order, UUID offerId) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(order));

        Page<OfferHistory> offers;
        if (offerId != null) {
            offers = repository.findAllByOfferId(offerId, pageRequest);
        } else {
            offers = repository.findAll(pageRequest);
        }

        return offers.map(OfferHistoryMapper::toDto);
    }

    public OfferHistoryDto create(UUID id, OfferHistoryStatus status) {

        OfferHistory offerHistory = new OfferHistory();
        offerHistory.setOfferId(id);
        offerHistory.setStatus(status);
        offerHistory.setActionDate(Instant.now());
        repository.save(offerHistory);

        return OfferHistoryMapper.toDto(offerHistory);
    }

    public void deleteAllByOfferId(UUID id) {
        repository.deleteAllByOfferId(id);
    }
}
