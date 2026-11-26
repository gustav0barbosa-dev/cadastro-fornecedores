package com.fornecedores.exception;

/**
 * Fluxo de exceção E2 (CNPJ já cadastrado – P7 / RN0083 / CA03).
 * Informa o código do fornecedor existente, conforme a mensagem exigida
 * pelo caso de uso.
 */
public class CnpjDuplicadoException extends RuntimeException {

    private final String codigoExistente;

    public CnpjDuplicadoException(String codigoExistente) {
        super("O CNPJ informado já está cadastrado para o fornecedor " + codigoExistente + " (RN0083).");
        this.codigoExistente = codigoExistente;
    }

    public String getCodigoExistente() {
        return codigoExistente;
    }
}
