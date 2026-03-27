package ru.kiverak.calculationservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import ru.kiverak.calculationservice.dto.CalculationDto;

import java.time.Duration;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CacheService {

    private final RedisTemplate<String, Object> redisTemplate;

    private static final String PREFIX = "candidate:calculation:";

    @Value("${redis.ttlInSeconds.candidate.calculation}")
    private Integer ttlInSeconds;

    public void cache(CalculationDto dto) {
        String key = PREFIX + dto.getCandidateId();
        Duration ttl = Duration.ofSeconds(ttlInSeconds);

        redisTemplate
                .opsForValue()
                .set(key, dto, ttl);
    }

    public Optional<CalculationDto> get(String key) {
        Object value = redisTemplate.opsForValue().get(key);

        return Optional.ofNullable((CalculationDto) value);
    }

    public void delete(String key) {
        redisTemplate.delete(key);
    }
}

