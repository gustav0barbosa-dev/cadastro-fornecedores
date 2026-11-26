package com.fornecedores.regras.alteracao;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoAlteracao;

/**
 * P8.2 / A3 – a alteração de dados cadastrais não muda o status atual do
 * fornecedor. Um fornecedor INATIVO continua INATIVO após a alteração.
 */
@Component
@Order(40)
public class PreservarStatusAlteracao implements RegraNegocio<ContextoAlteracao> {

    @Override
    public void aplicar(ContextoAlteracao contexto) {
        contexto.getFornecedor().setStatus(contexto.getFornecedorAtual().getStatus());
    }
}
