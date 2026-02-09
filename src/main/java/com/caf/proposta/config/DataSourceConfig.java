package com.caf.proposta.config;


import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;


/**
 * Classe responsável por configurar o DataSource do Protheus.
 *
 * - @Configuration para indicar que esta classe define beans do Spring
 * - @ConfigurationProperties para externalizar as configurações (application.yml / properties)
 * - @Primary para definir este DataSource como padrão caso existam múltiplos
 *
 * Essa abordagem facilita:
 * - troca de ambiente (dev / homolog / prod)
 * - manutenção
 * - reutilização em projetos com múltiplas fontes de dados
 */


@Configuration
public class DataSourceConfig {

    /**
     * Cria e registra o DataSource do Protheus no contexto do Spring.
     *
     * O prefixo "app.datasource.protheus" permite configurar:
     * url, username, password, driver-class-name
     * diretamente no application.yml sem hardcode no código.
     *
     * @return DataSource configurado para o banco Protheus
     */


    @Primary
    @Bean
    @ConfigurationProperties (prefix = "app.datasource.protheus")
    public DataSource protheusDataSource() {
        return DataSourceBuilder.create().build();
    }
}

