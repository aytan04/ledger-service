package com.ledger.service.query.mapper;
import com.ledger.service.command.dao.dto.TransactionCommandDto;
import com.ledger.service.query.dto.TransactionQueryDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface TransactionQueryMapper {

    @Mapping(source = "id", target = "id")
    @Mapping(source = "fromAccount", target = "fromAccount")
    @Mapping(source = "toAccount", target = "toAccount")
    @Mapping(source = "timestamp", target = "timestamp")
    @Mapping(source = "amount", target = "amount")
    TransactionQueryDto toTransactionQueryDto(TransactionCommandDto transactionCommandDto);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "fromAccount", target = "fromAccount")
    @Mapping(source = "toAccount", target = "toAccount")
    @Mapping(source = "timestamp", target = "timestamp")
    @Mapping(source = "amount", target = "amount")
    TransactionCommandDto toTransactionCommandDto(TransactionQueryDto transactionQueryDto);
}
