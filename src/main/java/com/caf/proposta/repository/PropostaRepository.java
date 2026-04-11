package com.caf.proposta.repository;


import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * Repositório responsável pelos dados principais da proposta comercial.
 *
 * Centraliza a consulta de:
 * - cliente
 * - vendedor
 * - condição de pagamento
 * - dados fiscais e logísticos
 */



@Repository
public class PropostaRepository {

    private final JdbcTemplate jdbcTemplate;

    public PropostaRepository (@Qualifier("protheusDataSource") javax.sql.DataSource dataSource) {
        this.jdbcTemplate =  new JdbcTemplate (dataSource);
    }


    /**
     * Busca os dados da proposta comercial no Protheus.
     *
     * Destaques técnicos:
     * - Conversão explícita de campo texto (OBS) para evitar problemas de collation
     * - Uso de CASE para normalizar valores de frete (CIF / FOB)
     * - Respeito à exclusão lógica em todas as tabelas envolvidas
     *
     * @param numeroProposta número da proposta comercial
     * @return Lista de mapas com os dados da proposta
     */


    public List <Map<String, Object>> buscarProposta(String numeroProposta) {

        String sql = """
SELECT
    ADY.ADY_PROPOS,
    ADY.ADY_DATA,
    CONVERT(VARCHAR(MAX), ADY.ADY_OBS) COLLATE Latin1_General_CI_AS AS OBS,
    ADY.ADY_CODIGO,
    SA1.A1_NOME,
    SA1.A1_CGC,
    SA1.A1_END,
    SA1.A1_CONTATO,
    SA1.A1_TEL,
    SA1.A1_EMAIL,
    SA3.A3_NOME,
    SA3.A3_EMAIL,
    SE4.E4_DESCRI,
    ADY.ADY_XDTENT,
    CASE
        WHEN ADY.ADY_XFRETE = 'C' THEN 'CIF'
        WHEN ADY.ADY_XFRETE = 'F' THEN 'FOB'
    END as Frete
FROM ADY010 ADY
INNER JOIN SA1010 SA1 ON ADY.ADY_CODIGO = SA1.A1_COD
AND ADY.ADY_LOJA = SA1.A1_LOJA
INNER JOIN SA3010 SA3 ON ADY.ADY_VEND = SA3.A3_COD
INNER JOIN SE4010 SE4 ON ADY.ADY_CONDPG = SE4.E4_CODIGO
WHERE ADY_PROPOS = ?
AND ADY.D_E_L_E_T_ = ''
AND SA1.D_E_L_E_T_ = ''
AND SA3.D_E_L_E_T_ = ''
AND SE4.D_E_L_E_T_ = ''
""";
        return jdbcTemplate.queryForList (sql, numeroProposta);

    }

}
