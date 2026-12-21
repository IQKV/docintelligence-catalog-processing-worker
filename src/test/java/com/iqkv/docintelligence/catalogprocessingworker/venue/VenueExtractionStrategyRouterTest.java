package com.iqkv.docintelligence.catalogprocessingworker.venue;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("VenueExtractionStrategyRouter Unit Tests")
class VenueExtractionStrategyRouterTest {

  @Mock
  private RichDocumentExtractionStrategy richDocument;

  @Mock
  private TabularDataExtractionStrategy tabularData;

  @Mock
  private NoInferenceStrategy noInference;

  private VenueExtractionStrategyRouter router;

  @BeforeEach
  void setUp() {
    router = new VenueExtractionStrategyRouter(richDocument, tabularData, noInference);
  }

  @Test
  @DisplayName("select returns the rich document strategy for its content-type")
  void selectsRichDocumentStrategy() {
    // Arrange
    when(richDocument.supports("application/pdf")).thenReturn(true);

    // Act & Assert
    assertThat(router.select("application/pdf")).isSameAs(richDocument);
  }

  @Test
  @DisplayName("select returns the tabular strategy when only it supports the content-type")
  void selectsTabularStrategy() {
    // Arrange
    when(tabularData.supports("text/csv")).thenReturn(true);

    // Act & Assert
    assertThat(router.select("text/csv")).isSameAs(tabularData);
  }

  @Test
  @DisplayName("select returns the catch-all strategy when no other strategy supports the type")
  void selectsCatchAllStrategy() {
    // Act & Assert
    assertThat(router.select("image/png")).isSameAs(noInference);
  }

  @Test
  @DisplayName("select returns the catch-all strategy for a null content-type")
  void selectsCatchAllStrategyForNull() {
    // Act & Assert
    assertThat(router.select(null)).isSameAs(noInference);
  }
}
