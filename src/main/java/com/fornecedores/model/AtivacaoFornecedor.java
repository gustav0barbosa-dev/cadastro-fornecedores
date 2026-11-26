package com.fornecedores.model;

/**
 * Categoria e justificativa de uma ativação (A5.4, RN0085).
 */
public class AtivacaoFornecedor {

    private String justificativa;
    private CategoriaAtivacao categoria;
    private RegistroLog registroLog;

    public AtivacaoFornecedor() {
    }

    public AtivacaoFornecedor(String justificativa, CategoriaAtivacao categoria, RegistroLog registroLog) {
        this.justificativa = justificativa;
        this.categoria = categoria;
        this.registroLog = registroLog;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public void setJustificativa(String justificativa) {
        this.justificativa = justificativa;
    }

    public CategoriaAtivacao getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaAtivacao categoria) {
        this.categoria = categoria;
    }

    public RegistroLog getRegistroLog() {
        return registroLog;
    }

    public void setRegistroLog(RegistroLog registroLog) {
        this.registroLog = registroLog;
    }
}
