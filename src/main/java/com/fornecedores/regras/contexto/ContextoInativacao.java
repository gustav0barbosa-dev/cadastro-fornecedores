package com.fornecedores.regras.contexto;

import com.fornecedores.dto.MotivoStatusRequest;
import com.fornecedores.model.Fornecedor;

/**
 * Contexto das estratégias de inativação (A4 / RN0084).
 */
public class ContextoInativacao extends ContextoMudancaStatus {

    public ContextoInativacao(String codigo, Fornecedor fornecedorAtual,
                              MotivoStatusRequest motivo, String usuario) {
        super(codigo, fornecedorAtual, motivo, usuario);
    }
}
