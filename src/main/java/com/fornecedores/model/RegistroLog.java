package com.fornecedores.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Registro de data, hora e usuário responsável por uma operação de escrita sobre o fornecedor (RNF0012, CA08, P8.3).
 */
public class RegistroLog {

    private Long id;
    private LocalDateTime dataHora;
    private String usuario;
    private Fornecedor fornecedor;

    private TipoOperacao operacao;

    /** Dados alterados pela operação (RNF0012). */
    private List<DadoAlterado> dadosAlterados;

    public RegistroLog() {
        this.dadosAlterados = new ArrayList<>();
    }

    public RegistroLog(Long id, LocalDateTime dataHora, String usuario, Fornecedor fornecedor, TipoOperacao operacao, List<DadoAlterado> dadosAlterados) {
        this.id = id;
        this.dataHora = dataHora;
        this.usuario = usuario;
        this.fornecedor = fornecedor;
        this.operacao = operacao;
        this.dadosAlterados = dadosAlterados;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }

    public TipoOperacao getOperacao() {
        return operacao;
    }

    public void setOperacao(TipoOperacao operacao) {
        this.operacao = operacao;
    }

    public List<DadoAlterado> getDadosAlterados() {
        return dadosAlterados;
    }

    public void setDadosAlterados(List<DadoAlterado> dadosAlterados) {
        this.dadosAlterados = dadosAlterados;
    }
}
