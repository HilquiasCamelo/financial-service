package com.barberflow.financial.controller;

import com.barberflow.financial.dto.TransactionRequest;
import com.barberflow.financial.dto.TransactionResponse;
import com.barberflow.financial.usecase.ManageTransactionUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TransactionControllerTest {
  private ManageTransactionUseCase useCase;
  private MockMvc mvc;

  @BeforeEach
  void setUp() {
    useCase = mock(ManageTransactionUseCase.class);
    mvc = MockMvcBuilders.standaloneSetup(new TransactionController(useCase))
      .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
      .build();
  }

  @Test
  void shouldCreateTransactionAndReturn201() throws Exception {
    when(useCase.create(any(TransactionRequest.class))).thenReturn(response());

    mvc.perform(post("/api/v1/transactions")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"name\":\"Example\",\"status\":\"ACTIVE\",\"details\":\"{}\"}"))
      .andExpect(status().isCreated())
      .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
      .andExpect(jsonPath("$.name").value("Example"));
  }

  @Test
  void shouldRejectInvalidTransactionRequest() throws Exception {
    mvc.perform(post("/api/v1/transactions")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"name\":\"\",\"status\":\"\",\"details\":null}"))
      .andExpect(status().isBadRequest());
    verifyNoInteractions(useCase);
  }

  @Test
  void shouldGetTransactionById() throws Exception {
    var id = UUID.randomUUID();
    when(useCase.get(id)).thenReturn(response());

    mvc.perform(get("/api/v1/transactions/{id}", id))
      .andExpect(status().isOk())
      .andExpect(jsonPath("$.status").value("ACTIVE"));
    verify(useCase).get(id);
  }

  @Test
  void shouldDeleteTransactionAndReturn204() throws Exception {
    var id = UUID.randomUUID();

    mvc.perform(delete("/api/v1/transactions/{id}", id))
      .andExpect(status().isNoContent());
    verify(useCase).delete(id);
  }

  private TransactionResponse response() {
    return new TransactionResponse(UUID.randomUUID(), "Example", "ACTIVE", "{}",
      Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-01-01T00:00:00Z"));
  }
}
