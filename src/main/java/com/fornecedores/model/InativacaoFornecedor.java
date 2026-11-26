package com.fornecedores.model;

/**
 * Categoria e justificativa de uma inativação (A4.4, RN0084).
 */
public class InativacaoFornecedor {

    private String justificativa;
    private CategoriaInativacao categoria;
    private RegistroLog registroLog;

    public InativacaoFornecedor() {
    }

    public InativacaoFornecedor(String justificativa, CategoriaInativacao categoria, RegistroLog registroLog) {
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

    public CategoriaInativacao getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaInativacao categoria) {
        this.categoria = categoria;
    }

    public RegistroLog getRegistroLog() {
        return registroLog;
    }

    public void setRegistroLog(RegistroLog registroLog) {
        this.registroLog = registroLog;
    }
}
