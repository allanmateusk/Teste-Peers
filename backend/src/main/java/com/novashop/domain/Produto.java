package com.novashop.domain;

public record Produto(
    long id,
    String nome,
    String categoria,
    String subcategoria,
    double precoUnitario,
    double custoUnitario,
    String fornecedor) {}
