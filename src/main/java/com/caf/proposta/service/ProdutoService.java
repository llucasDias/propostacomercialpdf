package com.caf.proposta.service;


import com.caf.proposta.dto.ProdutoDto;
import com.caf.proposta.repository.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public ProdutoService ( ProdutoRepository produtoRepository ) {
        this.produtoRepository = produtoRepository;
    }


    /**
     * Processa os produtos vinculados a uma proposta.
     *
     * Responsabilidades:
     * - buscar dados no banco
     * - validar existência
     * - converter para DTO de domínio
     */

    public List<ProdutoDto> processarProduto(String numeroProposta) {

        List<Map<String, Object>> resultado = produtoRepository.buscarItens (numeroProposta);

        // Caso a proposta não possua itens,
        // o fluxo é interrompido explicitamente
        if (resultado == null || resultado.isEmpty()) {
            throw new RuntimeException("Proposta não encontrada: " + numeroProposta);
        }

        // Conversão funcional (stream):
        // Map -> ProdutoDto
        return resultado.stream()
                .map (this::montaProduto)
                .toList();

    }

    /**
     * Converte um registro bruto do banco
     * em um ProdutoDto tipado.
     *
     * Observação:
     * Campos numéricos vêm como Number e
     * são convertidos para double para evitar
     * problemas de driver JDBC.
     */


    private ProdutoDto montaProduto(Map<String, Object> map) {

        return new ProdutoDto (
                (String) map.get("ADZ_ITEM"),
                (String) map.get("ADZ_DESCRI"),
                (String) map.get("B1_POSIPI"),
                ((Number) map.get("ADZ_QTDVEN")).doubleValue(),
                (String) map.get("ADZ_UM"),
                ((Number) map.get("ADZ_PRCVEN")).doubleValue(),
                ((Number) map.get("ADZ_XPESO")).doubleValue (),
                ((Number) map.get("ADZ_XPESOT")).doubleValue(),
                ((Number) map.get("ADZ_TOTAL")).doubleValue(),
                ((Number) map.get("ADZ_XPIPI")).doubleValue(),
                ((Number) map.get("ADZ_XVLIPI" )).doubleValue (),
                ((Number) map.get("ADZ_XPICM")).doubleValue (),
                (( Number ) map.get("ADZ_XICM")).doubleValue()
        );

    }
}

