package com.fornecedores.model;
/**
 * Domínio: categorias de ativação (A5.1, RN0085, RNF0013).
 */
public class CategoriaAtivacao {

    private Integer id;
    private String nome;

    public CategoriaAtivacao() {
    }

    public CategoriaAtivacao(Integer id, String nome) {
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
