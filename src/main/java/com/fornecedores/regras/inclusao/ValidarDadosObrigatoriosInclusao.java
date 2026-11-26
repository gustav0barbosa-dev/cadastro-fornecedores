package com.fornecedores.regras.inclusao;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.dao.DominioDAO;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoInclusao;
import com.fornecedores.regras.suporte.ValidadorDadosFornecedor;

/**
 * RN0081 / RN0082 / P6 / E1 – valida os dados obrigatórios antes de qualquer
 * gravação na inclusão.
 */
@Component
@Order(10)
public class ValidarDadosObrigatoriosInclusao implements RegraNegocio<ContextoInclusao> {

    private final ValidadorDadosFornecedor validador;
    private final DominioDAO dominioDAO;

    public ValidarDadosObrigatoriosInclusao(ValidadorDadosFornecedor validador, DominioDAO dominioDAO) {
        this.validador = validador;
        this.dominioDAO = dominioDAO;
    }

    @Override
    public void aplicar(ContextoInclusao contexto) {
        validador.validar(contexto.getRequisicao(), dominioDAO);
    }
}
