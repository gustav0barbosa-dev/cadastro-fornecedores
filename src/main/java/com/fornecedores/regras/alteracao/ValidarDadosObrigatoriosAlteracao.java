package com.fornecedores.regras.alteracao;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.dao.DominioDAO;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoAlteracao;
import com.fornecedores.regras.suporte.ValidadorDadosFornecedor;

/**
 * RN0081 / RN0082 / P6 / E1 – valida os dados obrigatórios na alteração.
 */
@Component
@Order(10)
public class ValidarDadosObrigatoriosAlteracao implements RegraNegocio<ContextoAlteracao> {

    private final ValidadorDadosFornecedor validador;
    private final DominioDAO dominioDAO;

    public ValidarDadosObrigatoriosAlteracao(ValidadorDadosFornecedor validador, DominioDAO dominioDAO) {
        this.validador = validador;
        this.dominioDAO = dominioDAO;
    }

    @Override
    public void aplicar(ContextoAlteracao contexto) {
        validador.validar(contexto.getRequisicao(), dominioDAO);
    }
}
