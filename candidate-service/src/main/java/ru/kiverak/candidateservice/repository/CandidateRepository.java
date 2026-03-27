package ru.kiverak.candidateservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.kiverak.candidateservice.model.Candidate;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {
}
