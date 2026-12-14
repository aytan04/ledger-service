package com.ledger.service.command.controller;

import com.ledger.service.command.dao.dto.AccountCommandDto;
import com.ledger.service.command.service.AccountCommandService;
import com.ledger.service.kafka.KafkaProducer;
import com.ledger.service.validation.OnCreate;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Account Commands", description = "APIs for account creation, update, and deletion")
public class AccountCommandController {

    private final AccountCommandService accountCommandService;
    private final KafkaProducer kafkaProducer;


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new account", description = "Creates an account with provided information.")
    public AccountCommandDto createAccount(@Validated(OnCreate.class) @RequestBody AccountCommandDto accountCommandDto) {
        if (accountCommandDto.getIdempotencyKey() == null || accountCommandDto.getIdempotencyKey().isBlank()) {
            accountCommandDto.setIdempotencyKey(UUID.randomUUID().toString());
        }

        kafkaProducer.sendRequest(accountCommandDto, "account-commands");
        return accountCommandService.createAccount(accountCommandDto);
    }

    @PutMapping("/update/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update account", description = "Updates the specified account.")
    public AccountCommandDto updateAccount(@PathVariable Long id,@RequestParam String[] property, @RequestParam Object... value) throws Exception {
        AccountCommandDto accountCommandDto = accountCommandService.updateAccount(id,property,value);
        if (accountCommandDto.getIdempotencyKey() == null || accountCommandDto.getIdempotencyKey().isBlank()) {
            accountCommandDto.setIdempotencyKey(UUID.randomUUID().toString());
        }
        kafkaProducer.sendRequest(accountCommandDto, "account-commands");
        return accountCommandDto;
    }

    @PutMapping("/close/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Close account", description = "Closes the specified account.")
    public AccountCommandDto closeAccount(@PathVariable Long id) {
        AccountCommandDto accountCommandDto = accountCommandService.closeAccount(id);
        if (accountCommandDto.getIdempotencyKey() == null || accountCommandDto.getIdempotencyKey().isBlank()) {
            accountCommandDto.setIdempotencyKey(UUID.randomUUID().toString());
        }
        kafkaProducer.sendRequest(accountCommandDto, "account-commands");
        return accountCommandDto;
    }

    @DeleteMapping("/delete/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Delete account", description = "Deletes the specified account.")
    public AccountCommandDto deleteAccount(@PathVariable Long id) {
        AccountCommandDto accountCommandDto = accountCommandService.deleteAccount(id);
        if (accountCommandDto.getIdempotencyKey() == null || accountCommandDto.getIdempotencyKey().isBlank()) {
            accountCommandDto.setIdempotencyKey(UUID.randomUUID().toString());
        }
        kafkaProducer.sendRequest(accountCommandDto, "account-commands");
        return accountCommandDto;
    }
}
