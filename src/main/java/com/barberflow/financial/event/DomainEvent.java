package com.barberflow.financial.event;

import java.time.Instant;
import java.util.UUID;

public record DomainEvent(UUID eventId, String type, UUID aggregateId, Instant occurredAt, Object payload) {}