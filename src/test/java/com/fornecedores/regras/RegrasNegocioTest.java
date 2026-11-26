package com.fornecedores.regras;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fornecedores.dao.DominioDAO;
import com.fornecedores.dao.FornecedorDAO;
import com.fornecedores.dto.FornecedorRequest;
import com.fornecedores.dto.MotivoStatusRequest;
import com.fornecedores.exception.CnpjDuplicadoException;
import com.fornecedores.exception.DadosObrigatoriosException;
import com.fornecedores.exception.RegraNegocioException;
import com.fornecedores.model.CategoriaInativacao;
import com.fornecedores.model.Fornecedor;
import com.fornecedores.model.StatusFornecedor;
import com.fornecedores.regras.alteracao.PreservarStatusAlteracao;
import com.fornecedores.regras.contexto.ContextoAlteracao;
import com.fornecedores.regras.contexto.ContextoAtivacao;
import com.fornecedores.regras.contexto.ContextoInativacao;
import com.fornecedores.regras.contexto.ContextoInclusao;
import com.fornecedores.regras.estoque.ValidarFornecedorAtivoParaEstoque;
import com.fornecedores.regras.inativacao.ValidarCategoriaInativacao;
import com.fornecedores.regras.inativacao.ValidarJustificativaInativacao;
import com.fornecedores.regras.inclusao.DefinirStatusInicialInclusao;
import com.fornecedores.regras.inclusao.ValidarCnpjUnicoInclusao;
import com.fornecedores.regras.inclusao.ValidarDadosObrigatoriosInclusao;
import com.fornecedores.regras.suporte.ValidadorDadosFornecedor;

/**
 * Testes unitários das estratégias (padrão Strategy) do CDU01.
 * Não dependem de Spring nem de banco.
 */
class RegrasNegocioTest {

    @Test
    @DisplayName("Inclusão define status inicial ATIVO (P8.2)")
    void inclusaoDefineStatusAtivo() {
        ContextoInclusao contexto = new ContextoInclusao(new FornecedorRequest(), "teste");
        Fornecedor fornecedor = new Fornecedor();
        contexto.setFornecedor(fornecedor);

        new DefinirStatusInicialInclusao().aplicar(contexto);

        assertThat(fornecedor.getStatus()).isEqualTo(StatusFornecedor.ATIVO);
    }

    @Test
    @DisplayName("CNPJ já cadastrado lança CnpjDuplicadoException (E2/RN0083)")
    void cnpjDuplicadoNaInclusao() {
        FornecedorDAO dao = mock(FornecedorDAO.class);
        when(dao.buscarCodigoPorCnpjNormalizado("11222333000181", null))
                .thenReturn(Optional.of("FOR0000001"));

        FornecedorRequest request = new FornecedorRequest();
        request.setCnpj("11.222.333/0001-81");
        ContextoInclusao contexto = new ContextoInclusao(request, "teste");

        assertThatThrownBy(() -> new ValidarCnpjUnicoInclusao(dao).aplicar(contexto))
                .isInstanceOf(CnpjDuplicadoException.class)
                .hasMessageContaining("FOR0000001");
    }

    @Test
    @DisplayName("Validação de dados obrigatórios é delegada ao validador (E1)")
    void validacaoDadosObrigatoriosDelegada() {
        ValidadorDadosFornecedor validador = mock(ValidadorDadosFornecedor.class);
        DominioDAO dominioDAO = mock(DominioDAO.class);
        FornecedorRequest request = new FornecedorRequest();
        org.mockito.Mockito.doThrow(new DadosObrigatoriosException("pendente", List.of("razaoSocial")))
                .when(validador).validar(request, dominioDAO);

        ContextoInclusao contexto = new ContextoInclusao(request, "teste");

        assertThatThrownBy(() -> new ValidarDadosObrigatoriosInclusao(validador, dominioDAO).aplicar(contexto))
                .isInstanceOf(DadosObrigatoriosException.class);
    }

    @Test
    @DisplayName("Alteração preserva o status atual (P8.2)")
    void alteracaoPreservaStatus() {
        Fornecedor atual = new Fornecedor();
        atual.setStatus(StatusFornecedor.INATIVO);
        Fornecedor novo = new Fornecedor();
        novo.setStatus(StatusFornecedor.ATIVO);

        ContextoAlteracao contexto = new ContextoAlteracao("FOR0000001", new FornecedorRequest(), atual, "teste");
        contexto.setFornecedor(novo);

        new PreservarStatusAlteracao().aplicar(contexto);

        assertThat(novo.getStatus()).isEqualTo(StatusFornecedor.INATIVO);
    }

    @Test
    @DisplayName("Ativação só é permitida para fornecedor INATIVO (P2)")
    void ativacaoExigeStatusInativo() {
        Fornecedor ativo = new Fornecedor();
        ativo.setStatus(StatusFornecedor.ATIVO);
        MotivoStatusRequest motivo = new MotivoStatusRequest();
        motivo.setCategoria(1);
        motivo.setJustificativa("teste");

        ContextoAtivacao contexto = new ContextoAtivacao("FOR0000001", ativo, motivo, "teste");

        assertThatThrownBy(() -> new com.fornecedores.regras.ativacao.ValidarStatusPermiteAtivacao()
                .aplicar(contexto))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("INATIVO");
    }

    @Test
    @DisplayName("Inativação exige categoria válida e justificativa (RN0084/E4)")
    void inativacaoExigeCategoriaEJustificativa() {
        DominioDAO dominioDAO = mock(DominioDAO.class);
        when(dominioDAO.buscarCategoriaInativacao(99)).thenReturn(Optional.empty());
        when(dominioDAO.buscarCategoriaInativacao(1))
                .thenReturn(Optional.of(new CategoriaInativacao(1, "Outros")));

        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setStatus(StatusFornecedor.ATIVO);
        MotivoStatusRequest motivo = new MotivoStatusRequest();
        motivo.setCategoria(99);
        motivo.setJustificativa("teste");

        ContextoInativacao contexto = new ContextoInativacao("FOR0000001", fornecedor, motivo, "teste");

        assertThatThrownBy(() -> new ValidarCategoriaInativacao(dominioDAO).aplicar(contexto))
                .isInstanceOf(DadosObrigatoriosException.class);

        motivo.setCategoria(1);
        assertThatCode(() -> new ValidarCategoriaInativacao(dominioDAO).aplicar(contexto))
                .doesNotThrowAnyException();

        motivo.setJustificativa("   ");
        assertThatThrownBy(() -> new ValidarJustificativaInativacao().aplicar(contexto))
                .isInstanceOf(DadosObrigatoriosException.class);

        motivo.setJustificativa("Motivo válido");
        assertThatCode(() -> new ValidarJustificativaInativacao().aplicar(contexto))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("RN0086: fornecedor INATIVO não pode entrar em estoque")
    void estoqueExigeFornecedorAtivo() {
        ValidarFornecedorAtivoParaEstoque regra = new ValidarFornecedorAtivoParaEstoque();

        Fornecedor ativo = new Fornecedor();
        ativo.setStatus(StatusFornecedor.ATIVO);
        assertThatCode(() -> regra.aplicar(ativo)).doesNotThrowAnyException();

        Fornecedor inativo = new Fornecedor();
        inativo.setStatus(StatusFornecedor.INATIVO);
        assertThatThrownBy(() -> regra.aplicar(inativo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("RN0086");
    }
}
