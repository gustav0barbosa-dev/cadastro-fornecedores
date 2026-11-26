package com.fornecedores.regras.inativacao;

import java.util.List;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.dao.DominioDAO;
import com.fornecedores.exception.DadosObrigatoriosException;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoInativacao;

/**
 * A4.1 / A4.3 / RN0084 / E4 – exige uma categoria de inativação válida.
 */
@Component
@Order(20)
public class ValidarCategoriaInativacao implements RegraNegocio<ContextoInativacao> {

    private final DominioDAO dominioDAO;

    public ValidarCategoriaInativacao(DominioDAO dominioDAO) {
        this.dominioDAO = dominioDAO;
    }

    @Override
    public void aplicar(ContextoInativacao contexto) {
        Integer categoria = contexto.getCategoria();
        if (categoria == null || dominioDAO.buscarCategoriaInativacao(categoria).isEmpty()) {
            throw new DadosObrigatoriosException(
                    "Informe a categoria de inativação (RN0084).", List.of("categoria"));
        }
    }
}
