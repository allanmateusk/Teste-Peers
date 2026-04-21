package com.novashop.analysis.contract;

import com.novashop.dataset.NovaShopDataset;
import com.novashop.web.dto.AnalysisReportDto;

public interface IOrderReconciliationAnalyzer {

  AnalysisReportDto.ReconciliacaoValorDto analyze(NovaShopDataset dataset);
}
