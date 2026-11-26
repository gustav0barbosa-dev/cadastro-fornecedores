package com.fornecedores.exception;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.fornecedores.dto.ErroResponse;

/**
 * Tratamento centralizado das exceções da API, traduzindo as regras do CDU01
 * em respostas HTTP com mensagens exibíveis pelas telas.
 *
 * <p>Mapa de status:</p>
 * <ul>
 *   <li>400 – dados obrigatórios/inválidos (E1/E4), parâmetro ou JSON inválido;</li>
 *   <li>404 – fornecedor inexistente (A2.1);</li>
 *   <li>409 – CNPJ duplicado (E2/RN0083) ou exclusão proibida (UC 3);</li>
 *   <li>422 – violação de regra de negócio (P2, RN0086);</li>
 *   <li>500 – falha inesperada, sem expor detalhes internos.</li>
 * </ul>
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionHandler.class);

    /** E1 / E4 – campos obrigatórios pendentes. */
    @ExceptionHandler(DadosObrigatoriosException.class)
    public ResponseEntity<ErroResponse> tratarDadosObrigatorios(DadosObrigatoriosException ex) {
        ErroResponse erro = new ErroResponse("DADOS_OBRIGATORIOS", ex.getMessage());
        erro.setCampos(ex.getCampos());
        return ResponseEntity.badRequest().body(erro);
    }

    /** E2 – CNPJ já cadastrado, indicando o código do fornecedor existente (CA03). */
    @ExceptionHandler(CnpjDuplicadoException.class)
    public ResponseEntity<ErroResponse> tratarCnpjDuplicado(CnpjDuplicadoException ex) {
        ErroResponse erro = new ErroResponse("CNPJ_DUPLICADO", ex.getMessage());
        erro.setCodigoExistente(ex.getCodigoExistente());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(erro);
    }

    /** A2.1 – fornecedor não encontrado. */
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResponse> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErroResponse("NAO_ENCONTRADO", ex.getMessage()));
    }

    /** P2 / RN0086 – regra de negócio violada. */
    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResponse> tratarRegraNegocio(RegraNegocioException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErroResponse("REGRA_NEGOCIO", ex.getMessage()));
    }

    /**
     * Violações de restrição do banco que escapam da validação da aplicação
     * (por exemplo, corrida entre duas inclusões com o mesmo CNPJ ou o gatilho
     * diferido de telefone/endereço).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResponse> tratarIntegridade(DataIntegrityViolationException ex) {
        String detalhe = ex.getMostSpecificCause() != null
                ? ex.getMostSpecificCause().getMessage()
                : ex.getMessage();
        String texto = detalhe == null ? "" : detalhe;

        if (texto.contains("uk_fornecedor_cnpj")
                || texto.contains("ux_fornecedor_cnpj_normalizado")) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErroResponse("CNPJ_DUPLICADO",
                            "O CNPJ informado já está cadastrado (RN0083)."));
        }

        if (texto.contains("fn_bloqueia_exclusao")
                || texto.contains("sem_exclusao")) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErroResponse("EXCLUSAO_PROIBIDA",
                            "O fornecedor não é excluído da base: deve ser inativado (UC 3)."));
        }

        if (texto.contains("RN0081") || texto.contains("RN0082")
                || texto.contains("trg_fornecedor_exige_telefone_e_endereco")) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(new ErroResponse("DADOS_OBRIGATORIOS",
                            "O fornecedor deve possuir telefone e endereço (RN0081/RN0082)."));
        }

        if (texto.contains("ck_")) {
            return ResponseEntity.badRequest()
                    .body(new ErroResponse("DADOS_INVALIDOS",
                            "Um ou mais dados violam as restrições do banco."));
        }

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErroResponse("INTEGRIDADE",
                        "Operação não permitida pela integridade do banco de dados."));
    }

    /** Parâmetro de busca com tipo inválido (ex.: estado não numérico) – P1.1. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroResponse> tratarParametroInvalido(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest().body(new ErroResponse("PARAMETRO_INVALIDO",
                "Parâmetro '" + ex.getName() + "' com valor inválido."));
    }

    /** Parâmetro obrigatório ausente na query string. */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroResponse> tratarParametroAusente(MissingServletRequestParameterException ex) {
        return ResponseEntity.badRequest().body(new ErroResponse("PARAMETRO_OBRIGATORIO",
                "Parâmetro '" + ex.getParameterName() + "' é obrigatório."));
    }

    /** Corpo JSON ausente ou malformado. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErroResponse> tratarCorpoInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(new ErroResponse("REQUISICAO_INVALIDA",
                "Corpo da requisição ausente ou inválido."));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErroResponse> tratarArgumentoInvalido(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(new ErroResponse("REQUISICAO_INVALIDA", ex.getMessage()));
    }

    /**
     * Rede de segurança: qualquer exceção não tratada vira 500 sem expor
     * stack trace ou detalhes internos do banco.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErroResponse> tratarErroInesperado(Exception ex) {
        LOG.error("Erro inesperado ao processar requisição da API", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErroResponse("ERRO_INTERNO",
                        "Não foi possível concluir a operação. Tente novamente mais tarde."));
    }
}
