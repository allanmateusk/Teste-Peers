package com.novashop.analysis.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.novashop.testsupport.DatasetFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TicketsInsightAnalyzerTest {

  private final TicketsInsightAnalyzer analyzer = new TicketsInsightAnalyzer();

  @Test
  @DisplayName("agrupa por categoria e status")
  void categoriasEStatus() {
    var dto = analyzer.analyze(DatasetFixtures.comTickets());
    assertThat(dto.totalTickets()).isEqualTo(3);
    assertThat(dto.porCategoria())
        .extracting("categoria", "quantidade")
        .contains(tuple("troca", 2L), tuple("atraso", 1L));
    assertThat(dto.porStatus())
        .extracting("status", "quantidade")
        .contains(tuple("aberto", 2L), tuple("resolvido", 1L));
  }
}
