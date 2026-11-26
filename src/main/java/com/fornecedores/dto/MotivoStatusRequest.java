package com.fornecedores.dto;

/**
 * Corpo da requisição de inativação (A4.1/RN0084) e de ativação (A5.1/RN0085).
 * Categoria e justificativa são obrigatórias (CA06 / E4).
 */
public class MotivoStatusRequest {

    /** Identificador da categoria no respectivo domínio (id_categoria_inativacao ou id_categoria_ativacao). */
    private Integer categoria;

    /** Justificativa (tam. 255). */
    private String justificativa;

    public Integer getCategoria() {
        return categoria;
    }

    public void setCategoria(Integer categoria) {
        this.categoria = categoria;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public void setJustificativa(String justificativa) {
        this.justificativa = justificativa;
    }
}
