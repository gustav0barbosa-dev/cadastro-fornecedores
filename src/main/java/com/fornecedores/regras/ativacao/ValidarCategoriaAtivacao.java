package com.fornecedores.regras.ativacao;

import java.util.List;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.dao.DominioDAO;
import com.fornecedores.exception.DadosObrigatoriosException;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoAtivacao;

/**
 * A5.1 / A5.3 / RN0085 / E4 – exige uma categoria de ativação válida.
 */
@Component
@Order(20)
public class ValidarCategoriaAtivacao implements RegraNegocio<ContextoAtivacao> {

    private final DominioDAO dominioDAO;

    public ValidarCategoriaAtivacao(DominioDAO dominioDAO) {
        this.dominioDAO = dominioDAO;
    }

    @Override
    public void aplicar(ContextoAtivacao contexto) {
        Integer categoria = contexto.getCategoria();
        if (categoria == null || dominioDAO.buscarCategoriaAtivacao(categoria).isEmpty()) {
            throw new DadosObrigatoriosException(
                    "Informe a categoria de ativação (RN0085).", List.of("categoria"));
        }
    }
}
