package com.novashop.analysis.impl;

import static org.assertj.core.api.Assertions.assertThat;

import com.novashop.testsupport.DatasetFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OrderReconciliationAnalyzerTest {

  private final OrderReconciliationAnalyzer analyzer = new OrderReconciliationAnalyzer();

  @Test
  @DisplayName("detecta pedidos cuja soma de pesos diverge forte do valor_total")
  void divergenciaAcimaDoLimiar() {
    var dto = analyzer.analyze(DatasetFixtures.reconciliacaoComAltaDivergencia());
    assertThat(dto.pedidosComLinhas()).isEqualTo(2);
    assertThat(dto.pedidosComDivergenciaAcimaLimiar()).isEqualTo(1);
    assertThat(dto.limiarDivergenciaPercentual()).isEqualTo(10.0);
    assertThat(dto.exemplos()).isNotEmpty();
    assertThat(dto.exemplos().get(0)).contains("Pedido 2");
  }
}
