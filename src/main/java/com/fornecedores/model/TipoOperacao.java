package com.fornecedores.model;

/**
 * Tipo de operação registrada no log (CA08). O nome da constante é o valor gravado em log_fornecedor.operacao.
 */
public enum TipoOperacao {
    /** Inclusão de fornecedor (P8). */
    INCLUSAO,
    /** Alteração de dados cadastrais (A3). */
    ALTERACAO,
    /** Inativação (A4). */
    INATIVACAO,
    /** Ativação (A5). */
    ATIVACAO
}
