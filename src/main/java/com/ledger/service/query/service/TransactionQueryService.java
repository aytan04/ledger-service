package com.ledger.service.query.service;

import com.system.transactionalbank.command.dao.entity.TransactionEntity;
import com.system.transactionalbank.command.dao.repository.TransactionCommandRepository;
import com.system.transactionalbank.command.mapper.TransactionCommandMapper;
import com.system.transactionalbank.query.mapper.TransactionQueryMapper;
import com.system.transactionalbank.query.model.dto.TransactionQueryDto;
import com.system.transactionalbank.query.repository.TransactionQueryRepository;
import com.system.transactionalbank.shared.exception.TransactionNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionQueryService {

    private final TransactionQueryRepository transactionQueryRepository;
    private final TransactionCommandRepository transactionCommandRepository;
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
