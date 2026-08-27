package com.barberflow.financial.configuration;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.*;

@Configuration
public class MessagingConfiguration {
  @Bean TopicExchange barberEvents() { return ExchangeBuilder.topicExchange("barber.events").durable(true).build(); }
}