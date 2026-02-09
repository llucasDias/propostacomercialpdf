package com.caf.proposta.dto;

/**
 * DTO imutável que concentra os dados principais da proposta comercial.
 *
 * Responsabilidade:
 * - transportar dados entre camadas (service → view / pdf)
 * - manter o domínio desacoplado de entidades de persistência
 */


public record PropostaDto(
        String numeroProposta,
        String dataEmissao,
        String observacao,
        String nomeCliente,
        String cnpjCliente,
        String enderecoCliente,
        String contatoCliente,
        String telefoneCliente,
        String emailCliente,
        String nomeVendedor,
        String emailVendedor,
        String condicaoPagamento,
        String diasFabricacao,
        String frete) {}
