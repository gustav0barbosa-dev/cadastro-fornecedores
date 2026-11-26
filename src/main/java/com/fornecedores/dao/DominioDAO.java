package com.fornecedores.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.fornecedores.model.CategoriaAtivacao;
import com.fornecedores.model.CategoriaInativacao;
import com.fornecedores.model.Estado;
import com.fornecedores.model.Pais;
import com.fornecedores.model.TipoLogradouro;
import com.fornecedores.model.TipoTelefone;

/**
 * DAO das tabelas de domínio carregadas por
 * {@code dados/02_dominios_cdu01_fornecedores.sql}.
 *
 * <p>Requisitos: pré-condição 7.2, RNF0013 e D-12 (domínios somente por
 * script). O estado expõe também a sigla (D-13) usada na coluna compacta da
 * tela de resultado (UC 11.2).</p>
 */
@Repository
public class DominioDAO {

    private final JdbcTemplate jdbc;

    public DominioDAO(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<TipoTelefone> TIPO_TELEFONE = (rs, n) ->
            new TipoTelefone(rs.getInt("id_tipo_telefone"), rs.getString("nome"));

    private static final RowMapper<TipoLogradouro> TIPO_LOGRADOURO = (rs, n) ->
            new TipoLogradouro(rs.getInt("id_tipo_logradouro"), rs.getString("nome"));

    private static final RowMapper<Estado> ESTADO = (rs, n) ->
            new Estado(rs.getInt("id_estado"), rs.getString("sigla"), rs.getString("nome"));

    private static final RowMapper<Pais> PAIS = (rs, n) ->
            new Pais(rs.getInt("id_pais"), rs.getString("nome"));

    private static final RowMapper<CategoriaInativacao> CATEGORIA_INATIVACAO = (rs, n) ->
            new CategoriaInativacao(rs.getInt("id_categoria_inativacao"), rs.getString("nome"));

    private static final RowMapper<CategoriaAtivacao> CATEGORIA_ATIVACAO = (rs, n) ->
            new CategoriaAtivacao(rs.getInt("id_categoria_ativacao"), rs.getString("nome"));

    public List<TipoTelefone> listarTiposTelefone() {
        return jdbc.query("SELECT id_tipo_telefone, nome FROM tipo_telefone ORDER BY id_tipo_telefone",
                TIPO_TELEFONE);
    }

    public List<TipoLogradouro> listarTiposLogradouro() {
        return jdbc.query("SELECT id_tipo_logradouro, nome FROM tipo_logradouro ORDER BY id_tipo_logradouro",
                TIPO_LOGRADOURO);
    }

    public List<Estado> listarEstados() {
        return jdbc.query("SELECT id_estado, sigla, nome FROM estado ORDER BY sigla", ESTADO);
    }

    public List<Pais> listarPaises() {
        return jdbc.query("SELECT id_pais, nome FROM pais ORDER BY nome", PAIS);
    }

    public List<CategoriaInativacao> listarCategoriasInativacao() {
        return jdbc.query("SELECT id_categoria_inativacao, nome FROM categoria_inativacao ORDER BY id_categoria_inativacao",
                CATEGORIA_INATIVACAO);
    }

    public List<CategoriaAtivacao> listarCategoriasAtivacao() {
        return jdbc.query("SELECT id_categoria_ativacao, nome FROM categoria_ativacao ORDER BY id_categoria_ativacao",
                CATEGORIA_ATIVACAO);
    }

    public Optional<TipoTelefone> buscarTipoTelefone(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        return jdbc.query("SELECT id_tipo_telefone, nome FROM tipo_telefone WHERE id_tipo_telefone = ?",
                TIPO_TELEFONE, id).stream().findFirst();
    }

    public Optional<TipoLogradouro> buscarTipoLogradouro(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        return jdbc.query("SELECT id_tipo_logradouro, nome FROM tipo_logradouro WHERE id_tipo_logradouro = ?",
                TIPO_LOGRADOURO, id).stream().findFirst();
    }

    public Optional<Estado> buscarEstado(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        return jdbc.query("SELECT id_estado, sigla, nome FROM estado WHERE id_estado = ?",
                ESTADO, id).stream().findFirst();
    }

    public Optional<Pais> buscarPais(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        return jdbc.query("SELECT id_pais, nome FROM pais WHERE id_pais = ?",
                PAIS, id).stream().findFirst();
    }

    public Optional<CategoriaInativacao> buscarCategoriaInativacao(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        return jdbc.query("SELECT id_categoria_inativacao, nome FROM categoria_inativacao WHERE id_categoria_inativacao = ?",
                CATEGORIA_INATIVACAO, id).stream().findFirst();
    }

    public Optional<CategoriaAtivacao> buscarCategoriaAtivacao(Integer id) {
        if (id == null) {
            return Optional.empty();
        }
        return jdbc.query("SELECT id_categoria_ativacao, nome FROM categoria_ativacao WHERE id_categoria_ativacao = ?",
                CATEGORIA_ATIVACAO, id).stream().findFirst();
    }
}
