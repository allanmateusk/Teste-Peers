package com.novashop.analysis.facade;

import com.novashop.analysis.contract.IAcquisitionChannelAnalyzer;
import com.novashop.analysis.contract.IAvaliacoesInsightAnalyzer;
import com.novashop.analysis.contract.ICanalVendaAnalyzer;
import com.novashop.analysis.contract.IDataQualityAnalyzer;
import com.novashop.analysis.contract.IMonthlyOrderVolumeAnalyzer;
import com.novashop.analysis.contract.IOrderReconciliationAnalyzer;
import com.novashop.analysis.contract.IOrderStatusAnalyzer;
import com.novashop.analysis.contract.IProductRankingAnalyzer;
import com.novashop.analysis.contract.ISegmentTicketAnalyzer;
import com.novashop.analysis.contract.ITicketsInsightAnalyzer;
import com.novashop.dataset.INovaShopDatasetSource;
import com.novashop.web.dto.AnalysisReportDto;
import org.springframework.stereotype.Service;

/**
 * Facade: expõe um único ponto de entrada ({@link #gerarRelatorioCompleto()}) para o subsistema de
 * análise, escondendo a composição dos analisadores (GoF Facade + DIP via interfaces).
 */
@Service
public class NovaShopAnalysisFacade {

  private final INovaShopDatasetSource datasetSource;
  private final IOrderStatusAnalyzer orderStatusAnalyzer;
  private final IProductRankingAnalyzer productRankingAnalyzer;
  private final ISegmentTicketAnalyzer segmentTicketAnalyzer;
  private final IMonthlyOrderVolumeAnalyzer monthlyOrderVolumeAnalyzer;
  private final IAcquisitionChannelAnalyzer acquisitionChannelAnalyzer;
  private final IDataQualityAnalyzer dataQualityAnalyzer;
  private final IAvaliacoesInsightAnalyzer avaliacoesInsightAnalyzer;
  private final ITicketsInsightAnalyzer ticketsInsightAnalyzer;
  private final ICanalVendaAnalyzer canalVendaAnalyzer;
  private final IOrderReconciliationAnalyzer orderReconciliationAnalyzer;

  public NovaShopAnalysisFacade(
      INovaShopDatasetSource datasetSource,
      IOrderStatusAnalyzer orderStatusAnalyzer,
      IProductRankingAnalyzer productRankingAnalyzer,
      ISegmentTicketAnalyzer segmentTicketAnalyzer,
      IMonthlyOrderVolumeAnalyzer monthlyOrderVolumeAnalyzer,
      IAcquisitionChannelAnalyzer acquisitionChannelAnalyzer,
      IDataQualityAnalyzer dataQualityAnalyzer,
      IAvaliacoesInsightAnalyzer avaliacoesInsightAnalyzer,
      ITicketsInsightAnalyzer ticketsInsightAnalyzer,
      ICanalVendaAnalyzer canalVendaAnalyzer,
      IOrderReconciliationAnalyzer orderReconciliationAnalyzer) {
    this.datasetSource = datasetSource;
    this.orderStatusAnalyzer = orderStatusAnalyzer;
    this.productRankingAnalyzer = productRankingAnalyzer;
    this.segmentTicketAnalyzer = segmentTicketAnalyzer;
    this.monthlyOrderVolumeAnalyzer = monthlyOrderVolumeAnalyzer;
    this.acquisitionChannelAnalyzer = acquisitionChannelAnalyzer;
    this.dataQualityAnalyzer = dataQualityAnalyzer;
    this.avaliacoesInsightAnalyzer = avaliacoesInsightAnalyzer;
    this.ticketsInsightAnalyzer = ticketsInsightAnalyzer;
    this.canalVendaAnalyzer = canalVendaAnalyzer;
    this.orderReconciliationAnalyzer = orderReconciliationAnalyzer;
  }

  public AnalysisReportDto gerarRelatorioCompleto() {
    var dataset = datasetSource.getDataset();
    return new AnalysisReportDto(
        orderStatusAnalyzer.analyze(dataset),
        productRankingAnalyzer.analyze(dataset),
        segmentTicketAnalyzer.analyze(dataset),
        monthlyOrderVolumeAnalyzer.analyze(dataset),
        acquisitionChannelAnalyzer.analyze(dataset),
        dataQualityAnalyzer.analyze(dataset),
        avaliacoesInsightAnalyzer.analyze(dataset),
        ticketsInsightAnalyzer.analyze(dataset),
        canalVendaAnalyzer.analyze(dataset),
        orderReconciliationAnalyzer.analyze(dataset));
  }
}
