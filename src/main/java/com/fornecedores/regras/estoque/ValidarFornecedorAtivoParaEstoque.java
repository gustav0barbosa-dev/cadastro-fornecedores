package com.fornecedores.regras.estoque;

import org.springframework.stereotype.Component;

import com.fornecedores.exception.RegraNegocioException;
import com.fornecedores.model.Fornecedor;
import com.fornecedores.model.StatusFornecedor;
import com.fornecedores.regras.RegraNegocio;

/**
 * RN0086 / CA07 – somente fornecedores com status ATIVO podem ser informados
 * em operações de entrada em estoque.
 *
 * <p>O módulo de estoque não faz parte deste CDU. Esta estratégia implementa a
 * condição de negócio e é exposta pela Fachada para que o futuro módulo de
 * entrada em estoque possa reutilizá-la sem duplicar a regra.</p>
 */
@Component
public class ValidarFornecedorAtivoParaEstoque implements RegraNegocio<Fornecedor> {

    @Override
    public void aplicar(Fornecedor fornecedor) {
        if (fornecedor.getStatus() != StatusFornecedor.ATIVO) {
            throw new RegraNegocioException(
                    "Somente fornecedores com status ATIVO podem ser informados em entrada em estoque (RN0086).");
        }
    }
}
