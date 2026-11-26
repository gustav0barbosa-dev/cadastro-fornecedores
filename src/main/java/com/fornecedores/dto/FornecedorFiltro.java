package com.fornecedores.dto;

/**
 * Parâmetros da consulta de fornecedores (P1.1 / RF0085 / CA04).
 * Todos são opcionais e podem ser combinados ou usados isoladamente.
 *
 * <p>Fica no pacote {@code dto} porque é um objeto de entrada/saída da API,
 * não uma entidade de persistência. O {@code FornecedorDAO} recebe este
 * objeto e monta a consulta parametrizada.</p>
 */
public class FornecedorFiltro {

    /** Código (tam. 10) – pk_fornecedor. */
    private String codigo;

    /** Razão social (tam. 100) – ix_fornecedor_razao_social. */
    private String razaoSocial;

    /** Nome fantasia (tam. 60) – ix_fornecedor_nome_fantasia. */
    private String nomeFantasia;

    /** CNPJ (tam. 18) – uk_fornecedor_cnpj / ux_fornecedor_cnpj_normalizado. */
    private String cnpj;

    /** Cidade do endereço – ix_endereco_fornecedor_cidade. */
    private String cidade;

    /** Identificador do estado – ix_endereco_fornecedor_id_estado. */
    private Integer estado;

    /** ATIVO, INATIVO ou null/TODOS (ausência de filtro) – ix_fornecedor_status. */
    private String status;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getNomeFantasia() {
        return nomeFantasia;
    }

    public void setNomeFantasia(String nomeFantasia) {
        this.nomeFantasia = nomeFantasia;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public Integer getEstado() {
        return estado;
    }

    public void setEstado(Integer estado) {
        this.estado = estado;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
