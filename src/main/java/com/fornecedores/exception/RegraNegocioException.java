package com.fornecedores.exception;

/**
 * Violação de regra de negócio do CDU01 (ex.: operação de inativação sobre
 * fornecedor já inativo). Mapeada para HTTP 422 pelo
 * {@link ApiExceptionHandler}.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
