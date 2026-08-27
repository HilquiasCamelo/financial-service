package com.barberflow.financial.dto;

import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(UUID id, String name, String status, String details, Instant createdAt, Instant updatedAt) {}