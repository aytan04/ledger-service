package com.ledger.service.query.repository;

import com.system.transactionalbank.query.model.dto.TransactionQueryDto;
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
public class TransactionQueryRepository {

    private final RedisTemplate<String, TransactionQueryDto> redisTemplate;
    private final ValueOperations<String, TransactionQueryDto> valueOps;
    private final SetOperations<String, String> setOps;

    private static final String KEY_PREFIX = "transaction:";
    private static final String ALL_KEYS_SET = "transaction:keys";

    public Optional<TransactionQueryDto> findById(Long transactionId) {
        String key = KEY_PREFIX + transactionId;
        return Optional.ofNullable(valueOps.get(key));
    }

    public Optional<List<TransactionQueryDto>> getAll() {
        Set<String> keys = setOps.members(ALL_KEYS_SET);
        if (keys == null || keys.isEmpty()) {
            return Optional.empty();
        }
        List<TransactionQueryDto> transactions = redisTemplate.opsForValue().multiGet(keys);
        return Optional.ofNullable(transactions).filter(list -> !list.isEmpty());
    }

    public Optional<List<TransactionQueryDto>> findBySenderId(Long senderId) {
        String senderSetKey = "transaction:sender:" + senderId;
        Set<String> keys = setOps.members(senderSetKey);
        if (keys == null || keys.isEmpty()) {
            return Optional.empty();
        }
        List<TransactionQueryDto> transactions = redisTemplate.opsForValue().multiGet(keys);
        return Optional.ofNullable(transactions).filter(list -> !list.isEmpty());
    }

    public Optional<List<TransactionQueryDto>> findByReceiverId(Long receiverId) {
        String receiverSetKey = "transaction:receiver:" + receiverId;
        Set<String> keys = setOps.members(receiverSetKey);
        if (keys == null || keys.isEmpty()) {
            return Optional.empty();
        }
        List<TransactionQueryDto> transactions = redisTemplate.opsForValue().multiGet(keys);
        return Optional.ofNullable(transactions).filter(list -> !list.isEmpty());
    }

    public void saveTransaction(TransactionQueryDto transactionQueryDto) {
        String key = KEY_PREFIX + transactionQueryDto.getId();
        valueOps.set(key, transactionQueryDto);
        setOps.add(ALL_KEYS_SET, key);

        setOps.add("transaction:sender:" + transactionQueryDto.getFromAccount().getId(), key);
        setOps.add("transaction:receiver:" + transactionQueryDto.getToAccount().getId(), key);
    }
}
