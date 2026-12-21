package com.iqkv.docintelligence.catalogprocessingworker.venue;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Structured extraction result produced by the LLM from a venue document.
 *
 * <p>All fields are nullable — the model returns {@code null} for any field it cannot locate
 * in the source text. The caller applies a heuristic fallback chain for required fields
 * ({@code name}) before persisting.
 *
 * <p>{@code confidence} is the model's self-assessed extraction quality on a 0–1 scale; callers
 * clamp it to [0.0, 1.0] and fall back to {@code 0.3} when the model omits it.
 *
 * <p>Field names and allowed values are aligned with the front-end metadata spec
 * ({@code metadata-spec.ts}) so extracted values map directly to displayable metadata rows.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
record VenueExtraction(
    // ── Core venue identity ───────────────────────────────────────────────────
    String name,
    String address,
    String city,
    Double locationLat,
    Double locationLng,
    Double confidence,
    String description,
    String category,
    String country,
    String positioningLine,
    List<String> searchTags,
    // Free-text location context not captured by the address (e.g. transport access).
    String locationNotes,
    // Comma-separated amenity tags (e.g. "Rooftop terrace, Built-in bar").
    String amenities,

    // ── Capacity ──────────────────────────────────────────────────────────────
    Integer maxCapacity,
    Integer standingCapacity,
    Integer seatedCapacity,
    Integer classroomCapacity,
    Integer conferenceCapacity,
    Integer cocktailCapacity,
    List<RoomArea> rooms,
    String floorPlanAccess,

    // ── Catering ──────────────────────────────────────────────────────────────
    // One of: "In-house catering only", "External catering only",
    // "In-house and external catering both allowed", "Catering not specified".
    String cateringPolicy,
    String cateringNotes,
    List<String> cateringFormats,
    Boolean kosherAvailable,
    Boolean halalAvailable,
    Boolean veganAvailable,

    // ── AV & technology ───────────────────────────────────────────────────────
    Boolean builtInAv,
    Boolean wifi,
    Boolean projector,
    Boolean riggingPoints,
    Integer internetBandwidthMbps,
    String technicalNotes,
    List<TechnicalSpecification> technicalSpecifications,

    // ── Accessibility ─────────────────────────────────────────────────────────
    Boolean adaCompliant,
    Boolean elevatorAccess,
    Boolean accessibleRestrooms,
    Boolean wheelchairStageAccess,

    // ── Outdoor space ─────────────────────────────────────────────────────────
    Boolean outdoorSpaceAvailable,
    Boolean outdoorSpaceCovered,
    Integer outdoorSpaceSqm,

    // ── Exclusivity ───────────────────────────────────────────────────────────
    Boolean exclusiveUse,
    Boolean sharedSpace,

    // ── Logistics ─────────────────────────────────────────────────────────────
    // Noise curfew in 24-hour HH:mm format (e.g. "23:00").
    String curfewTime,
    String loadInAccess,
    Integer parkingSpaces,
    Boolean valetAvailable,
    Double setupHoursBefore,
    Double teardownHoursAfter,

    // ── Pricing ───────────────────────────────────────────────────────────────
    // ISO 4217 code derived from symbol when not explicit: £→GBP, €→EUR, $→USD.
    String currency,
    Double minimumSpend,
    Double rentalFeeIndicative,
    List<PriceLine> priceLines,
    String commercialTerms,

    // ── Online / social ───────────────────────────────────────────────────────
    // Instagram handle including the @ prefix (e.g. "@venuename").
    String instagramHandle,
    Double googleRating,
    Integer googleReviewCount
) {

  /**
   * A named room or area and its event capacities.
   */
  record RoomArea(String name, Integer seated, Integer standing, String notes) {
  }

  /**
   * One label/value pair from a venue's technical specification.
   */
  record TechnicalSpecification(String name, String value) {
  }

  /**
   * One hire rate and its unit.
   */
  record PriceLine(String name, Double amount, String unit) {
  }
}
