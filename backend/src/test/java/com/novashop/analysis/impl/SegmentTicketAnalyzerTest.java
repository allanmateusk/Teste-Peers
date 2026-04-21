package com.novashop.analysis.impl;

import static org.assertj.core.api.Assertions.assertThat;

import com.novashop.testsupport.DatasetFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SegmentTicketAnalyzerTest {

  private final SegmentTicketAnalyzer analyzer = new SegmentTicketAnalyzer();

  @Test
  @DisplayName("calcula médias B2C e B2B")
  void mediasPorSegmento() {
    var dto = analyzer.analyze(DatasetFixtures.segmentosB2cB2b());
    assertThat(dto.ticketMedioB2c()).isEqualTo(100.0);
    assertThat(dto.ticketMedioB2b()).isEqualTo(400.0);
    assertThat(dto.amostrasB2c()).isEqualTo(2);
    assertThat(dto.amostrasB2b()).isEqualTo(1);
  }
}
