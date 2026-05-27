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
  private static final double DESCONTO_MIN = 0.0;
  private static final double DESCONTO_MAX = 1.0;
  private static final String CLIENTE_SEGMENTO_KEY = "cliente.segmento";
  private static final String CLIENTE_CANAL_KEY = "cliente.canal_aquisicao";
  private static final String DESCONTO_TRATAMENTO_FMT =
      "Desconto fora de [0,1] em %d linhas: limitado a 0–1 no cálculo de receita alocada.";
  private static final String PEDIDOS_SEM_PESO_ALERT =
      "Pedidos sem itens ou com peso de alocação ≤ 0 (receita por produto pode ficar sub-atribuída): ";

  @Override
  public AnalysisReportDto.DataQualityReportDto analyze(NovaShopDataset dataset) {
    List<String> tratamentos = new ArrayList<>();
    Map<String, Long> nulos = new HashMap<>();
    List<String> alertas = new ArrayList<>();

    long pedidosSemCliente = countPedidosSemCliente(dataset);
    if (pedidosSemCliente > 0) {
      alertas.add("Pedidos com cliente_id inexistente em clientes: " + pedidosSemCliente);
    }

    long pedidosValorTotalVazioOuZero = countPedidosValorTotalVazioOuZero(dataset);
    if (pedidosValorTotalVazioOuZero > 0) {
      tratamentos.add(
          "valor_total ausente ou zero em pedidos.csv tratado como 0.0 no carregamento; ocorrências: "
              + pedidosValorTotalVazioOuZero);
    }

    long itensOrfaos = countItensOrfaos(dataset);
    if (itensOrfaos > 0) {
      alertas.add("Linhas de item com pedido_id inexistente: " + itensOrfaos);
    }

    long produtoDesconhecido = countProdutoDesconhecido(dataset);
    if (produtoDesconhecido > 0) {
      alertas.add("Itens referenciando produto_id inexistente: " + produtoDesconhecido);
    }

    long descontoInvalido = countDescontoInvalido(dataset);
    if (descontoInvalido > 0) {
      tratamentos.add(String.format(DESCONTO_TRATAMENTO_FMT, descontoInvalido));
    }

    long pedidosSemPeso = contarPedidosSemPeso(dataset);
    if (pedidosSemPeso > 0) {
      alertas.add(PEDIDOS_SEM_PESO_ALERT + pedidosSemPeso);
    }

    coletarCamposNulosClientes(dataset, nulos);

    return new AnalysisReportDto.DataQualityReportDto(tratamentos, nulos, alertas);
  }

  private long countPedidosSemCliente(NovaShopDataset dataset) {
    Set<Long> idsClientes = new HashSet<>(dataset.clientesPorId().keySet());
    return dataset.pedidos().stream().filter(p -> !idsClientes.contains(p.clienteId())).count();
  }

  private long countPedidosValorTotalVazioOuZero(NovaShopDataset dataset) {
    return dataset.pedidos().stream().filter(p -> p.valorTotal() <= 0).count();
  }

  private long countItensOrfaos(NovaShopDataset dataset) {
    Set<Long> idsPedidos = new HashSet<>();
    for (Pedido p : dataset.pedidos()) {
      idsPedidos.add(p.id());
    }
    return dataset.itensPedido().stream().filter(i -> !idsPedidos.contains(i.pedidoId())).count();
  }

  private long countProdutoDesconhecido(NovaShopDataset dataset) {
    return dataset.itensPedido().stream()
        .filter(i -> !dataset.produtosPorId().containsKey(i.produtoId()))
        .count();
  }

  private long countDescontoInvalido(NovaShopDataset dataset) {
    long descontoInvalido = 0;
    for (ItemPedido it : dataset.itensPedido()) {
      double d = it.descontoAplicado();
      if (d < DESCONTO_MIN || d > DESCONTO_MAX) {
        descontoInvalido++;
      }
    }
    return descontoInvalido;
  }

  private long contarPedidosSemPeso(NovaShopDataset dataset) {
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
        if (d < DESCONTO_MIN) {
          d = DESCONTO_MIN;
        }
        if (d > DESCONTO_MAX) {
          d = DESCONTO_MAX;
        }
        soma += it.quantidade() * it.precoPraticado() * (1 - d);
      }
      if (soma <= 0) {
        pedidosSemPeso++;
      }
    }
    return pedidosSemPeso;
  }

  private void coletarCamposNulosClientes(NovaShopDataset dataset, Map<String, Long> nulos) {
    for (Cliente c : dataset.clientesPorId().values()) {
      if (c.segmento() == null || c.segmento().isBlank()) {
        nulos.merge(CLIENTE_SEGMENTO_KEY, 1L, Long::sum);
      }
      if (c.canalAquisicao() == null || c.canalAquisicao().isBlank()) {
        nulos.merge(CLIENTE_CANAL_KEY, 1L, Long::sum);
      }
    }
  }
}
