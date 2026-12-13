package com.ledger.service.query.dto;

import com.ledger.service.command.dao.dto.AccountCommandDto;
import com.ledger.service.command.dao.dto.Dto;
import com.ledger.service.enums.CardTypeFunction;
import com.ledger.service.enums.CardTypeNetwork;
import com.ledger.service.enums.Currency;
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
