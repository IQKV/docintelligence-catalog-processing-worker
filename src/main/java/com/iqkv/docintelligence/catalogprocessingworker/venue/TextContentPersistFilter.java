package com.iqkv.docintelligence.catalogprocessingworker.venue;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Inserts a {@link com.iqkv.docintelligence.venue.VenueTextContent} row and embeds it when the
 * extraction produced raw text. Skipped for image assets where {@code rawText} is {@code null} or
 * blank. Delegates the write to {@link VenueTextContentPersister}; a failure there is logged and
 * swallowed — a missing text-content row never fails the pipeline.
 */
@Component
@Order(40)
class TextContentPersistFilter implements VenueProcessingFilter {

  private final VenueTextContentPersister persister;

  TextContentPersistFilter(final VenueTextContentPersister persister) {
    this.persister = persister;
  }

  @Override
  public void apply(final VenueProcessingContext ctx) {
    persister.persistIfAbsent(ctx.venue().getId(), ctx.asset().getId(),
        ctx.asset().getFileName(), ctx.rawText());
  }
}
