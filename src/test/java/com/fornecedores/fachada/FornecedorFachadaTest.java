package com.fornecedores.fachada;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fornecedores.dao.EnderecoDAO;
import com.fornecedores.dao.FornecedorDAO;
import com.fornecedores.dao.LogDAO;
import com.fornecedores.dao.TelefoneDAO;
import com.fornecedores.dto.FornecedorDTO;
import com.fornecedores.dto.FornecedorFiltro;
import com.fornecedores.dto.FornecedorRequest;
import com.fornecedores.dto.MotivoStatusRequest;
import com.fornecedores.exception.RegraNegocioException;
import com.fornecedores.model.Endereco;
import com.fornecedores.model.Estado;
import com.fornecedores.model.Fornecedor;
import com.fornecedores.model.Pais;
import com.fornecedores.model.StatusFornecedor;
import com.fornecedores.model.Telefone;
import com.fornecedores.model.TipoLogradouro;
import com.fornecedores.model.TipoOperacao;
import com.fornecedores.model.TipoTelefone;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoAlteracao;
import com.fornecedores.regras.contexto.ContextoAtivacao;
import com.fornecedores.regras.contexto.ContextoInativacao;
import com.fornecedores.regras.contexto.ContextoInclusao;
import com.fornecedores.regras.estoque.ValidarFornecedorAtivoParaEstoque;

/**
 * Testes unitários da coordenação da fachada (sem Spring e sem banco).
 */
class FornecedorFachadaTest {

    private final FornecedorDAO fornecedorDAO = mock(FornecedorDAO.class);
    private final TelefoneDAO telefoneDAO = mock(TelefoneDAO.class);
    private final EnderecoDAO enderecoDAO = mock(EnderecoDAO.class);
    private final LogDAO logDAO = mock(LogDAO.class);

    @Test
    @DisplayName("Inclusão executa regras, grava as três tabelas e registra log")
    void inclusaoCoordenaRegrasEDaos() {
        AtomicReference<Fornecedor> referencia = new AtomicReference<>();
        RegraNegocio<ContextoInclusao> montar = contexto -> {
            Fornecedor fornecedor = fornecedorCompleto();
            fornecedor.setStatus(StatusFornecedor.ATIVO);
            referencia.set(fornecedor);
            contexto.setFornecedor(fornecedor);
        };

        when(fornecedorDAO.inserir(any(Fornecedor.class))).thenAnswer(invocacao -> {
            Fornecedor fornecedor = invocacao.getArgument(0);
            fornecedor.setCodigo("FOR0000001");
            return "FOR0000001";
        });
        when(fornecedorDAO.buscarPorCodigo("FOR0000001"))
                .thenAnswer(invocacao -> Optional.of(referencia.get()));

        FornecedorFachada fachada = fachada(List.of(montar), List.of(), List.of(), List.of());

        FornecedorDTO dto = fachada.incluir(new FornecedorRequest(), "teste");

        assertThat(dto.getCodigo()).isEqualTo("FOR0000001");
        verify(telefoneDAO).inserir(eq("FOR0000001"), any(Telefone.class));
        verify(enderecoDAO).inserir(eq("FOR0000001"), any(Endereco.class));
        verify(logDAO).inserir(eq("FOR0000001"), eq(TipoOperacao.INCLUSAO), any(), eq("teste"));
        verify(logDAO).inserirDadosAlterados(anyLong(), any());
    }

    @Test
    @DisplayName("Inativação atualiza status e grava categoria/justificativa")
    void inativacaoAtualizaStatusERegistraMotivo() {
        Fornecedor atual = fornecedorCompleto();
        atual.setCodigo("FOR0000001");
        atual.setStatus(StatusFornecedor.ATIVO);
        when(fornecedorDAO.buscarPorCodigo("FOR0000001")).thenReturn(Optional.of(atual));

        MotivoStatusRequest motivo = new MotivoStatusRequest();
        motivo.setCategoria(1);
        motivo.setJustificativa("  Encerramento  ");

        FornecedorFachada fachada = fachada(List.of(), List.of(), List.of(), List.of());
        fachada.inativar("FOR0000001", motivo, "teste");

        verify(fornecedorDAO).atualizarStatus("FOR0000001", StatusFornecedor.INATIVO);
        verify(logDAO).inserir(eq("FOR0000001"), eq(TipoOperacao.INATIVACAO),
                any(java.time.LocalDateTime.class), eq("teste"));
        verify(logDAO).inserirInativacao(anyLong(), eq(1), eq("Encerramento"));
    }

    @Test
    @DisplayName("Busca normaliza TODOS para ausência de filtro")
    void buscaNormalizaStatusTodos() {
        FornecedorFiltro filtro = new FornecedorFiltro();
        filtro.setStatus("todos");

        FornecedorFachada fachada = fachada(List.of(), List.of(), List.of(), List.of());
        fachada.buscar(filtro);

        assertThat(filtro.getStatus()).isNull();
        verify(fornecedorDAO).buscar(filtro);
    }

    @Test
    @DisplayName("RN0086 é aplicada pela fachada para o módulo de estoque")
    void validarEstoqueUsaRegraRn0086() {
        Fornecedor inativo = fornecedorCompleto();
        inativo.setCodigo("FOR0000001");
        inativo.setStatus(StatusFornecedor.INATIVO);
        when(fornecedorDAO.buscarPorCodigo("FOR0000001")).thenReturn(Optional.of(inativo));

        FornecedorFachada fachada = fachada(List.of(), List.of(), List.of(), List.of());

        assertThatThrownBy(() -> fachada.validarFornecedorParaEstoque("FOR0000001"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN0086");
    }

    // ------------------------------------------------------------------
    // Apoio
    // ------------------------------------------------------------------

    private FornecedorFachada fachada(List<RegraNegocio<ContextoInclusao>> inclusao,
                                      List<RegraNegocio<ContextoAlteracao>> alteracao,
                                      List<RegraNegocio<ContextoInativacao>> inativacao,
                                      List<RegraNegocio<ContextoAtivacao>> ativacao) {
        return new FornecedorFachada(fornecedorDAO, telefoneDAO, enderecoDAO, logDAO,
                inclusao, alteracao, inativacao, ativacao,
                new ValidarFornecedorAtivoParaEstoque());
    }

    private Fornecedor fornecedorCompleto() {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setRazaoSocial("Fornecedor de Livros LTDA");
        fornecedor.setNomeFantasia("Livraria Teste");
        fornecedor.setCnpj("11.222.333/0001-81");
        fornecedor.setEmail("contato@fornecedor.com.br");
        fornecedor.setTelefone(new Telefone("11", "999999999",
                new TipoTelefone(1, "Residencial")));
        fornecedor.setEndereco(new Endereco("Rua das Letras", "100", "Sala 1",
                "Centro", "01001000", "São Paulo",
                new TipoLogradouro(6, "Rua"),
                new Estado(25, "SP", "São Paulo"),
                new Pais(30, "Brasil")));
        return fornecedor;
    }
}
