package com.fornecedores.regras.inativacao;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.exception.RegraNegocioException;
import com.fornecedores.model.StatusFornecedor;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoInativacao;

/**
 * P2 / A4 – a inativação só é permitida para fornecedor com status ATIVO.
 */
@Component
@Order(10)
public class ValidarStatusPermiteInativacao implements RegraNegocio<ContextoInativacao> {

    @Override
    public void aplicar(ContextoInativacao contexto) {
        if (contexto.getFornecedorAtual().getStatus() != StatusFornecedor.ATIVO) {
            throw new RegraNegocioException(
                    "A opção Inativar só é permitida para fornecedor com status ATIVO (P2).");
        }
    }
}
