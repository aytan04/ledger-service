package com.ledger.service.query;

import com.system.transactionalbank.query.model.dto.CardQueryDto;
import com.system.transactionalbank.query.service.CardQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/cards")
@Tag(name = "Card Queries", description = "APIs for card retrieval")
@RequiredArgsConstructor
public class CardQueryController {

    private final CardQueryService cardQueryService;

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.FOUND)
    @Operation(summary = "Get card by id", description = "Gets the specified card.")
    public CardQueryDto findById(@PathVariable Long id) {
        return cardQueryService.findById(id);
    }

    @GetMapping("/all")
    @ResponseStatus(HttpStatus.FOUND)
    @Operation(summary = "Get all cards", description = "Gets all cards.")
    public List<CardQueryDto> getAll() {
        return cardQueryService.getAll();
    }

    @GetMapping("/balance/{id}")
    @ResponseStatus(HttpStatus.FOUND)
    @Operation(summary = "Get card balance by id", description = "Gets the specified card balance.")
    public BigDecimal getBalance(@PathVariable Long id) {
        return cardQueryService.getBalance(id);
    }
}
