package com.novashop.analysis.impl;

import com.novashop.analysis.contract.IMonthlyOrderVolumeAnalyzer;
import com.novashop.dataset.NovaShopDataset;
import com.novashop.domain.Pedido;
import com.novashop.web.dto.AnalysisReportDto;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;

@Service
public class MonthlyOrderVolumeAnalyzer implements IMonthlyOrderVolumeAnalyzer {

  @Override
  public List<AnalysisReportDto.MesVolumeDto> analyze(NovaShopDataset dataset) {
    Map<String, Long> keyOrder = new TreeMap<>();
    for (Pedido p : dataset.pedidos()) {
      LocalDate d = p.dataPedido();
      int y = d.getYear();
      if (y != 2023 && y != 2024) {
        continue;
      }
      String k = y + "-" + String.format("%02d", d.getMonthValue());
      keyOrder.merge(k, 1L, Long::sum);
    }
    List<AnalysisReportDto.MesVolumeDto> out = new ArrayList<>();
    for (Map.Entry<String, Long> e : keyOrder.entrySet()) {
      String[] parts = e.getKey().split("-");
      out.add(
          new AnalysisReportDto.MesVolumeDto(
              Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), e.getValue()));
    }
    return out;
  }
}
