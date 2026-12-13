package com.ledger.service.command.controller;

import com.system.transactionalbank.command.mapper.CardCommandMapper;
import com.system.transactionalbank.command.model.dto.AccountCommandDto;
import com.system.transactionalbank.command.model.dto.TransactionCommandDto;
import com.system.transactionalbank.command.service.CardCommandService;
import com.system.transactionalbank.command.service.TransactionCommandService;
import com.system.transactionalbank.shared.util.kafka.KafkaConsumer;
import com.system.transactionalbank.shared.util.kafka.KafkaProducer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transaction Commands", description = "APIs for transaction creation, deletion, and updating")
public class TransactionCommandController {

    private final TransactionCommandService transactionCommandService;
    private final CardCommandService cardCommandService;
    private final CardCommandMapper cardCommandMapper;
    private final KafkaConsumer transactionKafkaConsumer;
    private final KafkaProducer transactionKafkaProducer;


    @PostMapping("/transfer")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Transfer money between accounts", description = "Creates a new transaction with provided information.")
    public TransactionCommandDto transfer(@RequestParam String fromCardNumber, @RequestParam String toCardNumber,
                                          @RequestParam BigDecimal amount,
                                          @RequestHeader(name = "Idempotency-Key",required = false) String idempotencyKey) {




        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            idempotencyKey = UUID.randomUUID().toString();
        }

        TransactionCommandDto dto = new TransactionCommandDto();
        dto.setIdempotencyKey(idempotencyKey);

        AccountCommandDto fromAccount = new AccountCommandDto();
        fromAccount.setCards(List.of(cardCommandMapper.toCardCommandDto(cardCommandService.findByCardNumber(fromCardNumber))));
        AccountCommandDto toAccount = new AccountCommandDto();
        toAccount.setCards(List.of(cardCommandMapper.toCardCommandDto(cardCommandService.findByCardNumber(toCardNumber))));

        dto.setFromAccount(fromAccount);
        dto.setToAccount(toAccount);
        dto.setAmount(amount);


        transactionKafkaProducer.sendRequest(dto,"transaction-requests");



        return transactionCommandService.transfer(fromCardNumber, toCardNumber, amount, idempotencyKey);
    }

    @DeleteMapping("/delete/transaction/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Delete transaction by transaction id", description = "Deletes the specified transaction.")
    public TransactionCommandDto deleteTransactionByTransactionId(@PathVariable Long id) {
        TransactionCommandDto transactionCommandDto = transactionCommandService.deleteTransactionByTransactionId(id);
        if (transactionCommandDto.getIdempotencyKey() == null ||transactionCommandDto.getIdempotencyKey().isBlank()) {
            transactionCommandDto.setIdempotencyKey(UUID.randomUUID().toString());
        }
        return transactionCommandDto;
    }

    @DeleteMapping("/delete/account/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Delete transaction by account(sender,receiver) id", description = "Deletes all transactions associated with the specified account.")
    public TransactionCommandDto deleteTransactionByAccountId(@PathVariable Long id) {
        TransactionCommandDto transactionCommandDto = transactionCommandService.deleteTransactionByAccountId(id);
        if (transactionCommandDto.getIdempotencyKey() == null ||transactionCommandDto.getIdempotencyKey().isBlank()) {
            transactionCommandDto.setIdempotencyKey(UUID.randomUUID().toString());
        }
        return transactionCommandDto;
    }
}
