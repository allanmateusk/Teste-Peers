package com.novashop.analysis.impl;

import static org.assertj.core.api.Assertions.assertThat;

import com.novashop.testsupport.DatasetFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OrderStatusAnalyzerTest {

  private final OrderStatusAnalyzer analyzer = new OrderStatusAnalyzer();

  @Test
  @DisplayName("agrega quantidades e percentuais por status")
  void agregaPorStatus() {
    var rows = analyzer.analyze(DatasetFixtures.doisPedidosUmClienteB2c());
    assertThat(rows).hasSize(2);
    assertThat(rows.stream().mapToLong(r -> r.quantidade()).sum()).isEqualTo(2);
    assertThat(rows.stream().filter(r -> "entregue".equals(r.status())).findFirst())
        .isPresent()
        .get()
        .satisfies(
            r -> {
              assertThat(r.quantidade()).isEqualTo(1);
              assertThat(r.percentual()).isEqualTo(50.0);
            });
  }

  @Test
  @DisplayName("lista vazia quando não há pedidos")
  void semPedidos() {
    var rows = analyzer.analyze(DatasetFixtures.vazioSemPedidos());
    assertThat(rows).isEmpty();
  }
}
