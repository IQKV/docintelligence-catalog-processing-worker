package com.iqkv.docintelligence.catalogprocessingworker.venue;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Back-fills blank venue fields from the master catalog before the venue is persisted,
 * so the embedding sees enriched values.
 */
@Component
@Order(10)
class MasterVenueMatchFilter implements VenueProcessingFilter {

  private final MasterVenueMatchService masterVenueMatchService;

  MasterVenueMatchFilter(final MasterVenueMatchService masterVenueMatchService) {
    this.masterVenueMatchService = masterVenueMatchService;
  }

  @Override
  public void apply(final VenueProcessingContext ctx) {
    masterVenueMatchService.match(ctx.venue());
  }
}
