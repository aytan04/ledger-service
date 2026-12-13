package com.ledger.service.query.service;

import com.system.transactionalbank.command.dao.entity.CardEntity;
import com.system.transactionalbank.command.dao.repository.CardCommandRepository;
import com.system.transactionalbank.command.mapper.CardCommandMapper;
import com.system.transactionalbank.command.model.dto.CardCommandDto;
import com.system.transactionalbank.query.mapper.CardQueryMapper;
import com.system.transactionalbank.query.model.dto.CardQueryDto;
import com.system.transactionalbank.query.repository.CardQueryRepository;
import com.system.transactionalbank.shared.enumeration.Settled;
import com.system.transactionalbank.shared.exception.CardNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CardQueryService {

    private final CardQueryRepository cardQueryRepository;
    private final CardQueryMapper cardQueryMapper;
    private final CardCommandRepository cardCommandRepository;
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
