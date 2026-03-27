package ru.kiverak.calculationservice.service;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Service;
import ru.kiverak.calculationservice.dto.CalculationCompletedEvent;
import ru.kiverak.calculationservice.dto.CalculationDto;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Service
public class RedisToKafkaExporter {

    private static final String PREFIX = "candidate:calculation:";

    private final RedisConnectionFactory connectionFactory;
    private final EventPoller eventPoller;
    private final CacheService cacheService;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final AtomicBoolean running = new AtomicBoolean(true);

    @Value("${kafka.topics.calculationCompletedTopic}")
    private String calculationCompletedTopic;

    public RedisToKafkaExporter(
            RedisConnectionFactory connectionFactory,
            EventPoller eventPoller,
            CacheService cacheService
    ) {
        this.connectionFactory = connectionFactory;
        this.cacheService = cacheService;
        this.eventPoller = eventPoller;

        startBackgroundExporter();
    }

    private void startBackgroundExporter() {
        executor.submit(() -> {
            while (running.get()) {
                try {
                    scanAndExport();
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    log.error("Exception in RedisToKafkaExporter", e);
                }
            }
            log.info("RedisToKafkaExporter stopped gracefully");
        });
    }

    private void scanAndExport() {
        RedisConnection connection = connectionFactory.getConnection();

        ScanOptions options = ScanOptions.scanOptions()
                .match(PREFIX + "*")
                .count(200)
                .build();

        try (Cursor<byte[]> cursor = connection.keyCommands().scan(options)) {
            while (cursor.hasNext()) {
                String key = new String(cursor.next());
                CalculationDto dto = cacheService.get(key).orElse(null);
                if (dto != null) {
                    CalculationCompletedEvent event = new CalculationCompletedEvent(calculationCompletedTopic, dto.getCandidateId(), dto);

                    try {
                        eventPoller.sendEvent(event, 10);
                        cacheService.delete(key);
                    } catch (Exception e) {
                        log.error("Failed to send event for candidate id: {}", dto.getCandidateId(), e);
                        dto.setRetryCount(dto.getRetryCount() + 1);
                        cacheService.cache(dto);
                    }
                }
            }
        }
    }

    @PreDestroy
    public void shutdown() {
        log.info("Shutting down RedisToKafkaExporter...");

        running.set(false);
        executor.shutdownNow();

        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                log.warn("Executor did not terminate in time");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info("RedisToKafkaExporter shutdown complete");
    }
}
