package com.fornecedores.model;

/**
 * Campo modificado em uma operação, com valor anterior e novo (RNF0012). Dependente de RegistroLog.
 */
public class DadoAlterado {

    private String campo;
    private String valorAnterior;
    private String valorNovo;

    public DadoAlterado() {
    }

    public DadoAlterado(String campo, String valorAnterior, String valorNovo) {
        this.campo = campo;
        this.valorAnterior = valorAnterior;
        this.valorNovo = valorNovo;
    }

    public String getCampo() {
        return campo;
    }

    public void setCampo(String campo) {
        this.campo = campo;
    }

    public String getValorAnterior() {
        return valorAnterior;
    }

    public void setValorAnterior(String valorAnterior) {
        this.valorAnterior = valorAnterior;
    }

    public String getValorNovo() {
        return valorNovo;
    }

    public void setValorNovo(String valorNovo) {
        this.valorNovo = valorNovo;
    }
}
