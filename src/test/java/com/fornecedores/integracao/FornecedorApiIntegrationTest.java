package com.fornecedores.integracao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

/**
 * Testes de integração da API REST com PostgreSQL real.
 *
 * <p>Cobrem inclusão, validação (E1), unicidade do CNPJ inclusive com
 * fornecedor inativo (E2/RN0083), consulta, alteração com preservação de
 * status (P8.2), inativação/ativação (RN0084/RN0085), log (RNF0012),
 * RN0086 e desempenho da busca (RNF0011).</p>
 */
class FornecedorApiIntegrationTest extends IntegracaoBase {

    private static final String CNPJ_FORMATADO = "11.222.333/0001-81";
    private static final String CNPJ_NORMALIZADO = "11222333000181";

    @Test
    @DisplayName("Inclusão gera código pela sequência, grava telefone/endereço e registra log")
    void deveIncluirFornecedorComCodigoGeradoEGravarLog() throws Exception {
        String codigo = incluir(CNPJ_FORMATADO);

        assertThat(codigo).matches("FOR\\d{7}");
        assertThat(contar("SELECT COUNT(*) FROM fornecedor WHERE codigo = ?", codigo)).isEqualTo(1);
        assertThat(contar("SELECT COUNT(*) FROM telefone_fornecedor WHERE cod_fornecedor = ?", codigo)).isEqualTo(1);
        assertThat(contar("SELECT COUNT(*) FROM endereco_fornecedor WHERE cod_fornecedor = ?", codigo)).isEqualTo(1);

        assertThat(contar("SELECT COUNT(*) FROM log_fornecedor WHERE cod_fornecedor = ? AND operacao = 'INCLUSAO'",
                codigo)).isEqualTo(1);
        assertThat(contar("""
                SELECT COUNT(*) FROM log_fornecedor_dado_alterado d
                  JOIN log_fornecedor l ON l.id_log = d.id_log
                 WHERE l.cod_fornecedor = ? AND l.operacao = 'INCLUSAO'
                """, codigo)).isGreaterThan(5);
    }

    @Test
    @DisplayName("Dados obrigatórios ausentes retornam 400 com a lista de campos (E1/RN0081)")
    void deveRejeitarDadosObrigatorios() throws Exception {
        mockMvc.perform(post("/api/fornecedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "razaoSocial": "",
                                  "nomeFantasia": "",
                                  "cnpj": "",
                                  "email": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("DADOS_OBRIGATORIOS"))
                .andExpect(jsonPath("$.campos").isArray())
                .andExpect(jsonPath("$.campos").isNotEmpty());
    }

    @Test
    @DisplayName("CNPJ duplicado é rejeitado mesmo quando o fornecedor existente está INATIVO (E2/RN0083)")
    void deveRejeitarCnpjDuplicadoInclusiveInativo() throws Exception {
        String codigo = incluir(CNPJ_FORMATADO);

        mockMvc.perform(patch("/api/fornecedores/{codigo}/inativar", codigo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FornecedorTestData.motivoInativacao()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));

        mockMvc.perform(post("/api/fornecedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FornecedorTestData.fornecedor(CNPJ_NORMALIZADO,
                                "Outro Fornecedor LTDA", "Outro Nome")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("CNPJ_DUPLICADO"))
                .andExpect(jsonPath("$.codigoExistente").value(codigo));
    }

    @Test
    @DisplayName("Alteração preserva o status atual do fornecedor (P8.2/A3)")
    void deveAlterarPreservandoStatus() throws Exception {
        String codigo = incluir(CNPJ_FORMATADO);

        mockMvc.perform(patch("/api/fornecedores/{codigo}/inativar", codigo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FornecedorTestData.motivoInativacao()))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/fornecedores/{codigo}", codigo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FornecedorTestData.fornecedor(CNPJ_FORMATADO,
                                "Fornecedor Alterado LTDA", "Nome Alterado")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.razaoSocial").value("Fornecedor Alterado LTDA"))
                .andExpect(jsonPath("$.status").value("INATIVO"));

        mockMvc.perform(get("/api/fornecedores/{codigo}", codigo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo").value(codigo))
                .andExpect(jsonPath("$.nomeFantasia").value("Nome Alterado"))
                .andExpect(jsonPath("$.status").value("INATIVO"));

        assertThat(contar("""
                SELECT COUNT(*) FROM log_fornecedor
                 WHERE cod_fornecedor = ? AND operacao = 'ALTERACAO'
                """, codigo)).isEqualTo(1);
    }

    @Test
    @DisplayName("Inativação e ativação gravam categoria, justificativa e log (RN0084/RN0085)")
    void deveInativarEAtivarComHistorico() throws Exception {
        String codigo = incluir(CNPJ_FORMATADO);

        mockMvc.perform(patch("/api/fornecedores/{codigo}/inativar", codigo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FornecedorTestData.motivoInativacao()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));

        assertThat(contar("""
                SELECT COUNT(*) FROM inativacao_fornecedor i
                  JOIN log_fornecedor l ON l.id_log = i.id_log
                 WHERE l.cod_fornecedor = ?
                """, codigo)).isEqualTo(1);

        mockMvc.perform(patch("/api/fornecedores/{codigo}/ativar", codigo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FornecedorTestData.motivoAtivacao()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ATIVO"));

        assertThat(contar("""
                SELECT COUNT(*) FROM ativacao_fornecedor a
                  JOIN log_fornecedor l ON l.id_log = a.id_log
                 WHERE l.cod_fornecedor = ?
                """, codigo)).isEqualTo(1);

        assertThat(contar("""
                SELECT COUNT(*) FROM log_fornecedor
                 WHERE cod_fornecedor = ? AND operacao IN ('INATIVACAO', 'ATIVACAO')
                """, codigo)).isEqualTo(2);
    }

    @Test
    @DisplayName("Consulta com filtros combinados e status retorna o resultado esperado (P1.1/CA04)")
    void deveFiltrarPorStatusECidade() throws Exception {
        String ativo = incluir(CNPJ_FORMATADO);
        String inativo = incluir("22.333.444/0001-81", "Fornecedor Dois LTDA", "Dois");

        mockMvc.perform(patch("/api/fornecedores/{codigo}/inativar", inativo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FornecedorTestData.motivoInativacao()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/fornecedores").param("status", "ATIVO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].codigo").value(ativo));

        mockMvc.perform(get("/api/fornecedores").param("status", "INATIVO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].codigo").value(inativo));

        mockMvc.perform(get("/api/fornecedores")
                        .param("status", "TODOS")
                        .param("cidade", "São Paulo")
                        .param("razaoSocial", "Fornecedor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    @DisplayName("Fornecedor inexistente retorna 404 (A2.1)")
    void deveRetornar404ParaFornecedorInexistente() throws Exception {
        mockMvc.perform(get("/api/fornecedores/{codigo}", "FOR9999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("NAO_ENCONTRADO"));
    }

    @Test
    @DisplayName("RN0086: apenas fornecedor ATIVO é elegível para entrada em estoque")
    void deveValidarElegibilidadeParaEstoque() throws Exception {
        String codigo = incluir(CNPJ_FORMATADO);

        mockMvc.perform(get("/api/fornecedores/{codigo}/elegivel-estoque", codigo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.elegivel").value(true));

        mockMvc.perform(patch("/api/fornecedores/{codigo}/inativar", codigo)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FornecedorTestData.motivoInativacao()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/fornecedores/{codigo}/elegivel-estoque", codigo))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.erro").value("REGRA_NEGOCIO"));
    }

    @Test
    @DisplayName("Domínios são servidos pela API, inclusive as opções de status (RNF0013)")
    void deveServirDominiosPelaApi() throws Exception {
        mockMvc.perform(get("/api/dominios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tiposTelefone").isArray())
                .andExpect(jsonPath("$.estados").isArray())
                .andExpect(jsonPath("$.statusFornecedor.length()").value(3))
                .andExpect(jsonPath("$.statusFornecedor[0].id").value("ATIVO"));
    }

    @Test
    @DisplayName("Status de busca inválido retorna 422 (P1.1)")
    void deveRejeitarStatusDeBuscaInvalido() throws Exception {
        mockMvc.perform(get("/api/fornecedores").param("status", "XYZ"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.erro").value("REGRA_NEGOCIO"));
    }

    @Test
    @DisplayName("Busca responde em menos de 1 segundo (RNF0011)")
    void deveResponderBuscaEmMenosDeUmSegundo() throws Exception {
        for (int i = 0; i < 20; i++) {
            incluir(String.format("%02d.333.444/0001-81", i + 1),
                    "Fornecedor " + i + " LTDA", "Fantasia " + i);
        }

        long inicio = System.nanoTime();
        mockMvc.perform(get("/api/fornecedores")
                        .param("razaoSocial", "Fornecedor")
                        .param("status", "TODOS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(20));
        long duracaoMs = (System.nanoTime() - inicio) / 1_000_000;

        assertThat(duracaoMs)
                .as("RNF0011: consulta deve responder em até 1 segundo")
                .isLessThan(1000);
    }

    // ------------------------------------------------------------------
    // Apoio
    // ------------------------------------------------------------------

    private String incluir(String cnpj) throws Exception {
        return incluir(cnpj, "Fornecedor de Livros LTDA", "Livraria Teste");
    }

    private String incluir(String cnpj, String razaoSocial, String nomeFantasia) throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/fornecedores")
                        .header("X-Usuario", "teste.integracao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FornecedorTestData.fornecedor(cnpj, razaoSocial, nomeFantasia)))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(resultado.getResponse().getContentAsString(StandardCharsets.UTF_8), "$.codigo");
    }

    private int contar(String sql, Object... parametros) {
        Integer total = jdbc.queryForObject(sql, Integer.class, parametros);
        return total == null ? 0 : total;
    }
}
