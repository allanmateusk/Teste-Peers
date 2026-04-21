package com.novashop.analysis.impl;

import static org.assertj.core.api.Assertions.assertThat;

import com.novashop.testsupport.DatasetFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CanalVendaAnalyzerTest {

  private final CanalVendaAnalyzer analyzer = new CanalVendaAnalyzer();

  @Test
  @DisplayName("taxa de cancelamento por canal de venda do pedido")
  void metricasPorCanalVenda() {
    var rows = analyzer.analyze(DatasetFixtures.canaisVendaSiteEApp());
    var site = rows.stream().filter(r -> "site".equals(r.canalVenda())).findFirst().orElseThrow();
    var app = rows.stream().filter(r -> "app".equals(r.canalVenda())).findFirst().orElseThrow();
    assertThat(site.pedidosTotal()).isEqualTo(2);
    assertThat(site.pedidosCancelados()).isEqualTo(1);
    assertThat(site.taxaCancelamentoPercent()).isEqualTo(50.0);
    assertThat(app.taxaCancelamentoPercent()).isEqualTo(0.0);
    assertThat(app.valorMedioCompra()).isEqualTo(200.0);
  }
}
