package com.fornecedores.dto;

/**
 * Linha da tabela de resultado da busca (UC 11.2 / P1.3): código, razão social,
 * nome fantasia, CNPJ, cidade, estado e status.
 *
 * <p>O estado é devolvido pela sigla (D-13) para a coluna compacta da tela;
 * os demais campos vêm das tabelas {@code fornecedor} e {@code endereco_fornecedor}.</p>
 */
public class FornecedorResumoDTO {

    private String codigo;
    private String razaoSocial;
    private String nomeFantasia;
    private String cnpj;
    private String cidade;
    private String estado;
    private String status;

    public FornecedorResumoDTO() {
    }

    public FornecedorResumoDTO(String codigo, String razaoSocial, String nomeFantasia, String cnpj,
                               String cidade, String estado, String status) {
        this.codigo = codigo;
        this.razaoSocial = razaoSocial;
        this.nomeFantasia = nomeFantasia;
        this.cnpj = cnpj;
        this.cidade = cidade;
        this.estado = estado;
        this.status = status;
    }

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

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
