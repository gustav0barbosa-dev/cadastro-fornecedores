package com.fornecedores.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fornecedores.model.Telefone;

/**
 * DAO da tabela {@code telefone_fornecedor} (RN0081 / P4.2).
 *
 * <p>A tabela tem PK compartilhada com {@code fornecedor} (relação 1:1).
 * A inclusão, a alteração e a leitura são coordenadas pela
 * {@link com.fornecedores.fachada.FornecedorFachada} dentro da mesma
 * transação do fornecedor.</p>
 */
@Repository
public class TelefoneDAO {

    private final JdbcTemplate jdbc;

    public TelefoneDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** RN0081 / D-02 – grava o telefone do fornecedor recém-incluído. */
    public void inserir(String codFornecedor, Telefone telefone) {
        jdbc.update("""
                INSERT INTO telefone_fornecedor (cod_fornecedor, id_tipo_telefone, ddd, numero_telefone)
                VALUES (?, ?, ?, ?)
                """,
                codFornecedor,
                telefone.getTipoTelefone().getId(),
                telefone.getDdd(),
                telefone.getNumeroTelefone());
    }

    /**
     * Atualiza o telefone existente. Caso a linha não exista (base legada ou
     * inconsistência), faz a inserção para manter a relação 1:1.
     */
    public void atualizar(String codFornecedor, Telefone telefone) {
        int linhas = jdbc.update("""
                UPDATE telefone_fornecedor
                   SET id_tipo_telefone = ?, ddd = ?, numero_telefone = ?
                 WHERE cod_fornecedor = ?
                """,
                telefone.getTipoTelefone().getId(),
                telefone.getDdd(),
                telefone.getNumeroTelefone(),
                codFornecedor);
        if (linhas == 0) {
            inserir(codFornecedor, telefone);
        }
    }

    /** Verifica a existência do telefone (usado em testes e em validações). */
    public boolean existe(String codFornecedor) {
        Integer total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM telefone_fornecedor WHERE cod_fornecedor = ?",
                Integer.class, codFornecedor);
        return total != null && total > 0;
    }
}
