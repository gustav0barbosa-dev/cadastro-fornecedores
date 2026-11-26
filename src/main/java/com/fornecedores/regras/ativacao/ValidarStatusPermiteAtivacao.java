package com.fornecedores.regras.ativacao;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.exception.RegraNegocioException;
import com.fornecedores.model.StatusFornecedor;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoAtivacao;

/**
 * P2 / A5 – a ativação só é permitida para fornecedor com status INATIVO.
 */
@Component
@Order(10)
public class ValidarStatusPermiteAtivacao implements RegraNegocio<ContextoAtivacao> {

    @Override
    public void aplicar(ContextoAtivacao contexto) {
        if (contexto.getFornecedorAtual().getStatus() != StatusFornecedor.INATIVO) {
            throw new RegraNegocioException(
                    "A opção Ativar só é permitida para fornecedor com status INATIVO (P2).");
        }
    }
}
