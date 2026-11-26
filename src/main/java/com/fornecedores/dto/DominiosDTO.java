package com.fornecedores.dto;

import java.util.List;

import com.fornecedores.model.CategoriaAtivacao;
import com.fornecedores.model.CategoriaInativacao;
import com.fornecedores.model.Estado;
import com.fornecedores.model.Pais;
import com.fornecedores.model.TipoLogradouro;
import com.fornecedores.model.TipoTelefone;

/**
 * Domínios carregados pelo script {@code 02_dominios_cdu01_fornecedores.sql}
 * (pré-condição 7.2 / RNF0013).
 *
 * <p>Alimenta os comboboxes das telas 11.1 (Estado), 11.3 (tipo de telefone,
 * tipo de logradouro, estado e país) e 11.4 (categorias de inativação e de
 * ativação – A4.1/RN0084 e A5.1/RN0085).</p>
 */
public class DominiosDTO {

    private List<TipoTelefone> tiposTelefone;
    private List<TipoLogradouro> tiposLogradouro;
    private List<Estado> estados;
    private List<Pais> paises;
    private List<CategoriaInativacao> categoriasInativacao;
    private List<CategoriaAtivacao> categoriasAtivacao;

    /**
     * Opções de status da busca (ATIVO, INATIVO e TODOS). Não é uma tabela de
     * domínio (D-03), mas é devolvida pela API para que o front-end não
     * mantenha valores fixos (RNF0013).
     */
    private List<OpcaoDTO> statusFornecedor;

    public List<TipoTelefone> getTiposTelefone() {
        return tiposTelefone;
    }

    public void setTiposTelefone(List<TipoTelefone> tiposTelefone) {
        this.tiposTelefone = tiposTelefone;
    }

    public List<TipoLogradouro> getTiposLogradouro() {
        return tiposLogradouro;
    }

    public void setTiposLogradouro(List<TipoLogradouro> tiposLogradouro) {
        this.tiposLogradouro = tiposLogradouro;
    }

    public List<Estado> getEstados() {
        return estados;
    }

    public void setEstados(List<Estado> estados) {
        this.estados = estados;
    }

    public List<Pais> getPaises() {
        return paises;
    }

    public void setPaises(List<Pais> paises) {
        this.paises = paises;
    }

    public List<CategoriaInativacao> getCategoriasInativacao() {
        return categoriasInativacao;
    }

    public void setCategoriasInativacao(List<CategoriaInativacao> categoriasInativacao) {
        this.categoriasInativacao = categoriasInativacao;
    }

    public List<CategoriaAtivacao> getCategoriasAtivacao() {
        return categoriasAtivacao;
    }

    public void setCategoriasAtivacao(List<CategoriaAtivacao> categoriasAtivacao) {
        this.categoriasAtivacao = categoriasAtivacao;
    }

    public List<OpcaoDTO> getStatusFornecedor() {
        return statusFornecedor;
    }

    public void setStatusFornecedor(List<OpcaoDTO> statusFornecedor) {
        this.statusFornecedor = statusFornecedor;
    }
}
