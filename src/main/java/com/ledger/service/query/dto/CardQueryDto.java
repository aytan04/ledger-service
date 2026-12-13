package com.ledger.service.query.dto;

import com.system.transactionalbank.command.model.dto.AccountCommandDto;
import com.system.transactionalbank.shared.Dto;
import com.system.transactionalbank.shared.enumeration.CardTypeFunction;
import com.system.transactionalbank.shared.enumeration.CardTypeNetwork;
import com.system.transactionalbank.shared.enumeration.Currency;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CardQueryDto extends Dto implements Serializable {

    private String cardHolderName;

    private String cardNumber;

    private CardTypeNetwork cardTypeNetwork;

    private CardTypeFunction cardTypeFunction;

    private BigDecimal balance;

    private AccountCommandDto account;

    private Currency currency;


}
