package com.caf.proposta.repository;


import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;


/**
 * Repositório responsável pelo acesso aos itens da proposta no Protheus.
 *
 * Optou-se pelo uso de JdbcTemplate para:
 * - maior controle sobre SQL nativo
 * - compatibilidade com estrutura Protheus
 * - performance e previsibilidade
 */


@Repository
public class ProdutoRepository {

    private final JdbcTemplate jdbcTemplate;


    /**
     * Injeta explicitamente o DataSource do Protheus utilizando @Qualifier.
     *
     * Isso garante que, mesmo em cenários com múltiplos DataSources,
     * este repositório sempre utilize o banco correto.
     */


    public ProdutoRepository (@Qualifier ("protheusDataSource") javax.sql.DataSource dataSource) {
        this.jdbcTemplate =  new JdbcTemplate (dataSource);
    }

    /**
     * Busca os itens da proposta considerando sempre a última revisão.
     *
     * Regras importantes implementadas no SQL:
     * - Respeito ao controle de exclusão lógica do Protheus (D_E_L_E_T_ = '')
     * - Seleção da maior revisão da proposta
     * - Ordenação por item
     *
     * @param numeroProposta número da proposta comercial
     * @return Lista de mapas contendo os dados dos itens
     */


    public List <Map<String, Object>> buscarItens(String numeroProposta) {

        String sql = """
    SELECT
        ADZ.ADZ_ITEM,
        ADZ.ADZ_DESCRI,
        SB1.B1_POSIPI,
        ADZ.ADZ_QTDVEN,
        ADZ.ADZ_UM,
        ADZ.ADZ_PRCVEN,
        ADZ.ADZ_XPESO,
        ADZ.ADZ_XPESOT,
        ADZ.ADZ_TOTAL,
        ADZ.ADZ_XPIPI,
        ADZ.ADZ_XVLIPI,
        ADZ.ADZ_XPICM,
        ADZ.ADZ_XICM
    FROM ADZ010 ADZ
    INNER JOIN SB1010 SB1 ON SB1.B1_COD = ADZ.ADZ_PRODUT
    WHERE ADZ_PROPOS = ?
    AND ADZ.ADZ_REVISA = (
                SELECT MAX(ADZ2.ADZ_REVISA)
                FROM ADZ010 ADZ2
                WHERE ADZ2.ADZ_PROPOS = ADZ.ADZ_PROPOS
                AND ADZ2.D_E_L_E_T_ = '')
    AND ADZ.D_E_L_E_T_ = ''
    AND SB1.D_E_L_E_T_ = ''
    ORDER BY ADZ.ADZ_ITEM
    """;

        return jdbcTemplate.queryForList (sql, numeroProposta);
    }


}
