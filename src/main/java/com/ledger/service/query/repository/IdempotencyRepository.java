package com.ledger.service.query.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class IdempotencyRepository {
    private final RedisTemplate<String, Object> redisTemplate;
    private static final long EXPIRE_SECONDS = 3600;

    public boolean exists(String key) {
        return redisTemplate.hasKey(key);
    }

    public void save(String key, Object value) {
        redisTemplate.opsForValue().set(key, value, EXPIRE_SECONDS);
    }

    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }
}

