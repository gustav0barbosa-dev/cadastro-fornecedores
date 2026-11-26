package com.fornecedores.dto;

import java.util.List;

/**
 * Resposta padronizada de erro da API.
 *
 * <p>Atende aos fluxos de exceção do caso de uso:
 * E1 (dados obrigatórios – lista em {@code campos}),
 * E2 (CNPJ já cadastrado – {@code codigoExistente}) e
 * E4 (categoria/justificativa não informada – lista em {@code campos}).</p>
 */
public class ErroResponse {

    private String erro;
    private String mensagem;
    private List<String> campos;
    private String codigoExistente;

    public ErroResponse() {
    }

    public ErroResponse(String erro, String mensagem) {
        this.erro = erro;
        this.mensagem = mensagem;
    }

    public String getErro() {
        return erro;
    }

    public void setErro(String erro) {
        this.erro = erro;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public List<String> getCampos() {
        return campos;
    }

    public void setCampos(List<String> campos) {
        this.campos = campos;
    }

    public String getCodigoExistente() {
        return codigoExistente;
    }

    public void setCodigoExistente(String codigoExistente) {
        this.codigoExistente = codigoExistente;
    }
}
