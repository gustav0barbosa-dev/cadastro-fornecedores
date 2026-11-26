package com.fornecedores.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fornecedores.dto.FornecedorFiltro;
import com.fornecedores.dto.FornecedorResumoDTO;
import com.fornecedores.model.Endereco;
import com.fornecedores.model.Estado;
import com.fornecedores.model.Fornecedor;
import com.fornecedores.model.Pais;
import com.fornecedores.model.StatusFornecedor;
import com.fornecedores.model.Telefone;
import com.fornecedores.model.TipoLogradouro;
import com.fornecedores.model.TipoTelefone;
import com.fornecedores.util.TextoUtil;

/**
 * DAO (Data Access Object) da tabela {@code fornecedor}.
 *
 * <p>Centraliza todo o SQL da entidade principal e das consultas que precisam
 * da junção com telefone, endereço e domínios. As operações de escrita de
 * telefone e endereço ficam nos respectivos DAOs; a coordenação transacional
 * é responsabilidade da {@link com.fornecedores.fachada.FornecedorFachada}.</p>
 *
 * <p>Requisitos: RF0081 (inclusão com código da sequência – RNF0081), RF0082
 * (alteração), RF0083/RF0084 (status), RF0085 (consulta com filtros – CA04),
 * RN0083 (unicidade do CNPJ normalizado) e RNF0011 (consulta indexada).</p>
 */
@Repository
public class FornecedorDAO {

    /**
     * Projeção completa usada tanto na busca quanto na consulta pontual.
     * Os filtros por cidade e estado exigem a junção fornecedor → endereço
     * (matriz de rastreabilidade, 1.1).
     */
    private static final String SELECT_BASE = """
            SELECT f.codigo, f.razao_social, f.nome_fantasia, f.cnpj, f.email, f.status,
                   t.id_tipo_telefone, t.ddd, t.numero_telefone, tt.nome AS tipo_telefone_nome,
                   e.id_tipo_logradouro, e.logradouro, e.numero, e.complemento, e.bairro, e.cep,
                   e.cidade, e.id_estado, es.sigla AS estado_sigla, es.nome AS estado_nome,
                   e.id_pais, p.nome AS pais_nome, tl.nome AS tipo_logradouro_nome
              FROM fornecedor f
              JOIN telefone_fornecedor t  ON t.cod_fornecedor  = f.codigo
              JOIN tipo_telefone tt       ON tt.id_tipo_telefone = t.id_tipo_telefone
              JOIN endereco_fornecedor e  ON e.cod_fornecedor  = f.codigo
              JOIN tipo_logradouro tl     ON tl.id_tipo_logradouro = e.id_tipo_logradouro
              JOIN estado es              ON es.id_estado = e.id_estado
              JOIN pais p                 ON p.id_pais   = e.id_pais
            """;

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate namedJdbc;

    public FornecedorDAO(JdbcTemplate jdbc, NamedParameterJdbcTemplate namedJdbc) {
        this.jdbc = jdbc;
        this.namedJdbc = namedJdbc;
    }

    /** P1.1 / RF0085 / CA04 – consulta com filtros combinados ou isolados. */
    public List<FornecedorResumoDTO> buscar(FornecedorFiltro filtro) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1 = 1");
        MapSqlParameterSource params = new MapSqlParameterSource();

        if (TextoUtil.preenchido(filtro.getCodigo())) {
            String termo = TextoUtil.somenteAlfanumerico(filtro.getCodigo());
            if (termo == null) {
                sql.append(" AND 1 = 0");
            } else {
                sql.append(" AND UPPER(f.codigo) LIKE UPPER(:codigo)");
                params.addValue("codigo", "%" + termo + "%");
            }
        }
        if (TextoUtil.preenchido(filtro.getRazaoSocial())) {
            sql.append(" AND UPPER(f.razao_social) LIKE UPPER(:razaoSocial)");
            params.addValue("razaoSocial", "%" + filtro.getRazaoSocial().trim() + "%");
        }
        if (TextoUtil.preenchido(filtro.getNomeFantasia())) {
            sql.append(" AND UPPER(f.nome_fantasia) LIKE UPPER(:nomeFantasia)");
            params.addValue("nomeFantasia", "%" + filtro.getNomeFantasia().trim() + "%");
        }
        if (TextoUtil.preenchido(filtro.getCnpj())) {
            /* RN0083 / AMB-07: compara o CNPJ sem pontuação, como no índice normalizado. */
            String termo = TextoUtil.normalizarCnpj(filtro.getCnpj());
            if (termo == null) {
                sql.append(" AND 1 = 0");
            } else {
                sql.append(" AND UPPER(REGEXP_REPLACE(f.cnpj, '[^A-Za-z0-9]', '', 'g')) LIKE UPPER(:cnpj)");
                params.addValue("cnpj", "%" + termo + "%");
            }
        }
        if (TextoUtil.preenchido(filtro.getCidade())) {
            sql.append(" AND UPPER(e.cidade) LIKE UPPER(:cidade)");
            params.addValue("cidade", "%" + filtro.getCidade().trim() + "%");
        }
        if (filtro.getEstado() != null) {
            sql.append(" AND e.id_estado = :estado");
            params.addValue("estado", filtro.getEstado());
        }
        if (TextoUtil.preenchido(filtro.getStatus())
                && !"TODOS".equalsIgnoreCase(filtro.getStatus())) {
            sql.append(" AND f.status = :status");
            params.addValue("status", filtro.getStatus().toUpperCase());
        }

        sql.append(" ORDER BY f.codigo");

        return namedJdbc.query(sql.toString(), params, new RowMapper<FornecedorResumoDTO>() {
            @Override
            public FornecedorResumoDTO mapRow(ResultSet rs, int rowNum) throws SQLException {
                return new FornecedorResumoDTO(
                        rs.getString("codigo"),
                        rs.getString("razao_social"),
                        rs.getString("nome_fantasia"),
                        rs.getString("cnpj"),
                        rs.getString("cidade"),
                        rs.getString("estado_sigla"),
                        rs.getString("status"));
            }
        });
    }

    /** A2.1 – consulta pontual de todos os dados do fornecedor. */
    public Optional<Fornecedor> buscarPorCodigo(String codigo) {
        List<Fornecedor> encontrados = jdbc.query(
                SELECT_BASE + " WHERE f.codigo = ?", new FornecedorRowMapper(), codigo);
        return encontrados.stream().findFirst();
    }

    /**
     * RNF0081 / D-01 – insere somente a linha de {@code fornecedor}. O código
     * é gerado pelo DEFAULT da coluna (sequência {@code seq_codigo_fornecedor})
     * e devolvido pelo {@code RETURNING}.
     */
    public String inserir(Fornecedor fornecedor) {
        String sql = """
                INSERT INTO fornecedor (razao_social, nome_fantasia, cnpj, email)
                VALUES (?, ?, ?, ?)
                RETURNING codigo
                """;
        String codigo = jdbc.queryForObject(sql, String.class,
                fornecedor.getRazaoSocial(),
                fornecedor.getNomeFantasia(),
                fornecedor.getCnpj(),
                fornecedor.getEmail());
        fornecedor.setCodigo(codigo);
        return codigo;
    }

    /** RF0082 / P8.2 – altera os dados cadastrais; o status não é tocado. */
    public void atualizar(Fornecedor fornecedor) {
        jdbc.update("""
                UPDATE fornecedor
                   SET razao_social = ?, nome_fantasia = ?, cnpj = ?, email = ?
                 WHERE codigo = ?
                """,
                fornecedor.getRazaoSocial(),
                fornecedor.getNomeFantasia(),
                fornecedor.getCnpj(),
                fornecedor.getEmail(),
                fornecedor.getCodigo());
    }

    /** A4.4 / A5.4 – troca exclusivamente a coluna {@code status}. */
    public void atualizarStatus(String codigo, StatusFornecedor status) {
        jdbc.update("UPDATE fornecedor SET status = ? WHERE codigo = ?", status.name(), codigo);
    }

    /**
     * P7 / RN0083 / A3.2 – procura outro fornecedor com o mesmo CNPJ
     * normalizado. {@code codigoIgnorado} é o próprio fornecedor na alteração.
     */
    public Optional<String> buscarCodigoPorCnpjNormalizado(String cnpjNormalizado, String codigoIgnorado) {
        List<String> codigos = jdbc.query("""
                SELECT codigo
                  FROM fornecedor
                 WHERE UPPER(REGEXP_REPLACE(cnpj, '[^A-Za-z0-9]', '', 'g')) = ?
                """, (rs, rowNum) -> rs.getString("codigo"), cnpjNormalizado);

        return codigos.stream()
                .filter(codigo -> codigoIgnorado == null || !codigo.equals(codigoIgnorado))
                .findFirst();
    }

    /** Converte a linha (fornecedor + telefone + endereço + domínios) nas classes de domínio. */
    private static class FornecedorRowMapper implements RowMapper<Fornecedor> {
        @Override
        public Fornecedor mapRow(ResultSet rs, int rowNum) throws SQLException {
            Fornecedor fornecedor = new Fornecedor();
            fornecedor.setCodigo(rs.getString("codigo"));
            fornecedor.setRazaoSocial(rs.getString("razao_social"));
            fornecedor.setNomeFantasia(rs.getString("nome_fantasia"));
            fornecedor.setCnpj(rs.getString("cnpj"));
            fornecedor.setEmail(rs.getString("email"));
            fornecedor.setStatus(StatusFornecedor.valueOf(rs.getString("status")));

            TipoTelefone tipoTelefone = new TipoTelefone(
                    rs.getInt("id_tipo_telefone"), rs.getString("tipo_telefone_nome"));
            fornecedor.setTelefone(new Telefone(
                    rs.getString("ddd"), rs.getString("numero_telefone"), tipoTelefone));

            TipoLogradouro tipoLogradouro = new TipoLogradouro(
                    rs.getInt("id_tipo_logradouro"), rs.getString("tipo_logradouro_nome"));
            Estado estado = new Estado(
                    rs.getInt("id_estado"), rs.getString("estado_sigla"), rs.getString("estado_nome"));
            Pais pais = new Pais(rs.getInt("id_pais"), rs.getString("pais_nome"));

            fornecedor.setEndereco(new Endereco(
                    rs.getString("logradouro"),
                    rs.getString("numero"),
                    rs.getString("complemento"),
                    rs.getString("bairro"),
                    rs.getString("cep"),
                    rs.getString("cidade"),
                    tipoLogradouro,
                    estado,
                    pais));
            return fornecedor;
        }
    }
}
