package com.novashop.analysis.contract;

import com.novashop.dataset.NovaShopDataset;
import com.novashop.web.dto.AnalysisReportDto;
import java.util.List;

public interface ICanalVendaAnalyzer {

  List<AnalysisReportDto.CanalVendaDto> analyze(NovaShopDataset dataset);
}
