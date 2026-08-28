package com.barberflow.financial.repository;

import com.barberflow.financial.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
import org.springframework.data.domain.*;

public interface TransactionRepository extends JpaRepository<TransactionEntity, UUID> {
  Page<TransactionEntity> findAllByTenantId(String tenantId, Pageable pageable);
}
