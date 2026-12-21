package com.iqkv.docintelligence.catalogprocessingworker.infrastructure.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Configures the shared Jackson 3.x {@link JsonMapper} bean.
 *
 * <p>Shared by RabbitMQ message conversion ({@link RabbitMQMessageConverterConfig})
 * and any component that injects {@code JsonMapper} directly.
 */
@Configuration(proxyBeanMethods = false)
class JacksonJsonMapperConfig {

  @Bean
  JsonMapper jacksonJsonMapper() {
    final var builder = JsonMapper.builder();
    builder
        .changeDefaultPropertyInclusion(include -> include.withValueInclusion(JsonInclude.Include.NON_NULL))
        .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
        .disable(
            DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
            DeserializationFeature.FAIL_ON_IGNORED_PROPERTIES)
        .enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
        .findAndAddModules();
    return builder.build();
  }
}
