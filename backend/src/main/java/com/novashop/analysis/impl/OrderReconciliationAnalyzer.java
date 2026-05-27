package com.novashop.analysis.impl;

import com.novashop.analysis.contract.IOrderReconciliationAnalyzer;
import com.novashop.analysis.support.ReceitaAlocadaPorLinha;
import com.novashop.dataset.NovaShopDataset;
import com.novashop.domain.ItemPedido;
import com.novashop.domain.Pedido;
import com.novashop.web.dto.AnalysisReportDto;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class OrderReconciliationAnalyzer implements IOrderReconciliationAnalyzer {

  private static final double LIMIAR_PERCENT = 10.0;
  private static final int TOP_EXAMPLES = 5;

  @Override
  public AnalysisReportDto.ReconciliacaoValorDto analyze(NovaShopDataset dataset) {
    Map<Long, Pedido> pedidoPorId =
        dataset.pedidos().stream().collect(Collectors.toMap(Pedido::id, p -> p));
    Map<Long, List<ItemPedido>> itensPorPedido =
        dataset.itensPedido().stream().collect(Collectors.groupingBy(ItemPedido::pedidoId));

    List<Divergencia> divergencias = new ArrayList<>();
    double somaPercent = 0;
    int comPeso = 0;

    for (Map.Entry<Long, List<ItemPedido>> e : itensPorPedido.entrySet()) {
      Pedido pedido = pedidoPorId.get(e.getKey());
      if (pedido == null) {
        continue;
      }
      double rawSum = 0;
      for (ItemPedido it : e.getValue()) {
        rawSum += ReceitaAlocadaPorLinha.pesoLinha(it);
      }
      if (rawSum <= 0) {
        continue;
      }
      comPeso++;
      double vt = pedido.valorTotal();
      double divPct = 100.0 * Math.abs(vt - rawSum) / rawSum;
      somaPercent += divPct;
      divergencias.add(new Divergencia(pedido.id(), divPct, vt, rawSum));
    }

    long acima = divergencias.stream().filter(d -> d.divPct > LIMIAR_PERCENT).count();
    double media = comPeso > 0 ? somaPercent / comPeso : 0;

    divergencias.sort(Comparator.comparingDouble((Divergencia d) -> d.divPct).reversed());
    List<String> exemplos = buildExemplos(divergencias);

    return new AnalysisReportDto.ReconciliacaoValorDto(
        comPeso, acima, LIMIAR_PERCENT, media, exemplos);
  }

  private record Divergencia(long pedidoId, double divPct, double valorTotal, double rawSum) {}

  private List<String> buildExemplos(List<Divergencia> divergencias) {
    List<String> exemplos = new ArrayList<>();
    for (int i = 0; i < Math.min(TOP_EXAMPLES, divergencias.size()); i++) {
      Divergencia d = divergencias.get(i);
      exemplos.add(
          String.format(
              "Pedido %d: divergência %.2f%% (valor_total=%.2f, soma_pesos_linhas=%.2f)",
              d.pedidoId(), d.divPct, d.valorTotal(), d.rawSum));
    }
    return exemplos;
  }
}
