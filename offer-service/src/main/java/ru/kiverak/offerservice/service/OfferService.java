package ru.kiverak.offerservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kiverak.offerservice.dto.OfferDto;
import ru.kiverak.offerservice.enums.OfferHistoryStatus;
import ru.kiverak.offerservice.enums.ProposalStatus;
import ru.kiverak.offerservice.exception.ResourceNotFoundException;
import ru.kiverak.offerservice.mapper.OfferMapper;
import ru.kiverak.offerservice.model.Offer;
import ru.kiverak.offerservice.repository.OfferRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OfferService {

    private final OfferRepository repository;
    private final OfferHistoryService offerHistoryService;

    public OfferDto getById(UUID id) {
        return repository.findById(id).map(OfferMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found"));
    }

    public Optional<Offer> getByCandidateId(Long candidateId) {
        return repository.findByCandidateId(candidateId);
    }

    public Page<OfferDto> getAll(int page, int size, String order, Long candidateId) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(order));

        Page<Offer> offers;
        if (candidateId != null) {
            offers = repository.findAllByCandidateId(candidateId, pageRequest);
        } else {
            offers = repository.findAll(pageRequest);
        }

        return offers.map(OfferMapper::toDto);
    }

    @Transactional
    public OfferDto create(OfferDto dto, ProposalStatus status) {
        Instant now = Instant.now();

        Offer offer = OfferMapper.toEntity(dto);
        offer.setStatus(status);
        offer.setCreatedAt(now);
        offer.setUpdatedAt(now);
        offer = repository.save(offer);

        offerHistoryService.create(offer.getId(), OfferHistoryStatus.CREATED);

        return OfferMapper.toDto(offer);
    }

    @Transactional
    public OfferDto update(Offer offer, OfferDto offerDto, ProposalStatus newStatus) {
        offer.setStatus(newStatus);
        offer.setLevel(offerDto.level());
        offer.setSalary(offerDto.salary());
        offer.setUpdatedAt(Instant.now());
        offer = repository.save(offer);

        offerHistoryService.create(offer.getId(), OfferHistoryStatus.UPDATED);

        return OfferMapper.toDto(offer);
    }

    @Transactional
    public void delete(UUID id) {
        repository.deleteById(id);
        offerHistoryService.deleteAllByOfferId(id);
    }

    @Transactional
    public OfferDto updateStatus(UUID id, ProposalStatus status) {
        Offer offer = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found:" + id));
        offer.setStatus(status);
        offer = repository.save(offer);

        offerHistoryService.create(offer.getId(), OfferHistoryStatus.UPDATED);

        return OfferMapper.toDto(offer);
    }
}
