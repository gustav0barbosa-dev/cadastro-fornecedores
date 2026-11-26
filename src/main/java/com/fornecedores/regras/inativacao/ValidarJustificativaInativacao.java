package com.fornecedores.regras.inativacao;

import java.util.List;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.exception.DadosObrigatoriosException;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoInativacao;
import com.fornecedores.util.TextoUtil;

/**
 * A4.3 / RN0084 / E4 – exige a justificativa da inativação (até 255 caracteres).
 */
@Component
@Order(30)
public class ValidarJustificativaInativacao implements RegraNegocio<ContextoInativacao> {

    @Override
    public void aplicar(ContextoInativacao contexto) {
        String justificativa = contexto.getJustificativa();
        if (!TextoUtil.preenchido(justificativa) || justificativa.trim().length() > 255) {
            throw new DadosObrigatoriosException(
                    "Informe a justificativa da inativação (RN0084).", List.of("justificativa"));
        }
    }
}
