package com.novashop.analysis.stats;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class WelchTTestUtilTest {

  @Test
  @DisplayName("amostras com médias muito diferentes geram p-valor baixo")
  void diferencaClara() {
    double[] a = {100.0, 95.0, 105.0, 98.0};
    double[] b = {400.0, 410.0, 390.0, 405.0};
    Double p = WelchTTestUtil.pValueTwoSided(a, b);
    assertThat(p).isNotNull();
    assertThat(p).isLessThan(0.05);
  }

  @Test
  @DisplayName("amostras idênticas em média: p-valor alto (não rejeita igualdade)")
  void mediasSemelhantes() {
    double[] a = {100.0, 101.0, 99.0};
    double[] b = {100.0, 100.0, 100.0};
    Double p = WelchTTestUtil.pValueTwoSided(a, b);
    assertThat(p).isNotNull();
    assertThat(p).isGreaterThan(0.05);
  }

  @Test
  @DisplayName("retorna null se alguma amostra tem menos de 2 elementos")
  void amostraPequena() {
    assertThat(WelchTTestUtil.pValueTwoSided(new double[] {1}, new double[] {2, 3})).isNull();
  }
}
