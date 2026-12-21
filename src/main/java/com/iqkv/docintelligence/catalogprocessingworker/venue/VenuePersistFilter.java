package com.iqkv.docintelligence.catalogprocessingworker.venue;

import com.iqkv.docintelligence.venue.Venue;
import com.iqkv.docintelligence.venue.VenueAssetMapper;
import com.iqkv.docintelligence.venue.VenueMapper;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Inserts the derived venue and links the asset to it (status → {@code EXTRACTED}).
 */
@Component
@Order(20)
class VenuePersistFilter implements VenueProcessingFilter {

  private final VenueMapper venueMapper;
  private final VenueAssetMapper assetMapper;
  private final VenueMetadataHistoryRecorder metadataHistoryRecorder;

  VenuePersistFilter(final VenueMapper venueMapper, final VenueAssetMapper assetMapper,
                     final VenueMetadataHistoryRecorder metadataHistoryRecorder) {
    this.venueMapper = venueMapper;
    this.assetMapper = assetMapper;
    this.metadataHistoryRecorder = metadataHistoryRecorder;
  }

  @Override
  public void apply(final VenueProcessingContext ctx) {
    // Set ownership fields before insert: the uploader owns the derived venue,
    // and FILE_IMPORT venues are public by default (org-tenant behaviour).
    final Venue venue = ctx.venue();
    venue.setCreatedBy(ctx.asset().getUploadedBy());
    venue.setVisibility(Venue.VISIBILITY_PUBLIC);
    venueMapper.insert(venue);
    metadataHistoryRecorder.recordImport(venue.getId(), venue.getMetadata(), venue.getCreatedBy());
    assetMapper.linkVenue(ctx.asset().getId(), venue.getId());
  }
}
