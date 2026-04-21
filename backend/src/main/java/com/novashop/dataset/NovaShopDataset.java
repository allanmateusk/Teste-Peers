package com.novashop.dataset;

import com.novashop.domain.Avaliacao;
import com.novashop.domain.Cliente;
import com.novashop.domain.ItemPedido;
import com.novashop.domain.Pedido;
import com.novashop.domain.Produto;
import com.novashop.domain.TicketSuporte;
import java.util.List;
import java.util.Map;

/**
 * Snapshot imutável dos dados carregados — entrada única para os analisadores (contexto de
 * análise).
 */
public record NovaShopDataset(
    List<Pedido> pedidos,
    Map<Long, Cliente> clientesPorId,
    List<ItemPedido> itensPedido,
    Map<Long, Produto> produtosPorId,
    List<Avaliacao> avaliacoes,
    List<TicketSuporte> ticketsSuporte) {}
