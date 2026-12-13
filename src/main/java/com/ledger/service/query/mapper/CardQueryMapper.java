package com.ledger.service.query.mapper;

import com.ledger.service.command.dao.dto.CardCommandDto;
import com.ledger.service.query.dto.CardQueryDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CardQueryMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "cardHolderName", target = "cardHolderName")
    @Mapping(source = "cardNumber", target = "cardNumber")
    @Mapping(source = "cardTypeFunction", target = "cardTypeFunction")
    @Mapping(source = "cardTypeNetwork", target = "cardTypeNetwork")
    @Mapping(source = "balance", target = "balance")
    @Mapping(source ="account",target = "account")
    @Mapping(source = "currency",target = "currency")
    CardQueryDto toCardQueryDto(CardCommandDto cardCommandDto);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "cardHolderName", target = "cardHolderName")
    @Mapping(source = "cardNumber", target = "cardNumber")
    @Mapping(source = "cardTypeFunction", target = "cardTypeFunction")
    @Mapping(source = "cardTypeNetwork", target = "cardTypeNetwork")
    @Mapping(source = "balance", target = "balance")
    @Mapping(source ="account",target = "account")
    @Mapping(source = "currency",target = "currency")
    CardCommandDto toCardCommandDto(CardQueryDto cardQueryDto);
}
