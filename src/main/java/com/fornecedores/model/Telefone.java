package com.fornecedores.model;

/**
 * Telefone do fornecedor, composto por tipo, DDD e número (RN0081). Dependente de Fornecedor.
 */
public class Telefone {

    private String ddd;
    private String numeroTelefone;
    private TipoTelefone tipoTelefone;

    public Telefone() {
    }

    public Telefone(String ddd, String numeroTelefone, TipoTelefone tipoTelefone) {
        this.ddd = ddd;
        this.numeroTelefone = numeroTelefone;
        this.tipoTelefone = tipoTelefone;
    }

    public String getDdd() {
        return ddd;
    }

    public void setDdd(String ddd) {
        this.ddd = ddd;
    }

    public String getNumeroTelefone() {
        return numeroTelefone;
    }

    public void setNumeroTelefone(String numeroTelefone) {
        this.numeroTelefone = numeroTelefone;
    }

    public TipoTelefone getTipoTelefone() {
        return tipoTelefone;
    }

    public void setTipoTelefone(TipoTelefone tipoTelefone) {
        this.tipoTelefone = tipoTelefone;
    }
}
