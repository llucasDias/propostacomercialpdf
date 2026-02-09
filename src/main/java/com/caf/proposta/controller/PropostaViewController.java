package com.caf.proposta.controller;


import com.caf.proposta.dto.ProdutoDto;
import com.caf.proposta.dto.PropostaDto;
import com.caf.proposta.dto.TotalDto;
import com.caf.proposta.service.CalculoPropostaService;
import com.caf.proposta.service.ProdutoService;
import com.caf.proposta.service.PropostaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller MVC responsável pela interface web (Thymeleaf).
 *
 * Atua apenas como orquestrador entre:
 * - serviços de domínio
 * - view
 */



@Controller
@RequestMapping ("/propostas")
public class PropostaViewController {


    private final PropostaService propostaService;
    private final ProdutoService produtoService;
    private final CalculoPropostaService calculoPropostaService;


    public PropostaViewController(PropostaService propostaService,
                                  ProdutoService produtoService,
                                  CalculoPropostaService calculoPropostaService) {
        this.propostaService = propostaService;
        this.produtoService = produtoService;
        this.calculoPropostaService = calculoPropostaService;
    }


    /**
     * Exibe a tela inicial de busca da proposta.
     */

    @GetMapping
    public String telaInicial() {
        return "proposta";
    }


    /**
     * Processa a busca da proposta a partir do formulário.
     *
     * Tratamento de erro:
     * - captura exceções de domínio
     * - exibe mensagem amigável na própria página
     * - evita redirecionamento ou Whitelabel Error Page
     */


    @PostMapping("/buscar")
    public String buscarProposta(
            @RequestParam String numeroProposta,
            Model model
    ) {

        try {
            PropostaDto proposta = propostaService.processarProposta(numeroProposta);

            List<ProdutoDto> produtos = produtoService.processarProduto(numeroProposta);
            TotalDto totais = calculoPropostaService.calcularTotal(produtos);

            model.addAttribute("proposta", proposta);
            model.addAttribute("produtos", produtos);
            model.addAttribute("totais", totais);

        } catch (RuntimeException e) {


            model.addAttribute(
                    "erro",
                    "Atenção: número da proposta não encontrada."
            );


            model.addAttribute("proposta", null);
        }

        return "proposta";
    }
}