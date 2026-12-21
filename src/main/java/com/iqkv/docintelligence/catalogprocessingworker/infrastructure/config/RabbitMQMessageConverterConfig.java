package com.iqkv.docintelligence.catalogprocessingworker.infrastructure.config;

import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

/**
 * Configures RabbitMQ message serialization using Jackson 3.x.
 *
 * <p>Replaces the default {@code SimpleMessageConverter} (String / byte[] / Serializable)
 * with {@link JacksonJsonMessageConverter} so that event POJOs are automatically
 * serialized to and deserialized from JSON.
 *
 * <p>Reuses the shared {@link JsonMapper} from {@link JacksonJsonMapperConfig} to ensure
 * consistent JSON handling across REST responses and messaging payloads.
 *
 * <p>Activated only when {@code iqkv.messaging.rabbitmq.enabled=true} so the converter
 * is never registered when there is no RabbitMQ connection.
 */
@Configuration
@ConditionalOnProperty(name = "iqkv.messaging.rabbitmq.enabled", havingValue = "true")
class RabbitMQMessageConverterConfig {

  @Bean
  MessageConverter rabbitMessageConverter(final JsonMapper jsonMapper) {
    return new JacksonJsonMessageConverter(jsonMapper);
  }
}
