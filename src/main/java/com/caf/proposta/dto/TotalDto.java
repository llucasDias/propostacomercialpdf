package com.caf.proposta.dto;

/**
 * DTO responsável por agrupar os totais financeiros da proposta.
 *
 * Centraliza valores calculados para:
 * - evitar recalcular em múltiplos pontos
 * - facilitar manutenção e exibição
 */


public record TotalDto(
        double totalProdutos,
        double totalIpi,
        double totalIcms,
        double totalImpostos,
        double totalGeral)
{}
