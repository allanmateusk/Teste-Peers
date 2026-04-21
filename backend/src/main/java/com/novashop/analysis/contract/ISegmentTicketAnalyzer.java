package com.novashop.analysis.contract;

import com.novashop.dataset.NovaShopDataset;
import com.novashop.web.dto.AnalysisReportDto;

public interface ISegmentTicketAnalyzer {

  AnalysisReportDto.SegmentoTicketDto analyze(NovaShopDataset dataset);
}
