package ru.kiverak.offerservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import ru.kiverak.offerservice.dto.OfferHistoryDto;
import ru.kiverak.offerservice.model.OfferHistory;

import java.util.UUID;

@Repository
public interface OfferHistoryRepository extends MongoRepository<OfferHistory, UUID> {
    Page<OfferHistory> findAllByOfferId(UUID offerId, PageRequest pageRequest);

    void deleteAllByOfferId(UUID id);
}
