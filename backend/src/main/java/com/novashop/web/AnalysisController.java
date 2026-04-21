package com.novashop.web;

import com.novashop.analysis.facade.NovaShopAnalysisFacade;
import com.novashop.web.dto.AnalysisReportDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Análise", description = "Relatório consolidado da base NovaShop")
public class AnalysisController {

  private final NovaShopAnalysisFacade analysisFacade;

  public AnalysisController(NovaShopAnalysisFacade analysisFacade) {
    this.analysisFacade = analysisFacade;
  }

  @GetMapping("/analysis/report")
  @Operation(
      summary = "Relatório completo",
      description =
          "Retorna todas as métricas (status, produtos, segmentos, série mensal, canais, "
              + "qualidade, avaliações, tickets, canal de venda e reconciliação).")
  public AnalysisReportDto relatorio() {
    return analysisFacade.gerarRelatorioCompleto();
  }
}
