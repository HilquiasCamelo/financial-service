package com.barberflow.financial.mapper;

import com.barberflow.financial.domain.Transaction;
import com.barberflow.financial.dto.TransactionResponse;
import com.barberflow.financial.entity.TransactionEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TransactionMapper {
  Transaction toDomain(TransactionEntity entity);
  TransactionResponse toResponse(TransactionEntity entity);
}