package com.fornecedores.exception;

/**
 * Fornecedor inexistente para o código informado (A2.1).
 *
 * <p>Especialização de {@link RecursoNaoEncontradoException} para deixar
 * explícito o recurso ausente. É mapeada para HTTP 404 pelo
 * {@link ApiExceptionHandler}.</p>
 */
public class FornecedorNaoEncontradoException extends RecursoNaoEncontradoException {

    public FornecedorNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
