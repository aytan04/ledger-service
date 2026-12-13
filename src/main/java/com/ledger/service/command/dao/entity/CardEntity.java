package com.ledger.service.command.dao.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.system.transactionalbank.shared.enumeration.CardTypeFunction;
import com.system.transactionalbank.shared.enumeration.CardTypeNetwork;
import com.system.transactionalbank.shared.enumeration.Currency;
import com.system.transactionalbank.shared.enumeration.Settled;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "cards")
public class CardEntity extends BaseEntity {

    @Column(name = "card_holder_name",nullable = false)
    private String cardHolderName;

    @Column(name = "card_number",nullable = false,unique = true)
    private String cardNumber;

    @Column(name = "expiration_date",nullable = false)
    private String expirationDate;

    @Column(name = "cvv",nullable = false)
    private String cvv;

    @Enumerated(EnumType.STRING)
    @Column(name = "card_type_network",nullable = false)
    private CardTypeNetwork cardTypeNetwork;

    @Enumerated(EnumType.STRING)
    @Column(name = "card_type_function")
    private CardTypeFunction cardTypeFunction;

    @Column(name = "balance",nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "blocked_amount",nullable = false)
    private BigDecimal blockedAmount = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account")
    @JsonBackReference
    private AccountEntity account;

    @Enumerated(EnumType.STRING)
    @Column(name = "settled")
    private Settled settled;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency",nullable = false)
    private Currency currency;

    @OneToMany(mappedBy = "fromCard", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TransactionEntity> sentTransactions;

    @OneToMany(mappedBy = "toCard", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TransactionEntity> receivedTransactions;
}
