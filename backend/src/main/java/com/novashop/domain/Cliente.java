package com.novashop.domain;

import java.time.LocalDate;

public record Cliente(
    long id,
    String nome,
    String email,
    String cidade,
    String estado,
    LocalDate dataCadastro,
    String segmento,
    String canalAquisicao) {}
