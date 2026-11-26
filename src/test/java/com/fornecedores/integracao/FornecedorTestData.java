package com.fornecedores.integracao;

/**
 * Corpos JSON reutilizados nos testes de integração.
 *
 * <p>Os identificadores de domínio usados são os carregados por
 * {@code dados/02_dominios_cdu01_fornecedores.sql}: tipo de telefone 1
 * (Residencial), tipo de logradouro 6 (Rua), estado 25 (SP), país 30 (Brasil),
 * categoria de inativação/ativação 1.</p>
 */
public final class FornecedorTestData {

    private FornecedorTestData() {
    }

    public static String fornecedor(String cnpj) {
        return fornecedor(cnpj, "Fornecedor de Livros LTDA", "Livraria Teste");
    }

    public static String fornecedor(String cnpj, String razaoSocial, String nomeFantasia) {
        return """
                {
                  "razaoSocial": "%s",
                  "nomeFantasia": "%s",
                  "cnpj": "%s",
                  "email": "contato@fornecedor.com.br",
                  "telefone": {
                    "tipoTelefone": 1,
                    "ddd": "11",
                    "numeroTelefone": "999999999"
                  },
                  "endereco": {
                    "tipoLogradouro": 6,
                    "logradouro": "Rua das Letras",
                    "numero": "100",
                    "complemento": "Sala 1",
                    "bairro": "Centro",
                    "cep": "01001000",
                    "cidade": "São Paulo",
                    "estado": 25,
                    "pais": 30
                  }
                }
                """.formatted(razaoSocial, nomeFantasia, cnpj);
    }

    public static String motivoInativacao() {
        return """
                {
                  "categoria": 1,
                  "justificativa": "Encerramento das atividades para teste"
                }
                """;
    }

    public static String motivoAtivacao() {
        return """
                {
                  "categoria": 1,
                  "justificativa": "Retomada do fornecimento para teste"
                }
                """;
    }
}
