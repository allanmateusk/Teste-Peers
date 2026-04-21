package com.novashop.analysis.impl;

import com.novashop.analysis.contract.ITicketsInsightAnalyzer;
import com.novashop.dataset.NovaShopDataset;
import com.novashop.domain.TicketSuporte;
import com.novashop.web.dto.AnalysisReportDto;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class TicketsInsightAnalyzer implements ITicketsInsightAnalyzer {

  @Override
  public AnalysisReportDto.InsightsTicketsDto analyze(NovaShopDataset dataset) {
    List<TicketSuporte> list = dataset.ticketsSuporte();
    if (list.isEmpty()) {
      return new AnalysisReportDto.InsightsTicketsDto(List.of(), List.of(), 0);
    }
    Map<String, Long> cat = new HashMap<>();
    Map<String, Long> st = new HashMap<>();
    for (TicketSuporte t : list) {
      cat.merge(t.categoriaProblema(), 1L, Long::sum);
      st.merge(t.status(), 1L, Long::sum);
    }
    List<AnalysisReportDto.CategoriaTicketDto> cats = new ArrayList<>();
    for (Map.Entry<String, Long> e : cat.entrySet()) {
      cats.add(new AnalysisReportDto.CategoriaTicketDto(e.getKey(), e.getValue()));
    }
    cats.sort(
        Comparator.comparingLong(AnalysisReportDto.CategoriaTicketDto::quantidade).reversed());
    List<AnalysisReportDto.StatusTicketDto> sts = new ArrayList<>();
    for (Map.Entry<String, Long> e : st.entrySet()) {
      sts.add(new AnalysisReportDto.StatusTicketDto(e.getKey(), e.getValue()));
    }
    sts.sort(Comparator.comparingLong(AnalysisReportDto.StatusTicketDto::quantidade).reversed());
    return new AnalysisReportDto.InsightsTicketsDto(cats, sts, list.size());
  }
}
