package com.caf.proposta.service;


import com.caf.proposta.dto.ProdutoDto;
import com.caf.proposta.dto.TotalDto;
import org.springframework.stereotype.Service;

import java.util.List;



/**
 * Centraliza os cálculos financeiros da proposta.
 *
 * Essa separação:
 * - mantém o domínio organizado
 * - evita cálculos espalhados em controllers ou views
 */

@Service
public class CalculoPropostaService {

    public TotalDto calcularTotal( List<ProdutoDto> produtos ) {


        // Soma do valor total dos produtos
        double totalProdutos = produtos.stream()
                .mapToDouble(ProdutoDto::valorTotal)
                .sum();


        // Soma total de IPI
        double totalIpi = produtos.stream()
                .mapToDouble(ProdutoDto::valorIpi)
                .sum();

        // Soma total de ICMS (calculado mas não somado ao total geral)
        double totalIcms = produtos.stream()
                .mapToDouble(ProdutoDto::valorIcms)
                .sum();


        // Regra de negócio:
        // Total de impostos considera apenas IPI
        double totalImpostos = totalIpi;

        // Total geral da proposta
        double totalGeral = totalProdutos + totalIpi;

        return new TotalDto (totalProdutos,
                totalIpi,
                totalIcms,
                totalImpostos,
                totalGeral);

    }
}
