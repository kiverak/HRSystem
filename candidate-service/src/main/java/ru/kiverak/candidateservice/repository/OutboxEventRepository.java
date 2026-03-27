package ru.kiverak.candidateservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.kiverak.candidateservice.model.OutboxEvent;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    @Query("""
            SELECT o
            FROM OutboxEvent o
            WHERE o.processed = false
              AND o.retryCount < :maxRetries
            ORDER BY o.createdAt ASC
            LIMIT :limit
            """)
    List<OutboxEvent> findUnprocessedEvents(@Param("maxRetries") int maxRetries,
                                            @Param("limit") int limit);
}
