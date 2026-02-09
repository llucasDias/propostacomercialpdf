package com.caf.proposta.service;


import com.caf.proposta.dto.PropostaDto;
import com.caf.proposta.repository.ProdutoRepository;
import com.caf.proposta.repository.PropostaRepository;
import com.caf.proposta.util.DataUtil;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Map;


@Service
public class PropostaService {


    // Repositório responsável pelos dados principais da proposta
    private final PropostaRepository propostaRepository;

    /**
     * Injeção via construtor (boa prática):
     * - facilita testes
     * - garante imutabilidade
     */

    public PropostaService ( PropostaRepository propostaRepository) {
        this.propostaRepository = propostaRepository;
    }

    /**
     * Processa a proposta a partir do número informado.
     *
     * Responsabilidades:
     * - buscar dados no repositório
     * - validar existência
     * - converter dados brutos em DTO de domínio
     */

    public PropostaDto processarProposta(String numProposta) {

 List<Map<String,Object>> resultado =
         propostaRepository.buscarProposta (numProposta);

        // Regra de negócio:
        // Se não houver proposta, interrompe o fluxo explicitamente
        if (resultado == null || resultado.isEmpty()) {
            throw new RuntimeException("Proposta não encontrada: " + numProposta);
        }

        // Como a consulta retorna apenas uma proposta,
        // utilizamos o primeiro registro
        Map<String, Object> map = resultado.get (0);

        return montarProposta(map);
    }
    /**
     * Converte o Map retornado pelo JdbcTemplate
     * em um PropostaDto fortemente tipado.
     *
     * Esse isolamento:
     * - evita espalhar casts pela aplicação
     * - centraliza o mapeamento
     * - facilita manutenção
     */


    private PropostaDto montarProposta(Map<String,Object> map) {

        return new PropostaDto(

                (String) map.get ("ADY_PROPOS"),
                DataUtil.formatarData((String) map.get("ADY_DATA")),
                (String) map.get("OBS"),

                // Dados do cliente
                (String) map.get("A1_NOME"),
                (String) map.get("A1_CGC"),
                (String) map.get("A1_END"),
                (String) map.get("A1_CONTATO"),
                (String) map.get("A1_TEL"),
                (String) map.get("A1_EMAIL"),

                // Dados do vendedor
                (String) map.get("A3_NOME"),
                (String) map.get("A3_EMAIL"),

                // Condições comerciais
                (String) map.get("E4_DESCRI"),
                (String) map.get("ADY_XDTENT"),
                (String) map.get("Frete"));


   }


}


