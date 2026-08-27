package com.barberflow.financial.domain;

import java.time.Instant;
import java.util.UUID;

public record Transaction(UUID id, String name, String status, String details, Instant createdAt, Instant updatedAt) {}