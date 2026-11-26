package com.fornecedores.dto;

/**
 * Dados enviados pela tela 11.3 para inclusão (P4/P5) ou alteração (A3).
 *
 * <p>Os campos correspondem 1:1 aos elementos da tabela da tela de cadastro
 * (UC 11.3) e aos requisitos RN0081 (dados do fornecedor e telefone) e RN0082
 * (endereço). O código não é enviado na inclusão porque é gerado na persistência
 * (RNF0081 / P8.1).</p>
 */
public class FornecedorRequest {

    private String codigo;
    private String razaoSocial;
    private String nomeFantasia;
    private String cnpj;
    private String email;
    private TelefoneRequest telefone;
    private EnderecoRequest endereco;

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

    public TelefoneRequest getTelefone() {
        return telefone;
    }

    public void setTelefone(TelefoneRequest telefone) {
        this.telefone = telefone;
    }

    public EnderecoRequest getEndereco() {
        return endereco;
    }

    public void setEndereco(EnderecoRequest endereco) {
        this.endereco = endereco;
    }

    /** P4.2 / RN0081 – tipo, DDD e número do telefone. */
    public static class TelefoneRequest {
        private Integer tipoTelefone;
        private String ddd;
        private String numeroTelefone;

        public Integer getTipoTelefone() {
            return tipoTelefone;
        }

        public void setTipoTelefone(Integer tipoTelefone) {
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

    /** P4.3 / RN0082 – composição do endereço (complemento é o único campo opcional). */
    public static class EnderecoRequest {
        private Integer tipoLogradouro;
        private String logradouro;
        private String numero;
        private String complemento;
        private String bairro;
        private String cep;
        private String cidade;
        private Integer estado;
        private Integer pais;

        public Integer getTipoLogradouro() {
            return tipoLogradouro;
        }

        public void setTipoLogradouro(Integer tipoLogradouro) {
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

        public Integer getEstado() {
            return estado;
        }

        public void setEstado(Integer estado) {
            this.estado = estado;
        }

        public Integer getPais() {
            return pais;
        }

        public void setPais(Integer pais) {
            this.pais = pais;
        }
    }
}
