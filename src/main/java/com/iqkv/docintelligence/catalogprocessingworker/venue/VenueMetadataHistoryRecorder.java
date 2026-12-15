/*
 * Copyright 2026 iQKV Foundation Team.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.iqkv.docintelligence.catalogprocessingworker.venue;

import java.util.UUID;

import com.iqkv.docintelligence.venue.VenueMetadataChange;
import com.iqkv.docintelligence.venue.VenueMetadataChangeMapper;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Appends provenance rows for the metadata of a venue derived by the import pipeline.
 *
 * <p>{@code venues.metadata} is a single JSONB document written whole at insert time by
 * {@link VenuePersistFilter}; the pipeline never edits an existing document, so every recorded
 * row is a first set ({@code oldValue} null). This walks the {@code items[]} array of the
 * document, keyed by the {@code {group, field}} pair the metadata schema uses, and appends one
 * {@link VenueMetadataChange#SOURCE_IMPORT} row per item. A skeleton document with no items
 * (the {@code NoInferenceStrategy} case) records nothing.
 *
 * <p>A {@code null} author records nothing, because {@code created_by} is required.
 */
@Component
class VenueMetadataHistoryRecorder {

  private final VenueMetadataChangeMapper mapper;
  private final JsonMapper jsonMapper;

  VenueMetadataHistoryRecorder(final VenueMetadataChangeMapper mapper, final JsonMapper jsonMapper) {
    this.mapper = mapper;
    this.jsonMapper = jsonMapper;
  }

  /**
   * Records the initial metadata of an imported venue as one history row per field.
   *
   * @param venueId  the venue just inserted by the pipeline
   * @param metadata the venue's metadata document; nullable
   * @param authorId the uploader, taken from the asset's {@code uploadedBy}; {@code null} records
   *                 nothing
   */
  void recordImport(final UUID venueId, final String metadata, final UUID authorId) {
    if (authorId == null) {
      return;
    }
    final JsonNode items = itemsNode(metadata);
    if (items == null) {
      return;
    }
    for (final JsonNode item : items) {
      final JsonNode field = item.get("field");
      if (field == null || field.isNull()) {
        continue;
      }
      final JsonNode group = item.get("group");
      final VenueMetadataChange change = new VenueMetadataChange();
      change.setId(UUID.randomUUID());
      change.setVenueId(venueId);
      change.setFieldGroup(group == null || group.isNull() ? null : group.asText());
      change.setFieldName(field.asText());
      change.setOldValue(null); // set for the first time by the import pipeline
      change.setNewValue(toJson(item.get("value")));
      change.setChangeSource(VenueMetadataChange.SOURCE_IMPORT);
      change.setCreatedBy(authorId);
      mapper.insert(change);
    }
  }

  /**
   * The {@code items} array of a metadata document, or {@code null} when the document is absent,
   * unparseable, or carries no well-formed {@code items} array.
   */
  private JsonNode itemsNode(final String metadata) {
    if (metadata == null || metadata.isBlank()) {
      return null;
    }
    try {
      final JsonNode doc = jsonMapper.readTree(metadata);
      final JsonNode items = doc == null ? null : doc.get("items");
      return items != null && items.isArray() ? items : null;
    } catch (final RuntimeException ex) {
      return null;
    }
  }

  private String toJson(final JsonNode value) {
    return value == null ? null : jsonMapper.writeValueAsString(value);
  }
}
