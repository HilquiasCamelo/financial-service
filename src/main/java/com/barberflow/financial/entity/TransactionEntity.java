package com.barberflow.financial.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "financial_transactions")
@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
public class TransactionEntity {
  @Id private UUID id;
  @Column(nullable = false, length = 160) private String name;
  @Column(nullable = false, length = 40) private String status;
  @Column(nullable = false, columnDefinition = "text") private String details;
  @Column(length = 80) private String tenantId;
  @Column private UUID ownerUserId;
  @Column(nullable = false, updatable = false) private Instant createdAt;
  @Column(nullable = false) private Instant updatedAt;
}
