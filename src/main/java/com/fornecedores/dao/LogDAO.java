package com.fornecedores.dao;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fornecedores.model.DadoAlterado;
import com.fornecedores.model.TipoOperacao;

/**
 * DAO do log de transação (RNF0012 / CA08 / P8.3) e do histórico de
 * inativação e ativação (RN0084 / RN0085 / D-09).
 *
 * <p>Cada operação de escrita grava uma linha em {@code log_fornecedor}
 * (data, hora e usuário) e os dados alterados em
 * {@code log_fornecedor_dado_alterado}. Inativação e ativação gravam ainda a
 * categoria e a justificativa nas tabelas próprias.</p>
 */
@Repository
public class LogDAO {

    private final JdbcTemplate jdbc;

    public LogDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** D-06/D-08 – uma linha por operação, com data, hora e usuário (CA08). */
    public long inserir(String codFornecedor, TipoOperacao operacao,
                        LocalDateTime dataHora, String usuario) {
        String sql = """
                INSERT INTO log_fornecedor (cod_fornecedor, operacao, data_hora, usuario)
                VALUES (?, ?, ?, ?)
                RETURNING id_log
                """;
        Long id = jdbc.queryForObject(sql, Long.class,
                codFornecedor, operacao.name(), dataHora, usuario);
        if (id == null) {
            throw new IllegalStateException("Não foi possível obter o id do log gerado.");
        }
        return id;
    }

    /** RNF0012 / D-07 – um registro por campo, com valor anterior e novo. */
    public void inserirDadosAlterados(long idLog, List<DadoAlterado> dados) {
        String sql = """
                INSERT INTO log_fornecedor_dado_alterado (id_log, campo, valor_anterior, valor_novo)
                VALUES (?, ?, ?, ?)
                """;
        for (DadoAlterado dado : dados) {
            jdbc.update(sql, idLog, dado.getCampo(), dado.getValorAnterior(), dado.getValorNovo());
        }
    }

    /** A4.4 / RN0084 – categoria e justificativa de cada inativação. */
    public void inserirInativacao(long idLog, Integer idCategoria, String justificativa) {
        jdbc.update("""
                INSERT INTO inativacao_fornecedor (id_log, id_categoria_inativacao, justificativa)
                VALUES (?, ?, ?)
                """, idLog, idCategoria, justificativa);
    }

    /** A5.4 / RN0085 – categoria e justificativa de cada ativação. */
    public void inserirAtivacao(long idLog, Integer idCategoria, String justificativa) {
        jdbc.update("""
                INSERT INTO ativacao_fornecedor (id_log, id_categoria_ativacao, justificativa)
                VALUES (?, ?, ?)
                """, idLog, idCategoria, justificativa);
    }
}
