package com.ledger.service.query.service;

import com.ledger.service.command.dao.entity.TransactionEntity;
import com.ledger.service.command.dao.repository.TransactionRepository;
import com.ledger.service.command.exception.TransactionNotFoundException;
import com.ledger.service.command.mapper.TransactionCommandMapper;
import com.ledger.service.query.dto.TransactionQueryDto;
import com.ledger.service.query.mapper.TransactionQueryMapper;
import com.ledger.service.query.repository.TransactionQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionQueryService {

    private final TransactionQueryRepository transactionQueryRepository;
    private final TransactionRepository transactionCommandRepository;
    private final TransactionQueryMapper transactionQueryMapper;
    private final TransactionCommandMapper transactionCommandMapper;

    public TransactionQueryDto findById(Long id) {
        return transactionQueryRepository.findById(id)
                .orElseGet(() -> {
                    TransactionEntity entity = transactionCommandRepository.findById(id)
                            .orElseThrow(() -> new TransactionNotFoundException("No transaction found with id: " + id));

                    TransactionQueryDto dto = transactionQueryMapper.toTransactionQueryDto(
                            transactionCommandMapper.toTransactionCommandDto(entity)
                    );

                    transactionQueryRepository.saveTransaction(dto);

                    return dto;
                });
    }

    public List<TransactionQueryDto> getAll() {
        return transactionQueryRepository.getAll()
                .orElseGet(() -> {
                    List<TransactionEntity> entities = transactionCommandRepository.findAll();

                    if (entities.isEmpty()) {
                        throw new TransactionNotFoundException("No transactions found");
                    }

                    List<TransactionQueryDto> dtos = entities.stream()
                            .map(transactionCommandMapper::toTransactionCommandDto)
                            .map(transactionQueryMapper::toTransactionQueryDto)
                            .toList();

                    dtos.forEach(transactionQueryRepository::saveTransaction);

                    return dtos;
                });
    }

    public List<TransactionQueryDto> findBySenderId(Long senderId) {
        return transactionQueryRepository.findBySenderId(senderId)
                .orElseGet(() -> {
                    List<TransactionEntity> entities = (List<TransactionEntity>) transactionCommandRepository.findByFromAccountId(senderId);

                    if (entities == null) {
                        throw new TransactionNotFoundException("No transactions found for sender with id: " + senderId);
                    }

                    var dtos = entities.stream()
                            .map(transactionCommandMapper::toTransactionCommandDto)
                            .map(transactionQueryMapper::toTransactionQueryDto)
                            .toList();

                    dtos.forEach(transactionQueryRepository::saveTransaction);

                    return dtos;
                });
    }

    public List<TransactionQueryDto> findByReceiverId(Long receiverId) {
        return transactionQueryRepository.findByReceiverId(receiverId)
                .orElseGet(() -> {
                    List<TransactionEntity> entities = transactionCommandRepository.findByToAccountId(receiverId);

                    if (entities.isEmpty()) {
                        throw new TransactionNotFoundException("No transactions found for receiver with id: " + receiverId);
                    }

                    var dtos = entities.stream()
                            .map(transactionCommandMapper::toTransactionCommandDto)
                            .map(transactionQueryMapper::toTransactionQueryDto)
                            .toList();

                    dtos.forEach(transactionQueryRepository::saveTransaction);

                    return dtos;
                });
    }



}
