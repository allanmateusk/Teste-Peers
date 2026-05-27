package com.novashop.analysis.impl;

import com.novashop.analysis.contract.IAcquisitionChannelAnalyzer;
import com.novashop.dataset.NovaShopDataset;
import com.novashop.domain.Cliente;
import com.novashop.domain.Pedido;
import com.novashop.web.dto.AnalysisReportDto;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AcquisitionChannelAnalyzer implements IAcquisitionChannelAnalyzer {

  private static final String STATUS_CANCELADO = "cancelado";
  private static final String UNKNOWN_CANAL = "UNKNOWN";

  @Override
  public List<AnalysisReportDto.CanalAquisicaoDto> analyze(NovaShopDataset dataset) {
    Map<String, Long> totalPorCanal = new HashMap<>();
    Map<String, Long> cancelPorCanal = new HashMap<>();
    Map<String, List<Double>> valoresPorCanal = new HashMap<>();

    for (Pedido p : dataset.pedidos()) {
      Cliente c = dataset.clientesPorId().get(p.clienteId());
      if (c == null) {
        continue;
      }
      String canal = c.canalAquisicao();
      if (canal == null || canal.isBlank()) {
        canal = UNKNOWN_CANAL;
      }
      totalPorCanal.merge(canal, 1L, Long::sum);
      if (STATUS_CANCELADO.equalsIgnoreCase(p.status())) {
        cancelPorCanal.merge(canal, 1L, Long::sum);
      }
      valoresPorCanal.computeIfAbsent(canal, k -> new ArrayList<>()).add(p.valorTotal());
    }

    List<AnalysisReportDto.CanalAquisicaoDto> rows = new ArrayList<>();
    for (String canal : totalPorCanal.keySet()) {
      long tot = totalPorCanal.get(canal);
      long canc = cancelPorCanal.getOrDefault(canal, 0L);
      double taxa = tot == 0 ? 0 : 100.0 * canc / tot;
      List<Double> vals = valoresPorCanal.get(canal);
      double media =
          vals == null || vals.isEmpty()
              ? 0
              : vals.stream().mapToDouble(Double::doubleValue).average().orElse(0);
      rows.add(new AnalysisReportDto.CanalAquisicaoDto(canal, tot, canc, taxa, media));
    }
    rows.sort((a, b) -> Double.compare(b.taxaCancelamentoPercent(), a.taxaCancelamentoPercent()));
    return rows;
  }
}
