package com.fornecedores.model;

/**
 * Domínio: tipos de telefone (UC 7.2, RNF0013).
 */
public class TipoTelefone {

    private Integer id;
    private String nome;

    public TipoTelefone() {
    }

    public TipoTelefone(Integer id, String nome) {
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
