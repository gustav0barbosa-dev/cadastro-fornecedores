package com.fornecedores.model;

/**
 * Status do fornecedor (P8.2). O nome da constante é o valor gravado na coluna fornecedor.status.
 */
public enum StatusFornecedor {
    /** Pode ser informado em entradas em estoque (RN0086). */
    ATIVO,
    /** Não pode ser informado em novas entradas em estoque (RN0086, CA07). */
    INATIVO
}
