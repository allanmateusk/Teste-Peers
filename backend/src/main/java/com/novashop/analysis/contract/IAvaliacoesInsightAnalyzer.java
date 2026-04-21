package com.novashop.analysis.contract;

import com.novashop.dataset.NovaShopDataset;
import com.novashop.web.dto.AnalysisReportDto;

public interface IAvaliacoesInsightAnalyzer {

  AnalysisReportDto.InsightsAvaliacoesDto analyze(NovaShopDataset dataset);
}
