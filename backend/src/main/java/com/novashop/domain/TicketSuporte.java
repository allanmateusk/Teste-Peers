package com.novashop.domain;

import java.time.LocalDate;

public record TicketSuporte(
    long id,
    long pedidoId,
    long clienteId,
    String categoriaProblema,
    LocalDate dataAbertura,
    LocalDate dataResolucao,
    String status) {}
