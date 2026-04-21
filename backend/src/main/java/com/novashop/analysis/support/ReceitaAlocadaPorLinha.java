package com.novashop.analysis.support;

import com.novashop.dataset.NovaShopDataset;
import com.novashop.domain.ItemPedido;
import com.novashop.domain.Pedido;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Calcula receita alocada por linha de item para compatibilizar com {@link Pedido#valorTotal()}
 * (SRP). Fórmula: peso_linha = q × preço × (1 − desconto); receita_linha = valor_total_pedido ×
 * peso / Σpesos.
 */
public final class ReceitaAlocadaPorLinha {

  private ReceitaAlocadaPorLinha() {}

  public static Map<Long, Double> receitaPorItemId(NovaShopDataset dataset) {
    Map<Long, Pedido> pedidoPorId =
        dataset.pedidos().stream().collect(Collectors.toMap(Pedido::id, p -> p));
    Map<Long, List<ItemPedido>> itensPorPedido =
        dataset.itensPedido().stream().collect(Collectors.groupingBy(ItemPedido::pedidoId));

    Map<Long, Double> receitaPorItem = new HashMap<>();
    for (Map.Entry<Long, List<ItemPedido>> e : itensPorPedido.entrySet()) {
      Pedido pedido = pedidoPorId.get(e.getKey());
      if (pedido == null) {
        continue;
      }
      double somaPesos = 0;
      for (ItemPedido it : e.getValue()) {
        somaPesos += pesoLinha(it);
      }
      if (somaPesos <= 0) {
        continue;
      }
      for (ItemPedido it : e.getValue()) {
        double share = pesoLinha(it) / somaPesos;
        receitaPorItem.put(it.id(), pedido.valorTotal() * share);
      }
    }
    return receitaPorItem;
  }

  /** Peso da linha para rateio: q × preço × (1 − desconto), com desconto limitado a [0,1]. */
  public static double pesoLinha(ItemPedido it) {
    double d = it.descontoAplicado();
    if (d < 0) {
      d = 0;
    }
    if (d > 1) {
      d = 1;
    }
    return it.quantidade() * it.precoPraticado() * (1 - d);
  }
}
