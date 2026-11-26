package com.fornecedores.regras.alteracao;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.dao.DominioDAO;
import com.fornecedores.model.Fornecedor;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoAlteracao;
import com.fornecedores.regras.suporte.MontadorFornecedor;

/**
 * Prepara o modelo de domínio da alteração, mantendo o código informado na URL
 * (o código nunca é gerado novamente – P8.1).
 */
@Component
@Order(20)
public class MontarFornecedorAlteracao implements RegraNegocio<ContextoAlteracao> {

    private final MontadorFornecedor montador;
    private final DominioDAO dominioDAO;

    public MontarFornecedorAlteracao(MontadorFornecedor montador, DominioDAO dominioDAO) {
        this.montador = montador;
        this.dominioDAO = dominioDAO;
    }

    @Override
    public void aplicar(ContextoAlteracao contexto) {
        Fornecedor fornecedor = montador.montar(contexto.getRequisicao(), dominioDAO);
        fornecedor.setCodigo(contexto.getCodigo());
        contexto.setFornecedor(fornecedor);
    }
}
