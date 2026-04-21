package com.novashop.domain;

public record ItemPedido(
    long id,
    long pedidoId,
    long produtoId,
    int quantidade,
    double precoPraticado,
    double descontoAplicado) {}
