package com.fornecedores.integracao;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Helper dos testes de integração.
 *
 * <p>Verifica se o PostgreSQL de teste está acessível. Quando está, aplica o
 * DDL e os domínios caso a tabela {@code fornecedor} ainda não exista. Assim,
 * um banco vazio (recém-criado) já fica pronto para os testes.</p>
 *
 * <p>Usado por {@code @EnabledIf("com.fornecedores.integracao.BancoDisponivel#disponivel")}.
 * Se o banco não estiver acessível, os testes de integração são ignorados e o
 * build continua válido (os testes unitários continuam rodando).</p>
 */
public final class BancoDisponivel {

    private static final String URL_PADRAO = "jdbc:postgresql://localhost:5432/fornecedores_teste";
    private static final String USUARIO_PADRAO = "postgres";
    private static final String SENHA_PADRAO = "gust@v09";

    private BancoDisponivel() {
    }

    public static boolean disponivel() {
        String url = env("TEST_DB_URL", URL_PADRAO);
        String usuario = env("TEST_DB_USER", USUARIO_PADRAO);
        String senha = env("TEST_DB_PASSWORD", SENHA_PADRAO);

        try (Connection conexao = DriverManager.getConnection(url, usuario, senha)) {
            if (!tabelaExiste(conexao)) {
                executarScript(conexao, "dados/01_ddl_cdu01_fornecedores.sql");
                executarScript(conexao, "dados/02_dominios_cdu01_fornecedores.sql");
            }
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    private static boolean tabelaExiste(Connection conexao) throws Exception {
        try (Statement st = conexao.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT to_regclass('public.fornecedor') IS NOT NULL")) {
            return rs.next() && rs.getBoolean(1);
        }
    }

    /**
     * Executa o arquivo inteiro em uma única chamada. O driver JDBC do
     * PostgreSQL aceita múltiplos comandos separados por ponto e vírgula,
     * inclusive corpos de função com {@code $$}.
     */
    private static void executarScript(Connection conexao, String caminho) throws Exception {
        String sql = Files.readString(Path.of(caminho), StandardCharsets.UTF_8);
        try (Statement st = conexao.createStatement()) {
            st.execute(sql);
        }
    }

    private static String env(String nome, String padrao) {
        String valor = System.getenv(nome);
        return valor == null || valor.isBlank() ? padrao : valor;
    }
}
