package com.fornecedores.dto;

/**
 * Opção genérica de combobox devolvida pela API (id + rótulo).
 *
 * <p>Usada, por exemplo, para as opções de status da busca (11.1). Assim como
 * os demais domínios (RNF0013), as opções são fornecidas pelo back-end e o
 * front-end não mantém uma lista fixa.</p>
 */
public class OpcaoDTO {

    private String id;
    private String nome;

    public OpcaoDTO() {
    }

    public OpcaoDTO(String id, String nome) {
        this.id = id;
        this.nome = nome;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
