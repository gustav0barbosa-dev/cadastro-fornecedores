package com.fornecedores.exception;

/**
 * Fornecedor inexistente para o código informado (A2.1). Mapeada para HTTP 404.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
