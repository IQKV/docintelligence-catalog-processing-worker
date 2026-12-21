package com.iqkv.docintelligence.catalogprocessingworker.venue;

import java.util.Map;
import java.util.UUID;

/**
 * RabbitMQ message published to {@code notification.iam.push} on the shared {@code iqkv.events}
 * exchange. Mirrors the JSON shape of {@code foundation-iam-service}'s
 * {@code UserPushNotificationEvent} so the IAM consumer can deserialise it without a shared
 * dependency.
 *
 * <p>The publisher (this service) resolves {@code title} and {@code message} into the final
 * display text — the IAM consumer stores and delivers them as-is with no i18n lookup.
 * {@code severity} must be one of {@code INFO}, {@code SUCCESS}, {@code WARNING}, {@code ERROR}.
 */
public record VenueImportNotificationEvent(
    UUID targetUserId,
    String title,
    String message,
    String severity,
    String type,
    Map<String, Object> payload) {
}
