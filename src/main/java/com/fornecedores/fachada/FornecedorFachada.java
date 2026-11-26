package com.fornecedores.fachada;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fornecedores.dao.EnderecoDAO;
import com.fornecedores.dao.FornecedorDAO;
import com.fornecedores.dao.LogDAO;
import com.fornecedores.dao.TelefoneDAO;
import com.fornecedores.dto.FornecedorDTO;
import com.fornecedores.dto.FornecedorFiltro;
import com.fornecedores.dto.FornecedorRequest;
import com.fornecedores.dto.FornecedorResumoDTO;
import com.fornecedores.dto.MotivoStatusRequest;
import com.fornecedores.exception.FornecedorNaoEncontradoException;
import com.fornecedores.exception.RegraNegocioException;
import com.fornecedores.model.DadoAlterado;
import com.fornecedores.model.Fornecedor;
import com.fornecedores.model.StatusFornecedor;
import com.fornecedores.model.TipoOperacao;
import com.fornecedores.regras.RegraNegocio;
import com.fornecedores.regras.contexto.ContextoAlteracao;
import com.fornecedores.regras.contexto.ContextoAtivacao;
import com.fornecedores.regras.contexto.ContextoInativacao;
import com.fornecedores.regras.contexto.ContextoInclusao;
import com.fornecedores.regras.estoque.ValidarFornecedorAtivoParaEstoque;
import com.fornecedores.util.TextoUtil;

/**
 * Fachada do CDU01 – Manter Cadastro de Fornecedores.
 *
 * <p>É o ponto único de entrada da camada de negócio. O controller não
 * conhece DAOs nem regras: ele apenas chama esta fachada. A fachada:</p>
 * <ul>
 *   <li>executa as estratégias ({@link RegraNegocio}) na ordem definida por
 *       {@code @Order};</li>
 *   <li>coordena os DAOs de fornecedor, telefone, endereço e log;</li>
 *   <li>garante que inclusão, alteração, inativação e ativação sejam
 *       atômicas ({@code @Transactional});</li>
 *   <li>converte o modelo de domínio para os DTOs da API.</li>
 * </ul>
 *
 * <p>Para acrescentar uma regra nova (por exemplo, validar os dígitos
 * verificadores do CNPJ), basta criar um {@code @Component} que implemente
 * {@code RegraNegocio<ContextoInclusao>} e/ou
 * {@code RegraNegocio<ContextoAlteracao>}. Nenhuma alteração é necessária
 * nesta classe, no controller ou nos DAOs.</p>
 */
@Service
public class FornecedorFachada {

    private static final List<String> STATUS_VALIDOS = List.of("ATIVO", "INATIVO", "TODOS");

    private final FornecedorDAO fornecedorDAO;
    private final TelefoneDAO telefoneDAO;
    private final EnderecoDAO enderecoDAO;
    private final LogDAO logDAO;

    private final List<RegraNegocio<ContextoInclusao>> regrasInclusao;
    private final List<RegraNegocio<ContextoAlteracao>> regrasAlteracao;
    private final List<RegraNegocio<ContextoInativacao>> regrasInativacao;
    private final List<RegraNegocio<ContextoAtivacao>> regrasAtivacao;
    private final ValidarFornecedorAtivoParaEstoque regraEstoque;

    public FornecedorFachada(FornecedorDAO fornecedorDAO,
                             TelefoneDAO telefoneDAO,
                             EnderecoDAO enderecoDAO,
                             LogDAO logDAO,
                             List<RegraNegocio<ContextoInclusao>> regrasInclusao,
                             List<RegraNegocio<ContextoAlteracao>> regrasAlteracao,
                             List<RegraNegocio<ContextoInativacao>> regrasInativacao,
                             List<RegraNegocio<ContextoAtivacao>> regrasAtivacao,
                             ValidarFornecedorAtivoParaEstoque regraEstoque) {
        this.fornecedorDAO = fornecedorDAO;
        this.telefoneDAO = telefoneDAO;
        this.enderecoDAO = enderecoDAO;
        this.logDAO = logDAO;
        this.regrasInclusao = regrasInclusao;
        this.regrasAlteracao = regrasAlteracao;
        this.regrasInativacao = regrasInativacao;
        this.regrasAtivacao = regrasAtivacao;
        this.regraEstoque = regraEstoque;
    }

    /** P1.1 / RF0085 / CA04 – consulta com qualquer combinação de filtros. */
    @Transactional(readOnly = true)
    public List<FornecedorResumoDTO> buscar(FornecedorFiltro filtro) {
        normalizarStatusBusca(filtro);
        return fornecedorDAO.buscar(filtro);
    }

    /** A2.1 – consulta pontual usada por visualizar, alterar, inativar e ativar. */
    @Transactional(readOnly = true)
    public FornecedorDTO buscarPorCodigo(String codigo) {
        return paraDTO(exigirFornecedor(codigo));
    }

    /** RF0081 / P4–P8 – inclusão de fornecedor. */
    @Transactional
    public FornecedorDTO incluir(FornecedorRequest request, String usuario) {
        ContextoInclusao contexto = new ContextoInclusao(request, usuario);
        regrasInclusao.forEach(regra -> regra.aplicar(contexto));

        Fornecedor fornecedor = contexto.getFornecedor();
        String codigo = fornecedorDAO.inserir(fornecedor);
        fornecedor.setCodigo(codigo);

        /* RN0081 / RN0082 – telefone e endereço na mesma transação (D-02). */
        telefoneDAO.inserir(codigo, fornecedor.getTelefone());
        enderecoDAO.inserir(codigo, fornecedor.getEndereco());

        /* P8.3 / RNF0012 / CA08 – data, hora, usuário e dados gravados. */
        registrarInclusao(codigo, usuario, fornecedor);

        return paraDTO(exigirFornecedor(codigo));
    }

    /** RF0082 / A3 – alteração dos dados cadastrais, preservando o status (P8.2). */
    @Transactional
    public FornecedorDTO alterar(String codigo, FornecedorRequest request, String usuario) {
        Fornecedor atual = exigirFornecedor(codigo);
        ContextoAlteracao contexto = new ContextoAlteracao(codigo, request, atual, usuario);
        regrasAlteracao.forEach(regra -> regra.aplicar(contexto));

        Fornecedor fornecedor = contexto.getFornecedor();
        Map<String, String> antes = mapearValores(atual);

        fornecedorDAO.atualizar(fornecedor);
        telefoneDAO.atualizar(codigo, fornecedor.getTelefone());
        enderecoDAO.atualizar(codigo, fornecedor.getEndereco());

        registrarAlteracao(codigo, usuario, antes, mapearValores(fornecedor));

        return paraDTO(exigirFornecedor(codigo));
    }

    /** RF0083 / A4 – inativação (somente fornecedor ATIVO – P2). */
    @Transactional
    public FornecedorDTO inativar(String codigo, MotivoStatusRequest motivo, String usuario) {
        Fornecedor atual = exigirFornecedor(codigo);
        ContextoInativacao contexto = new ContextoInativacao(codigo, atual, motivo, usuario);
        regrasInativacao.forEach(regra -> regra.aplicar(contexto));

        fornecedorDAO.atualizarStatus(codigo, StatusFornecedor.INATIVO);
        registrarMudancaStatus(codigo, TipoOperacao.INATIVACAO, usuario,
                StatusFornecedor.ATIVO, StatusFornecedor.INATIVO,
                motivo.getCategoria(), motivo.getJustificativa().trim());

        return paraDTO(exigirFornecedor(codigo));
    }

    /** RF0084 / A5 – ativação (somente fornecedor INATIVO – P2). */
    @Transactional
    public FornecedorDTO ativar(String codigo, MotivoStatusRequest motivo, String usuario) {
        Fornecedor atual = exigirFornecedor(codigo);
        ContextoAtivacao contexto = new ContextoAtivacao(codigo, atual, motivo, usuario);
        regrasAtivacao.forEach(regra -> regra.aplicar(contexto));

        fornecedorDAO.atualizarStatus(codigo, StatusFornecedor.ATIVO);
        registrarMudancaStatus(codigo, TipoOperacao.ATIVACAO, usuario,
                StatusFornecedor.INATIVO, StatusFornecedor.ATIVO,
                motivo.getCategoria(), motivo.getJustificativa().trim());

        return paraDTO(exigirFornecedor(codigo));
    }

    /**
     * RN0086 / CA07 – hook para o futuro módulo de entrada em estoque.
     *
     * <p>O módulo de estoque não faz parte deste CDU; esta operação permite
     * que ele reutilize a regra sem duplicá-la. Lança
     * {@link RegraNegocioException} (HTTP 422) quando o fornecedor não está
     * ATIVO.</p>
     */
    @Transactional(readOnly = true)
    public void validarFornecedorParaEstoque(String codigo) {
        regraEstoque.aplicar(exigirFornecedor(codigo));
    }

    // ---------------------------------------------------------------------
    // Apoio
    // ---------------------------------------------------------------------

    private void normalizarStatusBusca(FornecedorFiltro filtro) {
        if (!TextoUtil.preenchido(filtro.getStatus())) {
            filtro.setStatus(null);
            return;
        }
        String status = filtro.getStatus().trim().toUpperCase(Locale.ROOT);
        if (!STATUS_VALIDOS.contains(status)) {
            throw new RegraNegocioException("Status de busca inválido. Use ATIVO, INATIVO ou TODOS.");
        }
        filtro.setStatus("TODOS".equals(status) ? null : status);
    }

    private Fornecedor exigirFornecedor(String codigo) {
        if (!TextoUtil.preenchido(codigo)) {
            throw new FornecedorNaoEncontradoException("Código do fornecedor não informado.");
        }
        return fornecedorDAO.buscarPorCodigo(codigo.trim())
                .orElseThrow(() -> new FornecedorNaoEncontradoException(
                        "Fornecedor " + codigo + " não encontrado."));
    }

    private void registrarInclusao(String codigo, String usuario, Fornecedor fornecedor) {
        long idLog = logDAO.inserir(codigo, TipoOperacao.INCLUSAO, LocalDateTime.now(), usuario);
        logDAO.inserirDadosAlterados(idLog, diferencas(Map.of(), mapearValores(fornecedor)));
    }

    private void registrarAlteracao(String codigo, String usuario,
                                    Map<String, String> antes, Map<String, String> depois) {
        long idLog = logDAO.inserir(codigo, TipoOperacao.ALTERACAO, LocalDateTime.now(), usuario);
        logDAO.inserirDadosAlterados(idLog, diferencas(antes, depois));
    }

    private void registrarMudancaStatus(String codigo, TipoOperacao operacao, String usuario,
                                        StatusFornecedor anterior, StatusFornecedor novo,
                                        Integer idCategoria, String justificativa) {
        long idLog = logDAO.inserir(codigo, operacao, LocalDateTime.now(), usuario);

        List<DadoAlterado> dados = new ArrayList<>();
        dados.add(new DadoAlterado("status", anterior.name(), novo.name()));
        logDAO.inserirDadosAlterados(idLog, dados);

        if (operacao == TipoOperacao.INATIVACAO) {
            logDAO.inserirInativacao(idLog, idCategoria, justificativa);
        } else if (operacao == TipoOperacao.ATIVACAO) {
            logDAO.inserirAtivacao(idLog, idCategoria, justificativa);
        }
    }

    /**
     * Compara os mapas campo→valor e devolve apenas as diferenças.
     * Usa {@link LinkedHashMap}/{@link LinkedHashSet} para manter a ordem
     * determinística dos registros no log.
     */
    private List<DadoAlterado> diferencas(Map<String, String> antes, Map<String, String> depois) {
        Set<String> campos = new LinkedHashSet<>();
        campos.addAll(antes.keySet());
        campos.addAll(depois.keySet());

        List<DadoAlterado> alterados = new ArrayList<>();
        for (String campo : campos) {
            String valorAnterior = antes.get(campo);
            String valorNovo = depois.get(campo);
            if (!Objects.equals(valorAnterior, valorNovo)) {
                alterados.add(new DadoAlterado(campo, valorAnterior, valorNovo));
            }
        }
        return alterados;
    }

    private FornecedorDTO paraDTO(Fornecedor fornecedor) {
        FornecedorDTO dto = new FornecedorDTO();
        dto.setCodigo(fornecedor.getCodigo());
        dto.setRazaoSocial(fornecedor.getRazaoSocial());
        dto.setNomeFantasia(fornecedor.getNomeFantasia());
        dto.setCnpj(fornecedor.getCnpj());
        dto.setEmail(fornecedor.getEmail());
        dto.setStatus(fornecedor.getStatus().name());

        FornecedorDTO.TelefoneDTO telefone = new FornecedorDTO.TelefoneDTO();
        telefone.setTipoTelefone(fornecedor.getTelefone().getTipoTelefone());
        telefone.setDdd(fornecedor.getTelefone().getDdd());
        telefone.setNumeroTelefone(fornecedor.getTelefone().getNumeroTelefone());
        dto.setTelefone(telefone);

        FornecedorDTO.EnderecoDTO endereco = new FornecedorDTO.EnderecoDTO();
        endereco.setTipoLogradouro(fornecedor.getEndereco().getTipoLogradouro());
        endereco.setLogradouro(fornecedor.getEndereco().getLogradouro());
        endereco.setNumero(fornecedor.getEndereco().getNumero());
        endereco.setComplemento(fornecedor.getEndereco().getComplemento());
        endereco.setBairro(fornecedor.getEndereco().getBairro());
        endereco.setCep(fornecedor.getEndereco().getCep());
        endereco.setCidade(fornecedor.getEndereco().getCidade());
        endereco.setEstado(fornecedor.getEndereco().getEstado());
        endereco.setPais(fornecedor.getEndereco().getPais());
        dto.setEndereco(endereco);

        return dto;
    }

    /**
     * RNF0012 – representação campo→valor usada para calcular os dados
     * alterados (um registro por campo, D-07). Os nomes correspondem aos
     * atributos do modelo e às colunas do banco (matriz de rastreabilidade).
     */
    private Map<String, String> mapearValores(Fornecedor fornecedor) {
        Map<String, String> valores = new LinkedHashMap<>();
        valores.put("codigo", fornecedor.getCodigo());
        valores.put("razaoSocial", fornecedor.getRazaoSocial());
        valores.put("nomeFantasia", fornecedor.getNomeFantasia());
        valores.put("cnpj", fornecedor.getCnpj());
        valores.put("email", fornecedor.getEmail());
        valores.put("status", fornecedor.getStatus() != null ? fornecedor.getStatus().name() : null);
        if (fornecedor.getTelefone() != null) {
            valores.put("telefone.tipo", fornecedor.getTelefone().getTipoTelefone() != null
                    ? fornecedor.getTelefone().getTipoTelefone().getNome() : null);
            valores.put("telefone.ddd", fornecedor.getTelefone().getDdd());
            valores.put("telefone.numero", fornecedor.getTelefone().getNumeroTelefone());
        }
        if (fornecedor.getEndereco() != null) {
            valores.put("endereco.tipoLogradouro", fornecedor.getEndereco().getTipoLogradouro() != null
                    ? fornecedor.getEndereco().getTipoLogradouro().getNome() : null);
            valores.put("endereco.logradouro", fornecedor.getEndereco().getLogradouro());
            valores.put("endereco.numero", fornecedor.getEndereco().getNumero());
            valores.put("endereco.complemento", fornecedor.getEndereco().getComplemento());
            valores.put("endereco.bairro", fornecedor.getEndereco().getBairro());
            valores.put("endereco.cep", fornecedor.getEndereco().getCep());
            valores.put("endereco.cidade", fornecedor.getEndereco().getCidade());
            valores.put("endereco.estado", fornecedor.getEndereco().getEstado() != null
                    ? fornecedor.getEndereco().getEstado().getSigla() : null);
            valores.put("endereco.pais", fornecedor.getEndereco().getPais() != null
                    ? fornecedor.getEndereco().getPais().getNome() : null);
        }
        return valores;
    }
}
