package com.ledger.service.command.controller;

import com.system.transactionalbank.command.model.dto.AccountCommandDto;
import com.system.transactionalbank.command.model.dto.CardCommandDto;
import com.system.transactionalbank.command.service.CardCommandService;
import com.system.transactionalbank.shared.util.kafka.KafkaProducer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cards")
@Tag(name = "Card Commands", description = "APIs for card creation, update, and deletion")
@RequiredArgsConstructor
public class CardCommandController {

    private final CardCommandService cardCommandService;
    private final KafkaProducer kafkaProducer;

    @PostMapping("/create/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new card", description = "Creates a new card with provided information.")
    public CardCommandDto createCard(@PathVariable(name = "id") Long accountId , @RequestBody CardCommandDto cardCommandDto) {
        if (cardCommandDto.getIdempotencyKey() == null || cardCommandDto.getIdempotencyKey().isBlank()) {
            cardCommandDto.setIdempotencyKey(UUID.randomUUID().toString());
        }

        if (cardCommandDto.getAccount() == null) {
            cardCommandDto.setAccount(new AccountCommandDto());
        }
        cardCommandDto.getAccount().setId(accountId);

        kafkaProducer.sendRequest(cardCommandDto, "card-commands");
        return cardCommandService.createCard(cardCommandDto,accountId);
    }

    @PutMapping("/update/{accountId}/{cardId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update card", description = "Updates the specified card.")
    public CardCommandDto updateCard(@PathVariable Long accountId ,@PathVariable Long cardId,@RequestParam String[] property, @RequestParam Object... value) throws Exception {
        CardCommandDto cardCommandDto = cardCommandService.updateCard(cardId,accountId,property,value);
        if (cardCommandDto.getIdempotencyKey() == null || cardCommandDto.getIdempotencyKey().isBlank()) {
            cardCommandDto.setIdempotencyKey(UUID.randomUUID().toString());
        }
        return cardCommandDto;
    }

    @DeleteMapping("/delete/{accountId}/{cardId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Delete card", description = "Deletes the specified card.")
    public CardCommandDto deleteCard(@PathVariable Long accountId,@PathVariable Long cardId) {
        CardCommandDto cardCommandDto = cardCommandService.deleteCard(cardId,accountId);
        if (cardCommandDto.getIdempotencyKey() == null || cardCommandDto.getIdempotencyKey().isBlank()) {
            cardCommandDto.setIdempotencyKey(UUID.randomUUID().toString());
        }
        return cardCommandDto;
    }


}
