package com.ledger.service.command.service;

import com.ledger.service.command.dao.dto.TransactionCommandDto;
import com.ledger.service.command.dao.entity.AccountEntity;
import com.ledger.service.command.dao.entity.CardEntity;
import com.ledger.service.command.dao.entity.TransactionEntity;
import com.ledger.service.command.dao.repository.AccountCommandRepository;
import com.ledger.service.command.dao.repository.CardRepository;
import com.ledger.service.command.dao.repository.TransactionRepository;
import com.ledger.service.command.exception.AccountNotFoundException;
import com.ledger.service.command.exception.CardNotFoundException;
import com.ledger.service.command.exception.InsufficientFundsException;
import com.ledger.service.command.exception.SelfTransferException;
import com.ledger.service.command.mapper.TransactionCommandMapper;
import com.ledger.service.enums.Currency;
import com.ledger.service.enums.Settled;
import com.ledger.service.query.repository.IdempotencyRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class TransactionCommandService {

    private final TransactionRepository transactionCommandRepository;
    private final TransactionCommandMapper transactionCommandMapper;
    private final AccountCommandRepository accountCommandRepository;
    private final CardRepository cardCommandRepository;
    private final IdempotencyRepository idempotencyRepository;
    private final CardCommandService cardCommandService;



    @Transactional
    public TransactionCommandDto transfer(String fromCardNumber, String toCardNumber, BigDecimal amount, String idempotencyKey) {
        if (idempotencyRepository.exists(idempotencyKey)) {
            return (TransactionCommandDto) idempotencyRepository.get(idempotencyKey);
        }

        CardEntity fromCardEntity = cardCommandService.findByCardNumber(fromCardNumber);
        CardEntity toCardEntity = cardCommandService.findByCardNumber(toCardNumber);


        if(fromCardEntity == null || toCardEntity == null) {
            throw new CardNotFoundException("Card does not exist");
        }

        AccountEntity fromAccount = fromCardEntity.getAccount();
        AccountEntity toAccount = toCardEntity.getAccount();



        if(fromCardEntity.getAccount().getId().equals(toCardEntity.getAccount().getId()))
            throw new SelfTransferException("Cannot send money to yourself");

        if((fromCardEntity.getBalance().subtract(fromCardEntity.getBlockedAmount())).compareTo(amount) < 0
        || (fromCardEntity.getBalance().add(fromCardEntity.getBlockedAmount())).doubleValue() < 0) {
            throw new InsufficientFundsException("Insufficient balance");
        }

        BigDecimal commission = amount.multiply(BigDecimal.valueOf(0.02));
        fromCardEntity.setBlockedAmount(fromCardEntity.getBlockedAmount().subtract(amount.add(commission)));
        fromCardEntity.setSettled(Settled.NO_SENDER);


        if(!fromCardEntity.getCurrency().equals(toCardEntity.getCurrency())) {
           amount = Currency.convert(amount, fromCardEntity.getCurrency(), toCardEntity.getCurrency());
        }

        toCardEntity.setBlockedAmount(toCardEntity.getBlockedAmount().add(amount));
        toCardEntity.setSettled(Settled.NO_RECEIVER);

        cardCommandRepository.save(fromCardEntity);
        cardCommandRepository.save(toCardEntity);
        accountCommandRepository.save(fromAccount);
        accountCommandRepository.save(toAccount);

        TransactionEntity transactionEntity = new TransactionEntity();
        transactionEntity.setFromAccount(fromAccount);
        transactionEntity.setToAccount(toAccount);
        transactionEntity.setFromCard(fromCardEntity);
        transactionEntity.setToCard(toCardEntity);
        transactionEntity.setAmount(amount);


        TransactionCommandDto result = transactionCommandMapper.toTransactionCommandDto(
                transactionCommandRepository.save(transactionEntity));

        result.setIdempotencyKey( idempotencyKey );
        idempotencyRepository.save(idempotencyKey, result);

        return result;
    }


    public TransactionCommandDto deleteTransactionByTransactionId(Long id) {
        TransactionEntity transactionEntity = transactionCommandRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("No transaction found with id: " + id));
        transactionCommandRepository.deleteById(id);
        return transactionCommandMapper.toTransactionCommandDto(transactionEntity);
    }


    public TransactionCommandDto deleteTransactionByAccountId(Long id) {
        TransactionEntity transactionEntity = transactionCommandRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException("No transaction found with id: " + id));
        transactionCommandRepository.deleteByFromAccountOrToAccount(accountCommandRepository
                .findById(id)
                .orElseThrow(() ->new AccountNotFoundException("No account found with id: " + id)));
        return transactionCommandMapper.toTransactionCommandDto(transactionEntity);
    }
}
