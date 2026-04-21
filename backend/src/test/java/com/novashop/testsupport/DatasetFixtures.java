package com.novashop.testsupport;

import com.novashop.dataset.NovaShopDataset;
import com.novashop.domain.Avaliacao;
import com.novashop.domain.Cliente;
import com.novashop.domain.ItemPedido;
import com.novashop.domain.Pedido;
import com.novashop.domain.Produto;
import com.novashop.domain.TicketSuporte;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class DatasetFixtures {

  private DatasetFixtures() {}

  public static NovaShopDataset vazioSemPedidos() {
    return new NovaShopDataset(List.of(), Map.of(), List.of(), Map.of(), List.of(), List.of());
  }

  public static NovaShopDataset doisPedidosUmClienteB2c() {
    List<Pedido> pedidos =
        List.of(
            new Pedido(1L, 100L, LocalDate.of(2024, 6, 1), "entregue", 200.0, "site", "não"),
            new Pedido(2L, 100L, LocalDate.of(2024, 6, 2), "cancelado", 50.0, "app", "não"));
    Cliente c =
        new Cliente(
            100L, "Nome", "e@test", "Cidade", "SP", LocalDate.of(2023, 1, 1), "B2C", "orgânico");
    Map<Long, Cliente> clientes = Map.of(100L, c);
    List<ItemPedido> itens = List.of(new ItemPedido(1L, 1L, 1L, 2, 100.0, 0.0));
    Produto p = new Produto(1L, "Prod A", "Cat", "Sub", 100.0, 50.0, "Forn");
    Map<Long, Produto> produtos = Map.of(1L, p);
    return new NovaShopDataset(pedidos, clientes, itens, produtos, List.of(), List.of());
  }

  public static NovaShopDataset segmentosB2cB2b() {
    Cliente b2c =
        new Cliente(1L, "a", "a@a", "x", "SP", LocalDate.of(2023, 1, 1), "B2C", "orgânico");
    Cliente b2b =
        new Cliente(2L, "b", "b@b", "y", "RJ", LocalDate.of(2023, 1, 1), "B2B", "orgânico");
    Map<Long, Cliente> map = new HashMap<>();
    map.put(1L, b2c);
    map.put(2L, b2b);
    List<Pedido> pedidos =
        List.of(
            new Pedido(10L, 1L, LocalDate.of(2024, 1, 1), "entregue", 100.0, "site", "não"),
            new Pedido(11L, 1L, LocalDate.of(2024, 1, 2), "entregue", 100.0, "site", "não"),
            new Pedido(20L, 2L, LocalDate.of(2024, 1, 1), "entregue", 400.0, "site", "não"));
    return new NovaShopDataset(pedidos, map, List.of(), Map.of(), List.of(), List.of());
  }

  public static NovaShopDataset reconciliacaoComAltaDivergencia() {
    List<Pedido> pedidos =
        List.of(
            new Pedido(1L, 1L, LocalDate.of(2024, 1, 1), "entregue", 200.0, "site", "não"),
            new Pedido(2L, 1L, LocalDate.of(2024, 1, 2), "entregue", 100.0, "site", "não"));
    Cliente c = new Cliente(1L, "x", "x@x", "c", "SP", LocalDate.of(2023, 1, 1), "B2C", "orgânico");
    List<ItemPedido> itens =
        List.of(
            new ItemPedido(1L, 1L, 99L, 1, 200.0, 0.0), new ItemPedido(2L, 2L, 99L, 1, 50.0, 0.0));
    Produto pr = new Produto(99L, "P", "c", "s", 1.0, 1.0, "f");
    return new NovaShopDataset(
        pedidos, Map.of(1L, c), itens, Map.of(99L, pr), List.of(), List.of());
  }

  public static NovaShopDataset comAvaliacoes() {
    List<Avaliacao> av =
        List.of(
            new Avaliacao(1L, 1L, 1L, 1L, 5, "ok", LocalDate.of(2024, 1, 1)),
            new Avaliacao(2L, 1L, 1L, 1L, 4, "", LocalDate.of(2024, 1, 2)),
            new Avaliacao(3L, 2L, 1L, 1L, 1, "ruim", LocalDate.of(2024, 1, 3)));
    return new NovaShopDataset(List.of(), Map.of(), List.of(), Map.of(), av, List.of());
  }

  public static NovaShopDataset comTickets() {
    List<TicketSuporte> tk =
        List.of(
            new TicketSuporte(1L, 1L, 1L, "troca", LocalDate.of(2024, 1, 1), null, "aberto"),
            new TicketSuporte(
                2L,
                2L,
                1L,
                "troca",
                LocalDate.of(2024, 1, 2),
                LocalDate.of(2024, 1, 3),
                "resolvido"),
            new TicketSuporte(3L, 3L, 1L, "atraso", LocalDate.of(2024, 1, 1), null, "aberto"));
    return new NovaShopDataset(List.of(), Map.of(), List.of(), Map.of(), List.of(), tk);
  }

  public static NovaShopDataset canaisVendaSiteEApp() {
    Cliente c = new Cliente(1L, "x", "x@x", "c", "SP", LocalDate.of(2023, 1, 1), "B2C", "orgânico");
    List<Pedido> pedidos =
        List.of(
            new Pedido(1L, 1L, LocalDate.of(2024, 1, 1), "entregue", 100.0, "site", "não"),
            new Pedido(2L, 1L, LocalDate.of(2024, 1, 2), "cancelado", 50.0, "site", "não"),
            new Pedido(3L, 1L, LocalDate.of(2024, 1, 3), "entregue", 200.0, "app", "não"));
    return new NovaShopDataset(pedidos, Map.of(1L, c), List.of(), Map.of(), List.of(), List.of());
  }
}
