package com.barberflow.financial.service;

import com.barberflow.financial.dto.*;
import com.barberflow.financial.entity.TransactionEntity;
import com.barberflow.financial.event.*;
import com.barberflow.financial.exception.ResourceNotFoundException;
import com.barberflow.financial.mapper.TransactionMapper;
import com.barberflow.financial.repository.TransactionRepository;
import com.barberflow.financial.usecase.ManageTransactionUseCase;
import org.springframework.cache.annotation.*;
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
  public TransactionService(TransactionRepository repository, TransactionMapper mapper, DomainEventPublisher events) {
    this.repository = repository; this.mapper = mapper; this.events = events;
  }
  public TransactionResponse create(TransactionRequest request) {
    var now = Instant.now();
    var entity = TransactionEntity.builder().id(UUID.randomUUID()).name(request.name().trim())
      .status(request.status()).details(request.details()).createdAt(now).updatedAt(now).build();
    entity = repository.save(entity);
    events.publish("payment.received", new DomainEvent(UUID.randomUUID(), "payment.received", entity.getId(), now, mapper.toResponse(entity)));
    return mapper.toResponse(entity);
  }
  @Transactional(readOnly = true) @Cacheable(cacheNames = "transactions", key = "#id")
  public TransactionResponse get(UUID id) { return mapper.toResponse(find(id)); }
  @Transactional(readOnly = true)
  public Page<TransactionResponse> list(Pageable pageable) { return repository.findAll(pageable).map(mapper::toResponse); }
  @CachePut(cacheNames = "transactions", key = "#id")
  public TransactionResponse update(UUID id, TransactionRequest request) {
    var entity = find(id); entity.setName(request.name().trim()); entity.setStatus(request.status());
    entity.setDetails(request.details()); entity.setUpdatedAt(Instant.now());
    return mapper.toResponse(repository.save(entity));
  }
  @CacheEvict(cacheNames = "transactions", key = "#id")
  public void delete(UUID id) { repository.delete(find(id)); }
  private TransactionEntity find(UUID id) {
    return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Transaction " + id + " not found"));
  }
}