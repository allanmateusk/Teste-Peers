package com.novashop.analysis.impl;

import com.novashop.analysis.contract.IOrderStatusAnalyzer;
import com.novashop.dataset.NovaShopDataset;
import com.novashop.web.dto.AnalysisReportDto;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class OrderStatusAnalyzer implements IOrderStatusAnalyzer {

  @Override
  public List<AnalysisReportDto.StatusCountDto> analyze(NovaShopDataset dataset) {
    Map<String, Long> counts = new LinkedHashMap<>();
    for (var p : dataset.pedidos()) {
      counts.merge(p.status(), 1L, Long::sum);
    }
    long total = dataset.pedidos().size();
    List<AnalysisReportDto.StatusCountDto> rows = new ArrayList<>();
    for (Map.Entry<String, Long> e : counts.entrySet()) {
      double pct = total == 0 ? 0 : 100.0 * e.getValue() / total;
      rows.add(new AnalysisReportDto.StatusCountDto(e.getKey(), e.getValue(), pct));
    }
    rows.sort((a, b) -> Long.compare(b.quantidade(), a.quantidade()));
    return rows;
  }
}
