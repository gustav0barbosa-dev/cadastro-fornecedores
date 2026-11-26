package com.fornecedores.regras.contexto;

import com.fornecedores.dto.MotivoStatusRequest;
import com.fornecedores.model.Fornecedor;

/**
 * Contexto das estratégias de ativação (A5 / RN0085).
 */
public class ContextoAtivacao extends ContextoMudancaStatus {

    public ContextoAtivacao(String codigo, Fornecedor fornecedorAtual,
                            MotivoStatusRequest motivo, String usuario) {
        super(codigo, fornecedorAtual, motivo, usuario);
    }
}
