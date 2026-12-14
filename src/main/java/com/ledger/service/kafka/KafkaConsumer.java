package com.ledger.service.kafka;

import com.ledger.service.command.dao.dto.AccountCommandDto;
import com.ledger.service.command.dao.dto.CardCommandDto;
import com.ledger.service.command.dao.dto.TransactionCommandDto;
import com.ledger.service.command.service.AccountCommandService;
import com.ledger.service.command.service.CardCommandService;
import com.ledger.service.command.service.TransactionCommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaConsumer {

    private final TransactionCommandService transactionCommandService;
    private final AccountCommandService accountCommandService;
    private final CardCommandService cardCommandService;

    @KafkaListener(
            topics = "transaction-requests",
            groupId = "transaction-command-group",
            containerFactory = "transactionCommandKafkaListenerContainerFactory"
    )
    public void consumeTransferRequest(TransactionCommandDto request) {
        if (request == null) {
            System.out.println("Received null transfer request, skipping");
            return;
        }
        try {
            transactionCommandService.transfer(
                    request.getFromAccount().getCards().get(0).getCardNumber(),
                    request.getToAccount().getCards().get(0).getCardNumber(),
                    request.getAmount(),
                    request.getIdempotencyKey()
            );
            System.out.println("Processed transfer: " + request.getIdempotencyKey());
        } catch (Exception e) {
            System.err.println("Error processing transfer: " + e.getMessage());
        }
    }

    @KafkaListener(
            topics = "account-commands",
            groupId = "account-command-group",
            containerFactory = "accountCommandKafkaListenerContainerFactory"
    )
    public void consumeAccountCommand(AccountCommandDto request) {
        if (request == null) {
            System.out.println("Received null account command, skipping");
            return;
        }
        try {
            accountCommandService.createAccount(request);
            System.out.println("Processed account command: " + request.getIdempotencyKey());
        } catch (Exception e) {
            System.err.println("Error processing account command: " + e.getMessage());
        }
    }

    @KafkaListener(
            topics = "card-commands",
            groupId = "card-command-group",
            containerFactory = "cardCommandKafkaListenerContainerFactory"
    )
    public void consumeCardCommand(CardCommandDto request) {
        if (request == null) {
            System.out.println("Received null card command, skipping");
            return;
        }
        try {
            cardCommandService.createCard(request, request.getAccount().getId());
            System.out.println("Processed card command: " + request.getIdempotencyKey());
        } catch (Exception e) {
            System.err.println("Error processing card command: " + e.getMessage());
        }
    }
}
