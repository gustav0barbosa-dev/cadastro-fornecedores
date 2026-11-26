package com.fornecedores.regras.inclusao;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.dao.DominioDAO;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoInclusao;
import com.fornecedores.regras.suporte.MontadorFornecedor;

/**
 * Prepara o modelo de domínio que será persistido na inclusão. Executa depois
 * das validações de dados e antes das regras que consultam o banco.
 */
@Component
@Order(20)
public class MontarFornecedorInclusao implements RegraNegocio<ContextoInclusao> {

    private final MontadorFornecedor montador;
    private final DominioDAO dominioDAO;

    public MontarFornecedorInclusao(MontadorFornecedor montador, DominioDAO dominioDAO) {
        this.montador = montador;
        this.dominioDAO = dominioDAO;
    }

    @Override
    public void aplicar(ContextoInclusao contexto) {
        contexto.setFornecedor(montador.montar(contexto.getRequisicao(), dominioDAO));
    }
}
