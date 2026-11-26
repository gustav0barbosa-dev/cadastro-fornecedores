package com.fornecedores.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.fornecedores.dto.FornecedorDTO;
import com.fornecedores.dto.FornecedorFiltro;
import com.fornecedores.dto.FornecedorRequest;
import com.fornecedores.dto.FornecedorResumoDTO;
import com.fornecedores.dto.MotivoStatusRequest;
import com.fornecedores.fachada.FornecedorFachada;

/**
 * API REST consumida pelas telas da pasta {@code telas/}.
 *
 * <p>O controller é uma camada fina: não contém SQL nem regra de negócio.
 * Ele apenas adapta HTTP ↔ DTO e delega tudo à
 * {@link FornecedorFachada}.</p>
 *
 * <p>Cada endpoint corresponde a um passo do caso de uso:
 * consulta (P1.1–P1.3 / RF0085), consulta pontual (A2.1), inclusão (P4–P8 /
 * RF0081), alteração (A3 / RF0082), inativação (A4 / RF0083) e ativação
 * (A5 / RF0084).</p>
 *
 * <p>P3 / AMB-05: o usuário responsável é recebido no cabeçalho
 * {@code X-Usuario} (a autenticação completa está fora do escopo desta
 * entrega) e é gravado no log de transação (RNF0012).</p>
 */
@RestController
@RequestMapping("/api/fornecedores")
public class FornecedorController {

    private static final String USUARIO_PADRAO = "admin";

    private final FornecedorFachada fornecedorFachada;

    public FornecedorController(FornecedorFachada fornecedorFachada) {
        this.fornecedorFachada = fornecedorFachada;
    }

    /**
     * P1.2 / RF0085 – busca com filtros opcionais combináveis. O parâmetro
     * {@code status} aceita ATIVO, INATIVO ou TODOS (padrão da tela).
     */
    @GetMapping
    public List<FornecedorResumoDTO> buscar(
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String razaoSocial,
            @RequestParam(required = false) String nomeFantasia,
            @RequestParam(required = false) String cnpj,
            @RequestParam(required = false) String cidade,
            @RequestParam(required = false) Integer estado,
            @RequestParam(required = false) String status) {

        FornecedorFiltro filtro = new FornecedorFiltro();
        filtro.setCodigo(codigo);
        filtro.setRazaoSocial(razaoSocial);
        filtro.setNomeFantasia(nomeFantasia);
        filtro.setCnpj(cnpj);
        filtro.setCidade(cidade);
        filtro.setEstado(estado);
        filtro.setStatus(status);
        return fornecedorFachada.buscar(filtro);
    }

    /** A2.1 – consulta pontual de todos os dados do fornecedor. */
    @GetMapping("/{codigo}")
    public FornecedorDTO buscarPorCodigo(@PathVariable String codigo) {
        return fornecedorFachada.buscarPorCodigo(codigo);
    }

    /** P8 / RF0081 – inclusão. O corpo não traz o código: ele é gerado na persistência. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FornecedorDTO incluir(
            @RequestBody FornecedorRequest request,
            @RequestHeader(value = "X-Usuario", required = false, defaultValue = USUARIO_PADRAO) String usuario) {
        return fornecedorFachada.incluir(request, usuario);
    }

    /** A3 / RF0082 – alteração. O código vem da URL e não é alterado (P8.1). */
    @PutMapping("/{codigo}")
    public FornecedorDTO alterar(
            @PathVariable String codigo,
            @RequestBody FornecedorRequest request,
            @RequestHeader(value = "X-Usuario", required = false, defaultValue = USUARIO_PADRAO) String usuario) {
        return fornecedorFachada.alterar(codigo, request, usuario);
    }

    /**
     * A4 / RF0083 – inativação com categoria e justificativa (RN0084).
     *
     * <p>Aceita PATCH (semântica correta para mudança parcial de status) e
     * POST (compatibilidade com integrações antigas).</p>
     */
    @RequestMapping(value = "/{codigo}/inativar", method = {RequestMethod.PATCH, RequestMethod.POST})
    public FornecedorDTO inativar(
            @PathVariable String codigo,
            @RequestBody MotivoStatusRequest motivo,
            @RequestHeader(value = "X-Usuario", required = false, defaultValue = USUARIO_PADRAO) String usuario) {
        return fornecedorFachada.inativar(codigo, motivo, usuario);
    }

    /** A5 / RF0084 – ativação com categoria e justificativa (RN0085). */
    @RequestMapping(value = "/{codigo}/ativar", method = {RequestMethod.PATCH, RequestMethod.POST})
    public FornecedorDTO ativar(
            @PathVariable String codigo,
            @RequestBody MotivoStatusRequest motivo,
            @RequestHeader(value = "X-Usuario", required = false, defaultValue = USUARIO_PADRAO) String usuario) {
        return fornecedorFachada.ativar(codigo, motivo, usuario);
    }

    /**
     * RN0086 / CA07 – hook de elegibilidade para o futuro módulo de estoque.
     * Responde 200 com {@code elegivel=true} quando o fornecedor está ATIVO e
     * 422 quando está INATIVO.
     */
    @GetMapping("/{codigo}/elegivel-estoque")
    public Map<String, Object> verificarElegibilidadeEstoque(@PathVariable String codigo) {
        fornecedorFachada.validarFornecedorParaEstoque(codigo);
        return Map.of("codigo", codigo, "elegivel", true);
    }
}
