package com.iqkv.docintelligence.catalogprocessingworker.venue;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Embeds the persisted venue via Ollama and writes the vector to the database.
 * Failures are swallowed inside {@link VenueEmbeddingService#embed} — a missing vector is
 * retried on the next backfill pass.
 */
@Component
@Order(30)
class VenueEmbedFilter implements VenueProcessingFilter {

  private final VenueEmbeddingService embeddingService;

  VenueEmbedFilter(final VenueEmbeddingService embeddingService) {
    this.embeddingService = embeddingService;
  }

  @Override
  public void apply(final VenueProcessingContext ctx) {
    embeddingService.embed(ctx.venue());
  }
}
