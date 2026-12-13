package com.ledger.service.query.dto;


import com.system.transactionalbank.shared.Dto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionQueryDto extends Dto implements Serializable {


    private AccountQueryDto fromAccount;

    private AccountQueryDto toAccount;

    private BigDecimal amount;

    private LocalDateTime timestamp;
}
