package com.novashop.analysis.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.novashop.dataset.NovaShopDataset;
import com.novashop.domain.Cliente;
import com.novashop.domain.ItemPedido;
import com.novashop.domain.Pedido;
import com.novashop.domain.Produto;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ReceitaAlocadaPorLinhaTest {

  @Test
  @DisplayName("rateio proporcional ao peso: soma das receitas por item = valor_total do pedido")
  void rateioFechaValorTotal() {
    List<Pedido> pedidos =
        List.of(new Pedido(1L, 1L, LocalDate.of(2024, 1, 1), "entregue", 300.0, "site", "não"));
    Cliente c = new Cliente(1L, "a", "a@a", "x", "SP", LocalDate.of(2023, 1, 1), "B2C", "orgânico");
    List<ItemPedido> itens =
        List.of(
            new ItemPedido(10L, 1L, 100L, 1, 100.0, 0.0),
            new ItemPedido(11L, 1L, 100L, 1, 200.0, 0.0));
    Produto pr = new Produto(100L, "P", "c", "s", 1.0, 1.0, "f");
    NovaShopDataset ds =
        new NovaShopDataset(pedidos, Map.of(1L, c), itens, Map.of(100L, pr), List.of(), List.of());
    var map = ReceitaAlocadaPorLinha.receitaPorItemId(ds);
    assertThat(map.get(10L) + map.get(11L)).isCloseTo(300.0, within(1e-9));
    assertThat(map.get(10L)).isCloseTo(100.0, within(1e-9));
    assertThat(map.get(11L)).isCloseTo(200.0, within(1e-9));
  }

  @Test
  @DisplayName("pesoLinha aplica teto de desconto em 100%")
  void descontoLimitado() {
    var item = new ItemPedido(1L, 1L, 1L, 1, 100.0, 1.5);
    assertThat(ReceitaAlocadaPorLinha.pesoLinha(item)).isEqualTo(0.0);
  }
}
