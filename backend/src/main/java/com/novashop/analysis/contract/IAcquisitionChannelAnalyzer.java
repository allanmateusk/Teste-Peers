package com.novashop.analysis.contract;

import com.novashop.dataset.NovaShopDataset;
import com.novashop.web.dto.AnalysisReportDto;
import java.util.List;

public interface IAcquisitionChannelAnalyzer {

  List<AnalysisReportDto.CanalAquisicaoDto> analyze(NovaShopDataset dataset);
}
