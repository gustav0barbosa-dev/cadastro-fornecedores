package com.fornecedores.regras.inclusao;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.dao.FornecedorDAO;
import com.fornecedores.exception.CnpjDuplicadoException;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoInclusao;
import com.fornecedores.util.TextoUtil;

/**
 * RN0083 / CA03 / P7 / E2 – verifica a unicidade do CNPJ na inclusão.
 *
 * <p>A consulta considera todos os fornecedores, inclusive os INATIVOS, e
 * compara o CNPJ normalizado (sem pontuação e sem diferenciar maiúsculas). A
 * constraint única do banco continua sendo a proteção definitiva contra
 * requisições concorrentes.</p>
 */
@Component
@Order(30)
public class ValidarCnpjUnicoInclusao implements RegraNegocio<ContextoInclusao> {

    private final FornecedorDAO fornecedorDAO;

    public ValidarCnpjUnicoInclusao(FornecedorDAO fornecedorDAO) {
        this.fornecedorDAO = fornecedorDAO;
    }

    @Override
    public void aplicar(ContextoInclusao contexto) {
        String cnpjNormalizado = TextoUtil.normalizarCnpj(contexto.getRequisicao().getCnpj());
        fornecedorDAO.buscarCodigoPorCnpjNormalizado(cnpjNormalizado, null)
                .ifPresent(codigoExistente -> {
                    throw new CnpjDuplicadoException(codigoExistente);
                });
    }
}
