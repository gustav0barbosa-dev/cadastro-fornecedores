package com.fornecedores.regras.contexto;

import com.fornecedores.dto.MotivoStatusRequest;
import com.fornecedores.model.Fornecedor;

/**
 * Contexto base das operações de ativação (A5 / RN0085) e inativação
 * (A4 / RN0084). As subclasses existem para que o Spring consiga distinguir
 * as listas de estratégias de cada operação.
 */
public abstract class ContextoMudancaStatus {

    private final String codigo;
    private final Fornecedor fornecedorAtual;
    private final MotivoStatusRequest motivo;
    private final String usuario;

    protected ContextoMudancaStatus(String codigo, Fornecedor fornecedorAtual,
                                    MotivoStatusRequest motivo, String usuario) {
        this.codigo = codigo;
        this.fornecedorAtual = fornecedorAtual;
        this.motivo = motivo;
        this.usuario = usuario;
    }

    public String getCodigo() {
        return codigo;
    }

    public Fornecedor getFornecedorAtual() {
        return fornecedorAtual;
    }

    public MotivoStatusRequest getMotivo() {
        return motivo;
    }

    public Integer getCategoria() {
        return motivo == null ? null : motivo.getCategoria();
    }

    public String getJustificativa() {
        return motivo == null ? null : motivo.getJustificativa();
    }

    public String getUsuario() {
        return usuario;
    }
}
