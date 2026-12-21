package com.iqkv.docintelligence.catalogprocessingworker.venue;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("VenueAssetUploadedListener Unit Tests")
class VenueAssetUploadedListenerTest {

  private static final String TENANT_KEY = "xk7f2b9a";

  @Mock
  private VenueAssetProcessingService processingService;

  private VenueAssetUploadedListener listener;

  @BeforeEach
  void setUp() {
    listener = new VenueAssetUploadedListener(processingService);
  }

  @Test
  @DisplayName("onVenueAssetUploaded delegates the tenant key and asset id to the processing service")
  void delegatesToProcessingService() {
    // Arrange
    final UUID assetId = UUID.randomUUID();

    // Act
    listener.onVenueAssetUploaded(Map.of("tenantKey", TENANT_KEY, "assetId", assetId.toString()));

    // Assert
    verify(processingService).process(TENANT_KEY, assetId);
  }

  @Test
  @DisplayName("onVenueAssetUploaded ignores an event without a tenant key")
  void ignoresEventWithoutTenantKey() {
    // Act
    listener.onVenueAssetUploaded(Map.of("assetId", UUID.randomUUID().toString()));

    // Assert
    verifyNoInteractions(processingService);
  }

  @Test
  @DisplayName("onVenueAssetUploaded ignores an event without an asset id")
  void ignoresEventWithoutAssetId() {
    // Act
    listener.onVenueAssetUploaded(Map.of("tenantKey", TENANT_KEY));

    // Assert
    verifyNoInteractions(processingService);
  }
}
