package com.ledger.service.query.service;

import com.ledger.service.command.dao.dto.CardCommandDto;
import com.ledger.service.command.dao.entity.CardEntity;
import com.ledger.service.command.dao.repository.CardRepository;
import com.ledger.service.command.exception.CardNotFoundException;
import com.ledger.service.command.mapper.CardCommandMapper;
import com.ledger.service.enums.Settled;
import com.ledger.service.query.dto.CardQueryDto;
import com.ledger.service.query.mapper.CardQueryMapper;
import com.ledger.service.query.repository.CardQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static com.ledger.service.enums.Settled.NO_RECEIVER;
import static com.ledger.service.enums.Settled.NO_SENDER;

@Service
@RequiredArgsConstructor
public class CardQueryService {

    private final CardQueryRepository cardQueryRepository;
    private final CardQueryMapper cardQueryMapper;
    private final CardRepository cardCommandRepository;
    private final CardCommandMapper cardCommandMapper;

    public CardQueryDto findById(Long id) {

        CardEntity entity = cardCommandRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Card not found with id: " + id));

        BigDecimal newBalance = switch(entity.getSettled()) {
            case NO_SENDER -> entity.getBalance().subtract(entity.getBlockedAmount());
            case NO_RECEIVER -> entity.getBalance().add(entity.getBlockedAmount());
            default -> entity.getBalance();
        };


        CardCommandDto commandDto = cardCommandMapper.toCardCommandDto(entity);
        CardQueryDto dto = cardQueryMapper.toCardQueryDto(commandDto);
        dto.setBalance(newBalance);

        cardQueryRepository.saveCard(dto);

        return dto;

    }


    public List<CardQueryDto> getAll() {
        List<CardEntity> entities = cardCommandRepository.findAll();

        if (entities.isEmpty()) {
            throw new CardNotFoundException("No cards found");
        }

        List<CardQueryDto> dtos = new ArrayList<>();

        for (CardEntity entity : entities) {
            BigDecimal blocked = entity.getBlockedAmount() != null ? entity.getBlockedAmount() : BigDecimal.ZERO;

            if (entity.getSettled() == Settled.NO_SENDER) {
                entity.setBalance(entity.getBalance().subtract(blocked));
            } else if (entity.getSettled() == Settled.NO_RECEIVER) {
                entity.setBalance(entity.getBalance().add(blocked));
            }


            CardCommandDto commandDto = cardCommandMapper.toCardCommandDto(entity);
            CardQueryDto queryDto = cardQueryMapper.toCardQueryDto(commandDto);

            cardQueryRepository.saveCard(queryDto);
            dtos.add(queryDto);
        }
        return dtos;
    }


    public BigDecimal getBalance(Long id) {
        return findById(id).getBalance();
    }

}
