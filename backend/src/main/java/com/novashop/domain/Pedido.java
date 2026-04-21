package com.novashop.domain;

import java.time.LocalDate;

public record Pedido(
    long id,
    long clienteId,
    LocalDate dataPedido,
    String status,
    double valorTotal,
    String canalVenda,
    String cupomDesconto) {}
