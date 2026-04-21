package com.novashop.analysis.contract;

import com.novashop.dataset.NovaShopDataset;
import com.novashop.web.dto.AnalysisReportDto;
import java.util.List;

public interface IOrderStatusAnalyzer {

  List<AnalysisReportDto.StatusCountDto> analyze(NovaShopDataset dataset);
}
