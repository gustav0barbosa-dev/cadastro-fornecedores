package com.fornecedores.regras.contexto;

import com.fornecedores.dto.FornecedorRequest;
import com.fornecedores.model.Fornecedor;

/**
 * Contexto compartilhado pelas estratégias de inclusão (RF0081 / P4–P8).
 *
 * <p>As regras de validação leem {@link #getRequisicao()}; a regra de montagem
 * preenche {@link #getFornecedor()}; a regra de CNPJ consulta o DAO; e a regra
 * de status define o valor inicial ATIVO (P8.2).</p>
 */
public class ContextoInclusao {

    private final FornecedorRequest requisicao;
    private final String usuario;
    private Fornecedor fornecedor;

    public ContextoInclusao(FornecedorRequest requisicao, String usuario) {
        this.requisicao = requisicao;
        this.usuario = usuario;
    }

    public FornecedorRequest getRequisicao() {
        return requisicao;
    }

    public String getUsuario() {
        return usuario;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }
}
