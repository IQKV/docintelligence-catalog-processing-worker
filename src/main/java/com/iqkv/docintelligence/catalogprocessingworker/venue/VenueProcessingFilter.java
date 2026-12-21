package com.iqkv.docintelligence.catalogprocessingworker.venue;

/**
 * One step in the venue post-extraction processing chain.
 *
 * <p>Implementations are Spring {@code @Component} beans ordered with {@code @Order}.
 * {@link VenueAssetProcessingService} injects the full {@code List<VenueProcessingFilter>}
 * and runs them in order inside the extraction try-block.
 *
 * <p>A filter may throw any exception to abort the chain; the caller marks the asset
 * {@code FAILED} and rethrows as {@link IllegalStateException}.
 */
interface VenueProcessingFilter {

  /**
   * Applies this step to the processing context.
   *
   * @param ctx shared state for the current pipeline run
   * @throws Exception on unrecoverable failure — aborts the chain
   */
  void apply(VenueProcessingContext ctx) throws Exception;
}
