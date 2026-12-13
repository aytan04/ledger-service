package com.ledger.service.query.dto;

import com.system.transactionalbank.shared.Dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountQueryDto extends Dto implements Serializable {

    private String username;

    private String customerName;

    private String email;

    private BigDecimal balance;

    private List<TransactionQueryDto> sentTransactions;

    private List<TransactionQueryDto> receivedTransactions;

    private List<CardQueryDto> cards;

}
