package com.caf.proposta.controller;

import com.caf.proposta.dto.ProdutoDto;
import com.caf.proposta.dto.PropostaDto;
import com.caf.proposta.dto.TotalDto;
import com.caf.proposta.service.CalculoPropostaService;
import com.caf.proposta.service.PdfPropostaService;
import com.caf.proposta.service.ProdutoService;
import com.caf.proposta.service.PropostaService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller REST responsável exclusivamente
 * pela geração do PDF da proposta comercial.
 * Separado do controller de view para manter:
 */

@RestController
@RequestMapping("/api/propostas")
public class PropostaPdfController {

    private final PdfPropostaService pdfPropostaService;
    private final PropostaService propostaService;
    private final ProdutoService produtoService;
    private final CalculoPropostaService calculoPropostaService;

    public PropostaPdfController(
            PdfPropostaService pdfPropostaService,
            PropostaService propostaService,
            ProdutoService produtoService,
            CalculoPropostaService calculoPropostaService
    ) {
        this.pdfPropostaService = pdfPropostaService;
        this.propostaService = propostaService;
        this.produtoService = produtoService;
        this.calculoPropostaService = calculoPropostaService;
    }

    /**
     * Endpoint responsável por gerar e retornar o PDF da proposta.
     *
     * Fluxo:
     * 1️⃣ Busca dados da proposta
     * 2️⃣ Busca itens
     * 3️⃣ Calcula totais
     * 4️⃣ Gera PDF e retorna inline
     */


    @GetMapping("/{numero}/pdf")
    public ResponseEntity<byte[]> gerarPdf(@PathVariable String numero) {

        // 1️⃣ Busca dados da proposta
        PropostaDto proposta = propostaService.processarProposta(numero);

        // 2️⃣ Busca produtos
        List < ProdutoDto > produtos = produtoService.processarProduto(numero);

        // 3️⃣ Calcula totais
        TotalDto totais = calculoPropostaService.calcularTotal(produtos);

        // 4️⃣ Gera PDF
        byte[] pdf = pdfPropostaService.gerarCabecalhoPdf(
                proposta,
                produtos,
                totais
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=proposta-" + numero + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}