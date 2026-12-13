package com.ledger.service.query.mapper;

import com.system.transactionalbank.command.model.dto.AccountCommandDto;
import com.system.transactionalbank.query.model.dto.AccountQueryDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",unmappedTargetPolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface AccountQueryMapper {

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "username", source = "username")
    @Mapping(target = "customerName", source = "customerName")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "balance", source = "balance")
    AccountQueryDto toAccountQueryDto(AccountCommandDto accountCommandDto);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "username", source = "username")
    @Mapping(target = "customerName", source = "customerName")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "balance", source = "balance")
    AccountCommandDto toAccountCommandDto(AccountQueryDto accountQueryDto);

}
