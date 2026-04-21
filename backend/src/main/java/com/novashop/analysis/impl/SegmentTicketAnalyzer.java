package com.novashop.analysis.impl;

import com.novashop.analysis.contract.ISegmentTicketAnalyzer;
import com.novashop.analysis.stats.WelchTTestUtil;
import com.novashop.dataset.NovaShopDataset;
import com.novashop.domain.Cliente;
import com.novashop.domain.Pedido;
import com.novashop.web.dto.AnalysisReportDto;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SegmentTicketAnalyzer implements ISegmentTicketAnalyzer {

  private static final double ALPHA = 0.05;

  @Override
  public AnalysisReportDto.SegmentoTicketDto analyze(NovaShopDataset dataset) {
    List<Double> b2c = new ArrayList<>();
    List<Double> b2b = new ArrayList<>();
    for (Pedido p : dataset.pedidos()) {
      Cliente c = dataset.clientesPorId().get(p.clienteId());
      if (c == null) {
        continue;
      }
      String seg = c.segmento();
      if ("B2C".equalsIgnoreCase(seg)) {
        b2c.add(p.valorTotal());
      } else if ("B2B".equalsIgnoreCase(seg)) {
        b2b.add(p.valorTotal());
      }
    }
    double mB2c = media(b2c);
    double mB2b = media(b2b);
    Double pVal =
        WelchTTestUtil.pValueTwoSided(
            b2c.stream().mapToDouble(Double::doubleValue).toArray(),
            b2b.stream().mapToDouble(Double::doubleValue).toArray());
    boolean relevante = pVal != null && pVal < ALPHA;
    return new AnalysisReportDto.SegmentoTicketDto(
        mB2c, mB2b, b2c.size(), b2b.size(), pVal, relevante);
  }

  private static double media(List<Double> xs) {
    if (xs.isEmpty()) {
      return 0;
    }
    return xs.stream().mapToDouble(Double::doubleValue).average().orElse(0);
  }
}
