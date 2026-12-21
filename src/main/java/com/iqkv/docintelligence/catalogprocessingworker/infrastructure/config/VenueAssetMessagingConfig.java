package com.iqkv.docintelligence.catalogprocessingworker.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ topology for the venue asset processing work.
 *
 * <p>Declares the shared {@code iqkv.events} topic exchange (also declared by
 * {@code docintelligence-catalog-service}; re-declaring it is idempotent), binds this worker's own
 * queue to the {@code venue.asset.uploaded} routing key, and dead-letters poison messages to a
 * dedicated DLQ on the shared {@code iqkv.dlx}.
 */
@Configuration
@ConditionalOnProperty(name = "iqkv.messaging.rabbitmq.enabled", havingValue = "true")
public class VenueAssetMessagingConfig {

  public static final String EVENTS_EXCHANGE = "iqkv.events";
  public static final String DLX_EXCHANGE = "iqkv.dlx";

  public static final String VENUE_ASSET_QUEUE = "docintelligence.catalog.processing.venue-asset";
  public static final String VENUE_ASSET_DLQ = "docintelligence.catalog.processing.venue-asset.dlq";

  /**
   * Published by {@code docintelligence-catalog-service} when an asset upload is confirmed.
   */
  public static final String ROUTING_VENUE_ASSET_UPLOADED = "venue.asset.uploaded";
  /**
   * Routing key for WebSocket-only push notifications — shared with {@code foundation-iam-service}.
   * Published by this worker after venue extraction completes or fails so the uploader
   * receives a WebSocket push via the existing notification bell infrastructure.
   * No email is sent on this routing key.
   */
  public static final String ROUTING_NOTIFICATION_IAM_PUSH = "notification.iam.push";

  private static final long TTL_24H_MS = 86_400_000L;

  @Bean
  public TopicExchange eventsExchange() {
    return new TopicExchange(EVENTS_EXCHANGE, true, false);
  }

  @Bean
  public TopicExchange deadLetterExchange() {
    return new TopicExchange(DLX_EXCHANGE, true, false);
  }

  @Bean
  public Queue venueAssetQueue() {
    return QueueBuilder.durable(VENUE_ASSET_QUEUE)
        .withArgument("x-dead-letter-exchange", DLX_EXCHANGE)
        // Without an explicit routing key the dead-lettered message keeps
        // 'venue.asset.uploaded' and would never match the DLQ binding below.
        .withArgument("x-dead-letter-routing-key", VENUE_ASSET_DLQ)
        .withArgument("x-message-ttl", TTL_24H_MS)
        .build();
  }

  @Bean
  public Queue venueAssetDeadLetterQueue() {
    return new Queue(VENUE_ASSET_DLQ, true);
  }

  @Bean
  public Binding venueAssetBinding(final Queue venueAssetQueue, final TopicExchange eventsExchange) {
    return BindingBuilder.bind(venueAssetQueue).to(eventsExchange)
        .with(ROUTING_VENUE_ASSET_UPLOADED);
  }

  @Bean
  public Binding venueAssetDlqBinding(final Queue venueAssetDeadLetterQueue,
                                      final TopicExchange deadLetterExchange) {
    return BindingBuilder.bind(venueAssetDeadLetterQueue).to(deadLetterExchange)
        .with(VENUE_ASSET_DLQ);
  }
}
