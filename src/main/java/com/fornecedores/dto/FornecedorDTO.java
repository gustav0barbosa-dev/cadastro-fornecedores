package com.fornecedores.dto;

import com.fornecedores.model.Estado;
import com.fornecedores.model.Pais;
import com.fornecedores.model.TipoLogradouro;
import com.fornecedores.model.TipoTelefone;

/**
 * Dados completos de um fornecedor devolvidos na consulta pontual (A2.1) e
 * usados na visualização (A1) e na alteração (A3).
 *
 * <p>Requisitos atendidos: P4.1, P4.2, P4.3, RN0081, RN0082 e P3 (o usuário é
 * tratado pelo cabeçalho da requisição, não é atributo do fornecedor).</p>
 */
public class FornecedorDTO {

    /** RNF0081 – código único gerado na persistência. */
    private String codigo;
    private String razaoSocial;
    private String nomeFantasia;
    private String cnpj;
    private String email;

    /** P8.2 / A1.1 – status ATIVO ou INATIVO. */
    private String status;

    private TelefoneDTO telefone;
    private EnderecoDTO endereco;

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getNomeFantasia() {
        return nomeFantasia;
    }

    public void setNomeFantasia(String nomeFantasia) {
        this.nomeFantasia = nomeFantasia;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public TelefoneDTO getTelefone() {
        return telefone;
    }

    public void setTelefone(TelefoneDTO telefone) {
        this.telefone = telefone;
    }

    public EnderecoDTO getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoDTO endereco) {
        this.endereco = endereco;
    }

    /** P4.2 / RN0081 – telefone com o domínio completo para preencher o combobox. */
    public static class TelefoneDTO {
        private TipoTelefone tipoTelefone;
        private String ddd;
        private String numeroTelefone;

        public TipoTelefone getTipoTelefone() {
            return tipoTelefone;
        }

        public void setTipoTelefone(TipoTelefone tipoTelefone) {
            this.tipoTelefone = tipoTelefone;
        }

        public String getDdd() {
            return ddd;
        }

        public void setDdd(String ddd) {
            this.ddd = ddd;
        }

        public String getNumeroTelefone() {
            return numeroTelefone;
        }

        public void setNumeroTelefone(String numeroTelefone) {
            this.numeroTelefone = numeroTelefone;
        }
    }

    /** P4.3 / RN0082 – endereço com os domínios completos (tipo, estado e país). */
    public static class EnderecoDTO {
        private TipoLogradouro tipoLogradouro;
        private String logradouro;
        private String numero;
        private String complemento;
        private String bairro;
        private String cep;
        private String cidade;
        private Estado estado;
        private Pais pais;

        public TipoLogradouro getTipoLogradouro() {
            return tipoLogradouro;
        }

        public void setTipoLogradouro(TipoLogradouro tipoLogradouro) {
            this.tipoLogradouro = tipoLogradouro;
        }

        public String getLogradouro() {
            return logradouro;
        }

        public void setLogradouro(String logradouro) {
            this.logradouro = logradouro;
        }

        public String getNumero() {
            return numero;
        }

        public void setNumero(String numero) {
            this.numero = numero;
        }

        public String getComplemento() {
            return complemento;
        }

        public void setComplemento(String complemento) {
            this.complemento = complemento;
        }

        public String getBairro() {
            return bairro;
        }

        public void setBairro(String bairro) {
            this.bairro = bairro;
        }

        public String getCep() {
            return cep;
        }

        public void setCep(String cep) {
            this.cep = cep;
        }

        public String getCidade() {
            return cidade;
        }

        public void setCidade(String cidade) {
            this.cidade = cidade;
        }

        public Estado getEstado() {
            return estado;
        }

        public void setEstado(Estado estado) {
            this.estado = estado;
        }

        public Pais getPais() {
            return pais;
        }

        public void setPais(Pais pais) {
            this.pais = pais;
        }
    }
}
