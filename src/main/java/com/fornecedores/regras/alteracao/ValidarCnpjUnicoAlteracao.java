package com.fornecedores.regras.alteracao;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.dao.FornecedorDAO;
import com.fornecedores.exception.CnpjDuplicadoException;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoAlteracao;
import com.fornecedores.util.TextoUtil;

/**
 * RN0083 / CA03 / P7 / E2 / A3.2 – verifica a unicidade do CNPJ na alteração,
 * desconsiderando o próprio fornecedor em alteração.
 */
@Component
@Order(30)
public class ValidarCnpjUnicoAlteracao implements RegraNegocio<ContextoAlteracao> {

    private final FornecedorDAO fornecedorDAO;

    public ValidarCnpjUnicoAlteracao(FornecedorDAO fornecedorDAO) {
        this.fornecedorDAO = fornecedorDAO;
    }

    @Override
    public void aplicar(ContextoAlteracao contexto) {
        String cnpjNormalizado = TextoUtil.normalizarCnpj(contexto.getRequisicao().getCnpj());
        fornecedorDAO.buscarCodigoPorCnpjNormalizado(cnpjNormalizado, contexto.getCodigo())
                .ifPresent(codigoExistente -> {
                    throw new CnpjDuplicadoException(codigoExistente);
                });
    }
}
