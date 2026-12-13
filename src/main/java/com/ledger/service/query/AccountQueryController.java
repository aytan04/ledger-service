package com.ledger.service.query;

import com.system.transactionalbank.query.model.dto.AccountQueryDto;
import com.system.transactionalbank.query.model.dto.TransactionQueryDto;
import com.system.transactionalbank.query.service.AccountQueryService;
import com.system.transactionalbank.query.service.TransactionQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Account Queries", description = "APIs for account retrieval and balance retrieval")
public class AccountQueryController {

    private final AccountQueryService accountQueryService;
    private final TransactionQueryService transactionQueryService;

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.FOUND)
    @Operation(summary = "Get account by id", description = "Gets the specified account.")
    public AccountQueryDto findById(@PathVariable Long id) {
        return accountQueryService.findById(id);
    }

    @GetMapping("/all")
    @ResponseStatus(HttpStatus.FOUND)
    @Operation(summary = "Get all accounts", description = "Gets all accounts.")
    public List<AccountQueryDto> getAll() {
        return accountQueryService.getAll();
    }


    @GetMapping("/{id}/transactions")
    @ResponseStatus(HttpStatus.FOUND)
    @Operation(summary = "Get transactions by account id", description = "Gets all transactions associated with the specified account.")
    public List<TransactionQueryDto> getTransactions(@PathVariable Long id) {
        return transactionQueryService.findBySenderId(id);
    }
}
