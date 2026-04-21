package com.novashop.analysis.impl;

import com.novashop.analysis.contract.ICanalVendaAnalyzer;
import com.novashop.dataset.NovaShopDataset;
import com.novashop.domain.Pedido;
import com.novashop.web.dto.AnalysisReportDto;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class CanalVendaAnalyzer implements ICanalVendaAnalyzer {

  @Override
  public List<AnalysisReportDto.CanalVendaDto> analyze(NovaShopDataset dataset) {
    Map<String, Long> totalPorCanal = new HashMap<>();
    Map<String, Long> cancelPorCanal = new HashMap<>();
    Map<String, List<Double>> valoresPorCanal = new HashMap<>();

    for (Pedido p : dataset.pedidos()) {
      String canal = p.canalVenda();
      totalPorCanal.merge(canal, 1L, Long::sum);
      if ("cancelado".equalsIgnoreCase(p.status())) {
        cancelPorCanal.merge(canal, 1L, Long::sum);
      }
      valoresPorCanal.computeIfAbsent(canal, k -> new ArrayList<>()).add(p.valorTotal());
    }

    List<AnalysisReportDto.CanalVendaDto> rows = new ArrayList<>();
    for (String canal : totalPorCanal.keySet()) {
      long tot = totalPorCanal.get(canal);
      long canc = cancelPorCanal.getOrDefault(canal, 0L);
      double taxa = tot == 0 ? 0 : 100.0 * canc / tot;
      List<Double> vals = valoresPorCanal.get(canal);
      double media =
          vals == null || vals.isEmpty()
              ? 0
              : vals.stream().mapToDouble(Double::doubleValue).average().orElse(0);
      rows.add(new AnalysisReportDto.CanalVendaDto(canal, tot, canc, taxa, media));
    }
    rows.sort((a, b) -> Double.compare(b.taxaCancelamentoPercent(), a.taxaCancelamentoPercent()));
    return rows;
  }
}
