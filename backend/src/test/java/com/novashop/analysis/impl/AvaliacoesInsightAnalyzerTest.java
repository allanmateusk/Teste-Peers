package com.novashop.analysis.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.novashop.testsupport.DatasetFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AvaliacoesInsightAnalyzerTest {

  private final AvaliacoesInsightAnalyzer analyzer = new AvaliacoesInsightAnalyzer();

  @Test
  @DisplayName("média e distribuição por nota")
  void estatisticasAvaliacoes() {
    var dto = analyzer.analyze(DatasetFixtures.comAvaliacoes());
    assertThat(dto.totalAvaliacoes()).isEqualTo(3);
    assertThat(dto.notaMedia()).isEqualTo((5 + 4 + 1) / 3.0);
    assertThat(dto.distribuicaoNotas())
        .extracting("nota", "quantidade")
        .contains(tuple(5, 1L), tuple(4, 1L), tuple(1, 1L));
  }
}
