package com.barberflow.financial.controller;

import com.barberflow.financial.dto.*;
import com.barberflow.financial.usecase.ManageTransactionUseCase;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
@Tag(name = "Transaction")
public class TransactionController {
  private final ManageTransactionUseCase useCase;
  public TransactionController(ManageTransactionUseCase useCase) { this.useCase = useCase; }
  @PostMapping ResponseEntity<TransactionResponse> create(@Valid @RequestBody TransactionRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(useCase.create(request));
  }
  @GetMapping("/{id}") TransactionResponse get(@PathVariable UUID id) { return useCase.get(id); }
  @GetMapping Page<TransactionResponse> list(@PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
    return useCase.list(pageable);
  }
  @PutMapping("/{id}") TransactionResponse update(@PathVariable UUID id, @Valid @RequestBody TransactionRequest request) {
    return useCase.update(id, request);
  }
  @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) void delete(@PathVariable UUID id) { useCase.delete(id); }
}
