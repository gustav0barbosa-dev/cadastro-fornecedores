package com.fornecedores.model;

/**
 * Domínio: tipos de logradouro (UC 7.2, RNF0013).
 */
public class TipoLogradouro {

    private Integer id;
    private String nome;

    public TipoLogradouro() {
    }

    public TipoLogradouro(Integer id, String nome) {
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
