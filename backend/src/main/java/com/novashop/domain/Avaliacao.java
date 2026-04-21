package com.novashop.domain;

import java.time.LocalDate;

public record Avaliacao(
    long id,
    long pedidoId,
    long produtoId,
    long clienteId,
    int nota,
    String comentario,
    LocalDate dataAvaliacao) {}
