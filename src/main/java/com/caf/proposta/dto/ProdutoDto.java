package com.caf.proposta.dto;

/**
 * DTO imutável que representa um item da proposta comercial.
 *
 * Uso de record:
 * - reduz boilerplate
 * - garante imutabilidade
 * - deixa explícito que o objeto é apenas transporte de dados
 */


public record ProdutoDto(
        String item,
        String descriProd,
        String ncm,
        double quantidade,
        String unidade,
        double precoUnit,
        double pesoUnit,
        double pesoTotal,
        double valorTotal,
        double percentualIpi,
        double valorIpi,
        double percentualIcms,
        double valorIcms
) {}


