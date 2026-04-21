package com.novashop.analysis.stats;

import org.apache.commons.math3.distribution.TDistribution;
import org.apache.commons.math3.stat.StatUtils;

/**
 * Teste t de Welch (variâncias desiguais) — adequado para comparar ticket médio entre segmentos.
 */
public final class WelchTTestUtil {

  private WelchTTestUtil() {}

  /** p-valor bilateral. Retorna null se alguma amostra tiver menos de 2 observações. */
  public static Double pValueTwoSided(double[] sample1, double[] sample2) {
    if (sample1.length < 2 || sample2.length < 2) {
      return null;
    }
    double m1 = StatUtils.mean(sample1);
    double m2 = StatUtils.mean(sample2);
    double v1 = StatUtils.variance(sample1);
    double v2 = StatUtils.variance(sample2);
    int n1 = sample1.length;
    int n2 = sample2.length;
    double se = Math.sqrt(v1 / n1 + v2 / n2);
    if (se == 0) {
      return m1 == m2 ? 1.0 : 0.0;
    }
    double t = (m1 - m2) / se;
    double vn1 = v1 / n1;
    double vn2 = v2 / n2;
    double num = vn1 + vn2;
    double den = (vn1 * vn1) / (n1 - 1) + (vn2 * vn2) / (n2 - 1);
    double df = (num * num) / den;
    TDistribution dist = new TDistribution(df);
    return 2 * (1 - dist.cumulativeProbability(Math.abs(t)));
  }
}
