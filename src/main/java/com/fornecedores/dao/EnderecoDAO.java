package com.fornecedores.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fornecedores.model.Endereco;

/**
 * DAO da tabela {@code endereco_fornecedor} (RN0082 / P4.3).
 *
 * <p>A tabela tem PK compartilhada com {@code fornecedor} (relação 1:1).
 * O complemento é o único campo opcional (D-05). A coordenação transacional
 * fica na {@link com.fornecedores.fachada.FornecedorFachada}.</p>
 */
@Repository
public class EnderecoDAO {

    private final JdbcTemplate jdbc;

    public EnderecoDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** RN0082 / D-02 – grava o endereço do fornecedor recém-incluído. */
    public void inserir(String codFornecedor, Endereco endereco) {
        jdbc.update("""
                INSERT INTO endereco_fornecedor
                    (cod_fornecedor, id_tipo_logradouro, logradouro, numero, complemento,
                     bairro, cep, cidade, id_estado, id_pais)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                codFornecedor,
                endereco.getTipoLogradouro().getId(),
                endereco.getLogradouro(),
                endereco.getNumero(),
                endereco.getComplemento(),
                endereco.getBairro(),
                endereco.getCep(),
                endereco.getCidade(),
                endereco.getEstado().getId(),
                endereco.getPais().getId());
    }

    /**
     * Atualiza o endereço existente. Caso a linha não exista, faz a inserção
     * para manter a relação 1:1.
     */
    public void atualizar(String codFornecedor, Endereco endereco) {
        int linhas = jdbc.update("""
                UPDATE endereco_fornecedor
                   SET id_tipo_logradouro = ?, logradouro = ?, numero = ?, complemento = ?,
                       bairro = ?, cep = ?, cidade = ?, id_estado = ?, id_pais = ?
                 WHERE cod_fornecedor = ?
                """,
                endereco.getTipoLogradouro().getId(),
                endereco.getLogradouro(),
                endereco.getNumero(),
                endereco.getComplemento(),
                endereco.getBairro(),
                endereco.getCep(),
                endereco.getCidade(),
                endereco.getEstado().getId(),
                endereco.getPais().getId(),
                codFornecedor);
        if (linhas == 0) {
            inserir(codFornecedor, endereco);
        }
    }

    /** Verifica a existência do endereço (usado em testes e em validações). */
    public boolean existe(String codFornecedor) {
        Integer total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM endereco_fornecedor WHERE cod_fornecedor = ?",
                Integer.class, codFornecedor);
        return total != null && total > 0;
    }
}
