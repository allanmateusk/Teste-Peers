package com.novashop.web.dto;

import java.util.List;
import java.util.Map;

public record AnalysisReportDto(
    List<StatusCountDto> pedidosPorStatus,
    List<TopProdutoDto> top10Produtos,
    SegmentoTicketDto ticketMedioPorSegmento,
    List<MesVolumeDto> volumeMensal2023e2024,
    List<CanalAquisicaoDto> metricasPorCanalAquisicao,
    DataQualityReportDto qualidadeDados,
    InsightsAvaliacoesDto insightsAvaliacoes,
    InsightsTicketsDto insightsTicketsSuporte,
    List<CanalVendaDto> metricasPorCanalVenda,
    ReconciliacaoValorDto reconciliacaoValorPedidos) {
  public record StatusCountDto(String status, long quantidade, double percentual) {}

  public record TopProdutoDto(
      long produtoId, String nomeProduto, long quantidadeItens, double receitaAlocada) {}

  public record SegmentoTicketDto(
      double ticketMedioB2c,
      double ticketMedioB2b,
      int amostrasB2c,
      int amostrasB2b,
      Double pValueWelchTtest,
      boolean diferencaEstatisticamenteRelevante) {}

  public record MesVolumeDto(int ano, int mes, long quantidadePedidos) {}

  public record CanalAquisicaoDto(
      String canalAquisicao,
      long pedidosTotal,
      long pedidosCancelados,
      double taxaCancelamentoPercent,
      double valorMedioCompra) {}

  public record DataQualityReportDto(
      List<String> resumoTratamentos,
      Map<String, Long> contagemNulosPorCampo,
      List<String> alertasValoresForaDoPadrao) {}

  public record DistribuicaoNotaDto(int nota, long quantidade) {}

  public record InsightsAvaliacoesDto(
      double notaMedia, List<DistribuicaoNotaDto> distribuicaoNotas, long totalAvaliacoes) {}

  public record CategoriaTicketDto(String categoria, long quantidade) {}

  public record StatusTicketDto(String status, long quantidade) {}

  public record InsightsTicketsDto(
      List<CategoriaTicketDto> porCategoria, List<StatusTicketDto> porStatus, long totalTickets) {}

  public record CanalVendaDto(
      String canalVenda,
      long pedidosTotal,
      long pedidosCancelados,
      double taxaCancelamentoPercent,
      double valorMedioCompra) {}

  public record ReconciliacaoValorDto(
      long pedidosComLinhas,
      long pedidosComDivergenciaAcimaLimiar,
      double limiarDivergenciaPercentual,
      double mediaDivergenciaPercentual,
      List<String> exemplos) {}
}
