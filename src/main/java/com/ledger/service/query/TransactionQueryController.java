package com.ledger.service.query;

import com.system.transactionalbank.query.model.dto.TransactionQueryDto;
import com.system.transactionalbank.query.service.TransactionQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@Tag(name = "Transaction Queries", description = "APIs for transaction retrieval and balance retrieval")
public class TransactionQueryController {

    private final TransactionQueryService transactionQueryService;

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.FOUND)
    @Operation(summary = "Get transaction by id", description = "Gets the specified transaction.")
    public TransactionQueryDto findById(@PathVariable Long id) {
        return transactionQueryService.findById(id);
    }

    @GetMapping("/all")
    @ResponseStatus(HttpStatus.FOUND)
    @Operation(summary = "Get all transactions", description = "Gets all transactions.")
    public List<TransactionQueryDto> getAll() {
        return transactionQueryService.getAll();
    }

    @GetMapping("/from/{id}")
    @ResponseStatus(HttpStatus.FOUND)
    @Operation(summary = "Get transactions by sender account id", description = "Gets all transactions associated with the specified account.")
    public List<TransactionQueryDto> findBySenderId(@PathVariable Long id) {
        return transactionQueryService.findBySenderId(id);
    }

    @GetMapping("/to/{id}")
    @ResponseStatus(HttpStatus.FOUND)
    @Operation(summary = "Get transactions by receiver account id", description = "Gets all transactions associated with the specified account.")
    public List<TransactionQueryDto> findByReceiverId(@PathVariable Long id) {
        return transactionQueryService.findByReceiverId(id);
    }

}
