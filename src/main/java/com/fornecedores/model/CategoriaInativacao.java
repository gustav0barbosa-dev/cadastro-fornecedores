package com.fornecedores.model;

/**
 * Domínio: categorias de inativação (A4.1, RN0084, RNF0013).
 */
public class CategoriaInativacao {

    /** Identificador. */
    private Integer id;

    /** Descrição. Tam. 60. */
    private String nome;

    public CategoriaInativacao() {
    }

    public CategoriaInativacao(Integer id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
