package com.fornecedores.regras.ativacao;

import java.util.List;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.fornecedores.exception.DadosObrigatoriosException;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoAtivacao;
import com.fornecedores.util.TextoUtil;

/**
 * A5.3 / RN0085 / E4 – exige a justificativa da ativação (até 255 caracteres).
 */
@Component
@Order(30)
public class ValidarJustificativaAtivacao implements RegraNegocio<ContextoAtivacao> {

    @Override
    public void aplicar(ContextoAtivacao contexto) {
        String justificativa = contexto.getJustificativa();
        if (!TextoUtil.preenchido(justificativa) || justificativa.trim().length() > 255) {
            throw new DadosObrigatoriosException(
                    "Informe a justificativa da ativação (RN0085).", List.of("justificativa"));
        }
    }
}
