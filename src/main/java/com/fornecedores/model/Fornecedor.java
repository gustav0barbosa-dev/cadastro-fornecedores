package com.fornecedores.model;
/**
 * Empresa que fornece livros ao e-commerce (P4.1). Não é excluído da base: é inativado (UC 3).
 */
public class Fornecedor {

    /** Código único gerado na persistência (RNF0081); não editável. Tam. 10. */
    private String codigo;
    
    private String razaoSocial;
    private String nomeFantasia;
    private String cnpj;
    private String email;
    private StatusFornecedor status;
    private Telefone telefone;
    private Endereco endereco;

    public Fornecedor() {
    }

    public Fornecedor(String codigo, String razaoSocial, String nomeFantasia, String cnpj, String email, StatusFornecedor status, Telefone telefone, Endereco endereco) {
        this.codigo = codigo;
        this.razaoSocial = razaoSocial;
        this.nomeFantasia = nomeFantasia;
        this.cnpj = cnpj;
        this.email = email;
        this.status = status;
        this.telefone = telefone;
        this.endereco = endereco;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public StatusFornecedor getStatus() {
        return status;
    }

    public void setStatus(StatusFornecedor status) {
        this.status = status;
    }

    public Telefone getTelefone() {
        return telefone;
    }

    public void setTelefone(Telefone telefone) {
        this.telefone = telefone;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        this.endereco = endereco;
    }
}
