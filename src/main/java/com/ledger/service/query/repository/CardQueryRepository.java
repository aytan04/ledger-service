package com.ledger.service.query.repository;

import com.system.transactionalbank.query.model.dto.CardQueryDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
public class CardQueryRepository {

    private final RedisTemplate<String, CardQueryDto> redisTemplate;
    private final ValueOperations<String, CardQueryDto> valueOps;
    private final SetOperations<String, String> setOps;

    private static final String KEY_PREFIX = "card:";
    private static final String ALL_KEYS_SET = "card:keys";

    public Optional<CardQueryDto> findById(Long cardId) {
        String key = KEY_PREFIX + cardId;
        return Optional.ofNullable(valueOps.get(key));
    }

    public Optional<List<CardQueryDto>> getAll() {
        Set<String> keys = setOps.members(ALL_KEYS_SET);
        if (keys == null || keys.isEmpty()) {
            return Optional.empty();
        }

        List<CardQueryDto> cards = redisTemplate.opsForValue().multiGet(keys);
        return Optional.ofNullable(cards).filter(list -> !list.isEmpty());
    }

    public void saveCard(CardQueryDto cardQueryDto) {
        String key = KEY_PREFIX + cardQueryDto.getId();
        valueOps.set(key, cardQueryDto);
        setOps.add(ALL_KEYS_SET, key);
    }

    public void removeById(Long cardId) {
        String key = KEY_PREFIX + cardId;
        valueOps.getOperations().delete(key);
        setOps.remove(ALL_KEYS_SET, key);
    }

}
