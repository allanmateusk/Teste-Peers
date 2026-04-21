package com.novashop.analysis.impl;

import com.novashop.analysis.contract.IDataQualityAnalyzer;
import com.novashop.analysis.support.ReceitaAlocadaPorLinha;
import com.novashop.dataset.NovaShopDataset;
import com.novashop.domain.Cliente;
import com.novashop.domain.ItemPedido;
import com.novashop.domain.Pedido;
import com.novashop.web.dto.AnalysisReportDto;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class DataQualityAnalyzer implements IDataQualityAnalyzer {

  @Override
  public AnalysisReportDto.DataQualityReportDto analyze(NovaShopDataset dataset) {
    List<String> tratamentos = new ArrayList<>();
    Map<String, Long> nulos = new HashMap<>();
    List<String> alertas = new ArrayList<>();

    Set<Long> idsClientes = new HashSet<>(dataset.clientesPorId().keySet());
    long pedidosSemCliente =
        dataset.pedidos().stream().filter(p -> !idsClientes.contains(p.clienteId())).count();
    if (pedidosSemCliente > 0) {
      alertas.add("Pedidos com cliente_id inexistente em clientes: " + pedidosSemCliente);
    }

    long pedidosValorTotalVazioOuZero =
        dataset.pedidos().stream().filter(p -> p.valorTotal() <= 0).count();
    if (pedidosValorTotalVazioOuZero > 0) {
      tratamentos.add(
          "valor_total ausente ou zero em pedidos.csv tratado como 0.0 no carregamento; ocorrências: "
              + pedidosValorTotalVazioOuZero);
    }

    Set<Long> idsPedidos = new HashSet<>();
    for (Pedido p : dataset.pedidos()) {
      idsPedidos.add(p.id());
    }
    long itensOrfaos =
        dataset.itensPedido().stream().filter(i -> !idsPedidos.contains(i.pedidoId())).count();
    if (itensOrfaos > 0) {
      alertas.add("Linhas de item com pedido_id inexistente: " + itensOrfaos);
    }

    long produtoDesconhecido =
        dataset.itensPedido().stream()
            .filter(i -> !dataset.produtosPorId().containsKey(i.produtoId()))
            .count();
    if (produtoDesconhecido > 0) {
      alertas.add("Itens referenciando produto_id inexistente: " + produtoDesconhecido);
    }

    long descontoInvalido = 0;
    for (ItemPedido it : dataset.itensPedido()) {
      double d = it.descontoAplicado();
      if (d < 0 || d > 1) {
        descontoInvalido++;
      }
    }
    if (descontoInvalido > 0) {
      tratamentos.add(
          "Desconto fora de [0,1] em "
              + descontoInvalido
              + " linhas: limitado a 0–1 no cálculo de receita alocada.");
    }

    ReceitaAlocadaPorLinha.receitaPorItemId(dataset);
    long pedidosSemPeso = 0;
    Map<Long, List<ItemPedido>> porPedido = new HashMap<>();
    for (ItemPedido it : dataset.itensPedido()) {
      porPedido.computeIfAbsent(it.pedidoId(), k -> new ArrayList<>()).add(it);
    }
    for (Pedido p : dataset.pedidos()) {
      List<ItemPedido> its = porPedido.get(p.id());
      if (its == null || its.isEmpty()) {
        pedidosSemPeso++;
        continue;
      }
      double soma = 0;
      for (ItemPedido it : its) {
        double d = it.descontoAplicado();
        if (d < 0) {
          d = 0;
        }
        if (d > 1) {
          d = 1;
        }
        soma += it.quantidade() * it.precoPraticado() * (1 - d);
      }
      if (soma <= 0) {
        pedidosSemPeso++;
      }
    }
    if (pedidosSemPeso > 0) {
      alertas.add(
          "Pedidos sem itens ou com peso de alocação ≤ 0 (receita por produto pode ficar sub-atribuída): "
              + pedidosSemPeso);
    }

    for (Cliente c : dataset.clientesPorId().values()) {
      if (c.segmento() == null || c.segmento().isBlank()) {
        nulos.merge("cliente.segmento", 1L, Long::sum);
      }
      if (c.canalAquisicao() == null || c.canalAquisicao().isBlank()) {
        nulos.merge("cliente.canal_aquisicao", 1L, Long::sum);
      }
    }

    return new AnalysisReportDto.DataQualityReportDto(tratamentos, nulos, alertas);
  }
}
