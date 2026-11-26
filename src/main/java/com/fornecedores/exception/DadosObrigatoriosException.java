package com.fornecedores.exception;

import java.util.List;

/**
 * Fluxo de exceção E1 (dados obrigatórios não preenchidos – P6 / RN0081 /
 * RN0082) e E4 (categoria ou justificativa não informada – A4.3 / A5.3 /
 * CA06). Carrega a lista de campos pendentes exibida na tela.
 */
public class DadosObrigatoriosException extends RuntimeException {

    private final List<String> campos;

    public DadosObrigatoriosException(String mensagem, List<String> campos) {
        super(mensagem);
        this.campos = campos;
    }

    public List<String> getCampos() {
        return campos;
    }
}
