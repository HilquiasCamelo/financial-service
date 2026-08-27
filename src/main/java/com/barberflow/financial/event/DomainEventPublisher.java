package com.barberflow.financial.event;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class DomainEventPublisher {
  private final RabbitTemplate rabbit;
  private final ObjectMapper objectMapper;
  public DomainEventPublisher(RabbitTemplate rabbit, ObjectMapper objectMapper) {
    this.rabbit = rabbit;
    this.objectMapper = objectMapper;
  }
  public void publish(String routingKey, DomainEvent event) {
    try {
      rabbit.convertAndSend("barber.events", routingKey, objectMapper.writeValueAsString(event));
    } catch (JsonProcessingException error) {
      throw new IllegalStateException("Could not serialize domain event", error);
    }
  }
}
