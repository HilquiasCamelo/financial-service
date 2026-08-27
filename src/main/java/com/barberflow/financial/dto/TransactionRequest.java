package com.barberflow.financial.dto;

import jakarta.validation.constraints.*;

public record TransactionRequest(
  @NotBlank @Size(max = 160) String name,
  @NotBlank @Size(max = 40) String status,
  @NotNull @Size(max = 10000) String details
) {}