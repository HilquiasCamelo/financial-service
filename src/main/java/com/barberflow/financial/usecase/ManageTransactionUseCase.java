package com.barberflow.financial.usecase;

import com.barberflow.financial.dto.*;
import org.springframework.data.domain.*;
import java.util.UUID;

public interface ManageTransactionUseCase {
  TransactionResponse create(TransactionRequest request);
  TransactionResponse get(UUID id);
  Page<TransactionResponse> list(Pageable pageable);
  TransactionResponse update(UUID id, TransactionRequest request);
  void delete(UUID id);
}