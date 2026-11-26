package com.fornecedores.integracao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import com.fornecedores.dao.LogDAO;
import com.fornecedores.model.TipoOperacao;

/**
 * Teste de atomicidade da inclusão.
 *
 * <p>Simula uma falha na gravação do log, que acontece depois de fornecedor,
 * telefone e endereço já terem sido inseridos. Como a fachada é
 * {@code @Transactional}, o rollback deve remover todas as linhas parciais.</p>
 */
class FornecedorRollbackIntegrationTest extends IntegracaoBase {

    @MockitoSpyBean
    private LogDAO logDAO;

    @Test
    @DisplayName("Falha no log desfaz fornecedor, telefone e endereço (sem registros parciais)")
    void deveReverterInclusaoQuandoLogFalha() throws Exception {
        doThrow(new RuntimeException("falha simulada no log"))
                .when(logDAO).inserir(anyString(), any(TipoOperacao.class),
                        any(LocalDateTime.class), anyString());

        mockMvc.perform(post("/api/fornecedores")
                        .header("X-Usuario", "teste.rollback")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FornecedorTestData.fornecedor("33.444.555/0001-81")))
                .andExpect(status().isInternalServerError());

        assertThat(contar("SELECT COUNT(*) FROM fornecedor")).isZero();
        assertThat(contar("SELECT COUNT(*) FROM telefone_fornecedor")).isZero();
        assertThat(contar("SELECT COUNT(*) FROM endereco_fornecedor")).isZero();
        assertThat(contar("SELECT COUNT(*) FROM log_fornecedor")).isZero();
    }

    private int contar(String sql) {
        Integer total = jdbc.queryForObject(sql, Integer.class);
        return total == null ? 0 : total;
    }
}
