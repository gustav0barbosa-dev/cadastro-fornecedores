package com.fornecedores.regras.inclusao;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.model.StatusFornecedor;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoInclusao;

/**
 * P8.2 / CA01 – todo fornecedor incluído nasce com status ATIVO.
 */
@Component
@Order(40)
public class DefinirStatusInicialInclusao implements RegraNegocio<ContextoInclusao> {

    @Override
    public void aplicar(ContextoInclusao contexto) {
        contexto.getFornecedor().setStatus(StatusFornecedor.ATIVO);
    }
}
