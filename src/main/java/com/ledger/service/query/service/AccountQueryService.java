package com.ledger.service.query.service;

import com.ledger.service.command.dao.entity.AccountEntity;
import com.ledger.service.command.dao.repository.AccountCommandRepository;
import com.ledger.service.command.exception.AccountNotFoundException;
import com.ledger.service.command.mapper.AccountCommandMapper;
import com.ledger.service.query.dto.AccountQueryDto;
import com.ledger.service.query.mapper.AccountQueryMapper;
import com.ledger.service.query.repository.AccountQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountQueryService {

    private final AccountQueryRepository accountQueryRepository;
    private final AccountCommandRepository accountCommandRepository;
    private final AccountQueryMapper accountQueryMapper;
    private final AccountCommandMapper accountCommandMapper;

    public AccountQueryDto findById(Long id) {

        return accountQueryRepository.findById(id)
                .orElseGet(() -> {

                    AccountEntity entity = accountCommandRepository.findById(id)
                            .orElseThrow(() -> new AccountNotFoundException("Account not found with id: " + id));


                    AccountQueryDto dto = accountQueryMapper.toAccountQueryDto(accountCommandMapper.toAccountCommandDto(entity));

                    accountQueryRepository.saveAccount(dto);
                    return dto;
                });
    }

    public List<AccountQueryDto> getAll() {
        return accountQueryRepository.getAll()
                .orElseGet(() -> {
                    List<AccountEntity> entities = accountCommandRepository.findAll();

                    if (entities.isEmpty()) {
                        throw new AccountNotFoundException("No accounts found");
                    }


                    List<AccountQueryDto> dtos = entities.stream()
                            .map(accountCommandMapper::toAccountCommandDto)
                            .map(accountQueryMapper::toAccountQueryDto)
                            .toList();


                    dtos.forEach(accountQueryRepository::saveAccount);

                    return dtos;
                });
    }




}

