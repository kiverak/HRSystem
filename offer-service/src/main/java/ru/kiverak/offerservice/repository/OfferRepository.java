package ru.kiverak.offerservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import ru.kiverak.offerservice.model.Offer;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface OfferRepository extends MongoRepository<Offer, UUID> {

    Page<Offer> findAllByCandidateId(Long candidateId, Pageable pageable);

    Optional<Offer> findByCandidateId(Long candidateId);
}
