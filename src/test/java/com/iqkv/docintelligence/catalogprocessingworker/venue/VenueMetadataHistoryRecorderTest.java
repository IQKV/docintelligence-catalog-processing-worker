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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.util.UUID;

import com.iqkv.docintelligence.venue.VenueMetadataChange;
import com.iqkv.docintelligence.venue.VenueMetadataChangeMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
@DisplayName("VenueMetadataHistoryRecorder Unit Tests")
class VenueMetadataHistoryRecorderTest {

  private static final UUID VENUE_ID = UUID.fromString("00000000-0000-0000-0000-0000000000bb");
  private static final UUID AUTHOR_ID = UUID.fromString("00000000-0000-0000-0000-0000000000aa");

  @Mock
  private VenueMetadataChangeMapper mapper;
  @Captor
  private ArgumentCaptor<VenueMetadataChange> changeCaptor;

  private VenueMetadataHistoryRecorder recorder;

  @BeforeEach
  void setUp() {
    recorder = new VenueMetadataHistoryRecorder(mapper, JsonMapper.builder().build());
  }

  @Test
  @DisplayName("records one import row per metadata item with a null old value")
  void recordsOneRowPerItem() {
    recorder.recordImport(VENUE_ID,
        "{\"_schema_version\":1,\"items\":["
            + "{\"group\":\"profile\",\"field\":\"category\",\"value\":\"loft\"},"
            + "{\"group\":\"capacity\",\"field\":\"max_total\",\"value\":120}]}",
        AUTHOR_ID);

    verify(mapper, times(2)).insert(changeCaptor.capture());
    final var changes = changeCaptor.getAllValues();

    final VenueMetadataChange category = changes.get(0);
    assertThat(category.getId()).isNotNull();
    assertThat(category.getVenueId()).isEqualTo(VENUE_ID);
    assertThat(category.getFieldGroup()).isEqualTo("profile");
    assertThat(category.getFieldName()).isEqualTo("category");
    assertThat(category.getOldValue()).isNull();
    assertThat(category.getNewValue()).isEqualTo("\"loft\"");
    assertThat(category.getChangeSource()).isEqualTo(VenueMetadataChange.SOURCE_IMPORT);
    assertThat(category.getCreatedBy()).isEqualTo(AUTHOR_ID);

    final VenueMetadataChange capacity = changes.get(1);
    assertThat(capacity.getFieldGroup()).isEqualTo("capacity");
    assertThat(capacity.getFieldName()).isEqualTo("max_total");
    assertThat(capacity.getNewValue()).isEqualTo("120");
  }

  @Test
  @DisplayName("preserves the native JSON type of an array value")
  void recordsArrayValueAsJson() {
    recorder.recordImport(VENUE_ID,
        "{\"_schema_version\":1,\"items\":["
            + "{\"group\":\"profile\",\"field\":\"search_tags\",\"value\":[\"rooftop\",\"terrace\"]}]}",
        AUTHOR_ID);

    verify(mapper).insert(changeCaptor.capture());
    assertThat(changeCaptor.getValue().getNewValue()).isEqualTo("[\"rooftop\",\"terrace\"]");
  }

  @Test
  @DisplayName("records nothing for a skeleton document with no items")
  void recordsNothingForSkeleton() {
    recorder.recordImport(VENUE_ID, "{\"_schema_version\":1}", AUTHOR_ID);

    verify(mapper, never()).insert(any(VenueMetadataChange.class));
  }

  @Test
  @DisplayName("records nothing for a null or unparseable document")
  void recordsNothingForAbsentDocument() {
    recorder.recordImport(VENUE_ID, null, AUTHOR_ID);
    recorder.recordImport(VENUE_ID, "not json", AUTHOR_ID);

    verify(mapper, never()).insert(any(VenueMetadataChange.class));
  }

  @Test
  @DisplayName("records nothing for a null author")
  void recordsNothingForNullAuthor() {
    recorder.recordImport(VENUE_ID,
        "{\"_schema_version\":1,\"items\":[{\"group\":\"profile\",\"field\":\"category\",\"value\":\"loft\"}]}",
        null);

    verify(mapper, never()).insert(any(VenueMetadataChange.class));
  }
}
