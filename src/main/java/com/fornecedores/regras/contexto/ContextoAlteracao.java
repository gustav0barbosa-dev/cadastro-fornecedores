package com.fornecedores.regras.contexto;

import com.fornecedores.dto.FornecedorRequest;
import com.fornecedores.model.Fornecedor;

/**
 * Contexto compartilhado pelas estratégias de alteração (RF0082 / A3).
 *
 * <p>{@link #getFornecedorAtual()} contém os dados carregados antes da
 * alteração (usados no log e para preservar o status) e
 * {@link #getFornecedor()} contém o modelo que será persistido.</p>
 */
public class ContextoAlteracao {

    private final String codigo;
    private final FornecedorRequest requisicao;
    private final Fornecedor fornecedorAtual;
    private final String usuario;
    private Fornecedor fornecedor;

    public ContextoAlteracao(String codigo, FornecedorRequest requisicao,
                             Fornecedor fornecedorAtual, String usuario) {
        this.codigo = codigo;
        this.requisicao = requisicao;
        this.fornecedorAtual = fornecedorAtual;
        this.usuario = usuario;
    }

    public String getCodigo() {
        return codigo;
    }

    public FornecedorRequest getRequisicao() {
        return requisicao;
    }

    public Fornecedor getFornecedorAtual() {
        return fornecedorAtual;
    }

    public String getUsuario() {
        return usuario;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }
}
