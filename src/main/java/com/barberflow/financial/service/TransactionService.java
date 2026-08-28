package com.barberflow.financial.service;

import com.barberflow.financial.dto.*;
import com.barberflow.financial.entity.TransactionEntity;
import com.barberflow.financial.event.*;
import com.barberflow.financial.exception.ResourceNotFoundException;
import com.barberflow.financial.mapper.TransactionMapper;
import com.barberflow.financial.repository.TransactionRepository;
import com.barberflow.financial.usecase.ManageTransactionUseCase;
import com.barberflow.financial.security.ResourceAccess;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class TransactionService implements ManageTransactionUseCase {
  private final TransactionRepository repository;
  private final TransactionMapper mapper;
  private final DomainEventPublisher events;
  private final ResourceAccess access;
  public TransactionService(TransactionRepository repository, TransactionMapper mapper, DomainEventPublisher events, ResourceAccess access) {
    this.repository = repository; this.mapper = mapper; this.events = events; this.access = access;
  }
  public TransactionResponse create(TransactionRequest request) {
    var principal = access.current();
    var now = Instant.now();
    var entity = TransactionEntity.builder().id(UUID.randomUUID()).name(request.name().trim())
      .status(request.status()).details(request.details()).tenantId(principal.requiredTenant()).ownerUserId(principal.userId())
      .createdAt(now).updatedAt(now).build();
    entity = repository.save(entity);
    events.publish("payment.received", new DomainEvent(UUID.randomUUID(), "payment.received", entity.getId(), now, mapper.toResponse(entity)));
    return mapper.toResponse(entity);
  }
  @Transactional(readOnly = true)
  public TransactionResponse get(UUID id) { return mapper.toResponse(find(id)); }
  @Transactional(readOnly = true)
  public Page<TransactionResponse> list(Pageable pageable) {
    var principal = access.current();
    if (principal.systemAdmin()) return repository.findAll(pageable).map(mapper::toResponse);
    return repository.findAllByTenantId(principal.requiredTenant(), pageable).map(mapper::toResponse);
  }
  public TransactionResponse update(UUID id, TransactionRequest request) {
    var entity = find(id); entity.setName(request.name().trim()); entity.setStatus(request.status());
    entity.setDetails(request.details()); entity.setUpdatedAt(Instant.now());
    return mapper.toResponse(repository.save(entity));
  }
  public void delete(UUID id) { repository.delete(find(id)); }
  private TransactionEntity find(UUID id) {
    var principal = access.current();
    return repository.findById(id).filter(entity -> principal.canManage(entity.getTenantId()))
      .orElseThrow(() -> new ResourceNotFoundException("Transaction " + id + " not found"));
  }
}
