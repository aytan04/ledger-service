package com.ledger.service.query.repository;

import com.system.transactionalbank.query.model.dto.AccountQueryDto;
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
public class AccountQueryRepository {

    private final RedisTemplate<String, AccountQueryDto> redisTemplate;
    private final ValueOperations<String, AccountQueryDto> valueOps;
    private final SetOperations<String, String> setOps;

    private static final String KEY_PREFIX = "account:balance:";
    private static final String ALL_KEYS_SET = "account:balance:keys";



    public Optional<AccountQueryDto> findById(Long accountId) {
        String key = KEY_PREFIX + accountId;
        AccountQueryDto result = valueOps.get(key);
        return Optional.ofNullable(result);
    }

    public Optional<List<AccountQueryDto>> getAll() {
        Set<String> keys = setOps.members(ALL_KEYS_SET);
        if (keys == null || keys.isEmpty()) {
            return Optional.empty();
        }

        List<AccountQueryDto> accounts = redisTemplate.opsForValue().multiGet(keys);
        return Optional.ofNullable(accounts).filter(list -> !list.isEmpty());
    }


    public void saveAccount(AccountQueryDto accountQueryDto) {
        String key = KEY_PREFIX + accountQueryDto.getId();
        valueOps.set(key, accountQueryDto);
        setOps.add(ALL_KEYS_SET, key);
    }
}

