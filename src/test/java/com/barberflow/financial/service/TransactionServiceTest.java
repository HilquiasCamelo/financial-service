package com.barberflow.financial.service;

import com.barberflow.financial.dto.TransactionRequest;
import com.barberflow.financial.dto.TransactionResponse;
import com.barberflow.financial.entity.TransactionEntity;
import com.barberflow.financial.event.DomainEventPublisher;
import com.barberflow.financial.exception.ResourceNotFoundException;
import com.barberflow.financial.mapper.TransactionMapper;
import com.barberflow.financial.repository.TransactionRepository;
import com.barberflow.financial.security.ResourceAccess;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TransactionServiceTest {
  private TransactionRepository repository;
  private TransactionMapper mapper;
  private DomainEventPublisher events;
  private TransactionService service;
  private ResourceAccess access;

  @BeforeEach
  void setUp() {
    repository = mock(TransactionRepository.class);
    mapper = mock(TransactionMapper.class);
    events = mock(DomainEventPublisher.class);
    access = mock(ResourceAccess.class);
    when(access.current()).thenReturn(new ResourceAccess.Principal(UUID.randomUUID(), "tenant-a", Set.of("SYSTEM_ADMIN")));
    service = new TransactionService(repository, mapper, events, access);
  }

  @Test
  void shouldCreateTransactionAndPublishEvent() {
    var request = new TransactionRequest("  Example  ", "ACTIVE", "{}");
    var response = response("Example", "ACTIVE");
    when(repository.save(any(TransactionEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
    when(mapper.toResponse(any(TransactionEntity.class))).thenReturn(response);

    assertThat(service.create(request)).isSameAs(response);

    var captor = ArgumentCaptor.forClass(TransactionEntity.class);
    verify(repository).save(captor.capture());
    assertThat(captor.getValue().getName()).isEqualTo("Example");
    assertThat(captor.getValue().getId()).isNotNull();
    verify(events).publish(eq("payment.received"), any());
  }

  @Test
  void shouldReturnTransactionWhenItExists() {
    var id = UUID.randomUUID();
    var entity = entity(id, "Existing", "ACTIVE");
    var response = response("Existing", "ACTIVE");
    when(repository.findById(id)).thenReturn(Optional.of(entity));
    when(mapper.toResponse(entity)).thenReturn(response);

    assertThat(service.get(id)).isSameAs(response);
  }

  @Test
  void shouldRejectMissingTransaction() {
    var id = UUID.randomUUID();
    when(repository.findById(id)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> service.get(id))
      .isInstanceOf(ResourceNotFoundException.class)
      .hasMessageContaining(id.toString());
    verify(mapper, never()).toResponse(any());
  }

  @Test
  void shouldListAndMaptransactions() {
    var pageable = PageRequest.of(0, 10);
    var entity = entity(UUID.randomUUID(), "Listed", "ACTIVE");
    when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity), pageable, 1));
    when(mapper.toResponse(entity)).thenReturn(response("Listed", "ACTIVE"));

    assertThat(service.list(pageable).getContent())
      .extracting(TransactionResponse::name)
      .containsExactly("Listed");
  }

  @Test
  void shouldUpdateTransaction() {
    var id = UUID.randomUUID();
    var entity = entity(id, "Before", "ACTIVE");
    when(repository.findById(id)).thenReturn(Optional.of(entity));
    when(repository.save(entity)).thenReturn(entity);
    when(mapper.toResponse(entity)).thenAnswer(invocation -> response(entity.getName(), entity.getStatus()));

    var result = service.update(id, new TransactionRequest("  After ", "INACTIVE", "{\"changed\":true}"));

    assertThat(result.name()).isEqualTo("After");
    assertThat(entity.getStatus()).isEqualTo("INACTIVE");
    assertThat(entity.getUpdatedAt()).isNotNull();
  }

  @Test
  void shouldDeleteExistingTransaction() {
    var id = UUID.randomUUID();
    var entity = entity(id, "Delete", "ACTIVE");
    when(repository.findById(id)).thenReturn(Optional.of(entity));

    service.delete(id);

    verify(repository).delete(entity);
  }

  private TransactionEntity entity(UUID id, String name, String status) {
    return TransactionEntity.builder().id(id).name(name).status(status).details("{}")
      .createdAt(Instant.parse("2026-01-01T00:00:00Z"))
      .updatedAt(Instant.parse("2026-01-01T00:00:00Z")).build();
  }

  private TransactionResponse response(String name, String status) {
    return new TransactionResponse(UUID.randomUUID(), name, status, "{}",
      Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-01-01T00:00:00Z"));
  }
}
