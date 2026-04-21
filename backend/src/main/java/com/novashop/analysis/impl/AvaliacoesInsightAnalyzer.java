package com.novashop.analysis.impl;

import com.novashop.analysis.contract.IAvaliacoesInsightAnalyzer;
import com.novashop.dataset.NovaShopDataset;
import com.novashop.domain.Avaliacao;
import com.novashop.web.dto.AnalysisReportDto;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.stereotype.Service;

@Service
public class AvaliacoesInsightAnalyzer implements IAvaliacoesInsightAnalyzer {

  @Override
  public AnalysisReportDto.InsightsAvaliacoesDto analyze(NovaShopDataset dataset) {
    List<Avaliacao> list = dataset.avaliacoes();
    if (list.isEmpty()) {
      return new AnalysisReportDto.InsightsAvaliacoesDto(0, List.of(), 0);
    }
    double media = list.stream().mapToInt(Avaliacao::nota).average().orElse(0);
    Map<Integer, Long> porNota = new TreeMap<>();
    for (Avaliacao a : list) {
      int n = Math.min(5, Math.max(1, a.nota()));
      porNota.merge(n, 1L, Long::sum);
    }
    List<AnalysisReportDto.DistribuicaoNotaDto> dist = new ArrayList<>();
    for (Map.Entry<Integer, Long> e : porNota.entrySet()) {
      dist.add(new AnalysisReportDto.DistribuicaoNotaDto(e.getKey(), e.getValue()));
    }
    dist.sort(Comparator.comparingInt(AnalysisReportDto.DistribuicaoNotaDto::nota));
    return new AnalysisReportDto.InsightsAvaliacoesDto(media, dist, list.size());
  }
}
