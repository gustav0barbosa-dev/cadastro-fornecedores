package com.fornecedores.integracao;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Base dos testes de integração com PostgreSQL real.
 *
 * <p>Os testes só são executados quando o banco de teste está acessível. Antes
 * de cada teste, as tabelas do CDU01 são truncadas e a sequência de código é
 * reiniciada, garantindo isolamento e códigos previsíveis.</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@EnabledIf("com.fornecedores.integracao.BancoDisponivel#disponivel")
public abstract class IntegracaoBase {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected JdbcTemplate jdbc;

    @BeforeEach
    void limparBanco() {
        jdbc.execute("""
                TRUNCATE TABLE log_fornecedor_dado_alterado,
                               inativacao_fornecedor,
                               ativacao_fornecedor,
                               log_fornecedor,
                               telefone_fornecedor,
                               endereco_fornecedor,
                               fornecedor
                RESTART IDENTITY CASCADE
                """);
        jdbc.execute("ALTER SEQUENCE seq_codigo_fornecedor RESTART WITH 1");
    }
}
