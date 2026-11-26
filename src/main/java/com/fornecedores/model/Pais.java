package com.fornecedores.model;

/**
 * Domínio: países (UC 7.2, RNF0013).
 */
public class Pais {

    /** Identificador. */
    private Integer id;

    /** Nome. Tam. 60. */
    private String nome;

    public Pais() {
    }

    public Pais(Integer id, String nome) {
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
