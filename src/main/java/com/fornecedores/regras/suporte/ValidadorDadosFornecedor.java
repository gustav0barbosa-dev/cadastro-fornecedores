package com.fornecedores.regras.suporte;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.fornecedores.dao.DominioDAO;
import com.fornecedores.dto.FornecedorRequest;
import com.fornecedores.exception.DadosObrigatoriosException;
import com.fornecedores.util.TextoUtil;

/**
 * Validação dos dados cadastrais obrigatórios do fornecedor.
 *
 * <p>Implementa RN0081 (razão social, nome fantasia, CNPJ, e-mail, telefone
 * composto por tipo/DDD/número) e RN0082 (composição do endereço, com
 * complemento opcional), além dos limites de tamanho da tela 11.3 e da
 * conversão de campos numéricos (AMB-06). É reutilizada pelas estratégias de
 * inclusão e de alteração.</p>
 */
@Component
public class ValidadorDadosFornecedor {

    public void validar(FornecedorRequest request, DominioDAO dominioDAO) {
        if (request == null) {
            throw new DadosObrigatoriosException(
                    "Nenhum dado de fornecedor foi informado.", List.of("razaoSocial"));
        }

        List<String> pendentes = new ArrayList<>();

        if (invalido(request.getRazaoSocial(), 100)) {
            pendentes.add("razaoSocial");
        }
        if (invalido(request.getNomeFantasia(), 60)) {
            pendentes.add("nomeFantasia");
        }
        /* RN0083 / AMB-07: além de preenchido, o CNPJ precisa ter conteúdo
           alfanumérico após a normalização (evita valores como "..." ou "---"). */
        if (invalido(request.getCnpj(), 18)
                || TextoUtil.normalizarCnpj(request.getCnpj()) == null) {
            pendentes.add("cnpj");
        }
        if (invalido(request.getEmail(), 100)) {
            pendentes.add("email");
        }

        FornecedorRequest.TelefoneRequest telefone = request.getTelefone();
        if (telefone == null) {
            pendentes.add("tipoTelefone");
            pendentes.add("ddd");
            pendentes.add("numeroTelefone");
        } else {
            if (dominioDAO.buscarTipoTelefone(telefone.getTipoTelefone()).isEmpty()) {
                pendentes.add("tipoTelefone");
            }
            if (invalidoNumerico(telefone.getDdd(), 2)) {
                pendentes.add("ddd");
            }
            if (invalidoNumerico(telefone.getNumeroTelefone(), 9)) {
                pendentes.add("numeroTelefone");
            }
        }

        FornecedorRequest.EnderecoRequest endereco = request.getEndereco();
        if (endereco == null) {
            pendentes.add("tipoLogradouro");
            pendentes.add("logradouro");
            pendentes.add("numero");
            pendentes.add("bairro");
            pendentes.add("cep");
            pendentes.add("cidade");
            pendentes.add("estado");
            pendentes.add("pais");
        } else {
            if (dominioDAO.buscarTipoLogradouro(endereco.getTipoLogradouro()).isEmpty()) {
                pendentes.add("tipoLogradouro");
            }
            if (invalido(endereco.getLogradouro(), 100)) {
                pendentes.add("logradouro");
            }
            if (invalido(endereco.getNumero(), 10)) {
                pendentes.add("numero");
            }
            /* RN0082 / D-05 – complemento é opcional, mas, se informado, tem tamanho máximo 60. */
            if (endereco.getComplemento() != null
                    && endereco.getComplemento().trim().length() > 60) {
                pendentes.add("complemento");
            }
            if (invalido(endereco.getBairro(), 60)) {
                pendentes.add("bairro");
            }
            if (invalidoNumerico(endereco.getCep(), 8)) {
                pendentes.add("cep");
            }
            if (invalido(endereco.getCidade(), 60)) {
                pendentes.add("cidade");
            }
            if (dominioDAO.buscarEstado(endereco.getEstado()).isEmpty()) {
                pendentes.add("estado");
            }
            if (dominioDAO.buscarPais(endereco.getPais()).isEmpty()) {
                pendentes.add("pais");
            }
        }

        if (!pendentes.isEmpty()) {
            throw new DadosObrigatoriosException(
                    "Preencha os campos obrigatórios e respeite os tamanhos máximos (RN0081/RN0082).",
                    pendentes);
        }
    }

    private boolean invalido(String valor, int tamanhoMaximo) {
        return !TextoUtil.preenchido(valor) || valor.trim().length() > tamanhoMaximo;
    }

    private boolean invalidoNumerico(String valor, int tamanhoMaximo) {
        if (!TextoUtil.preenchido(valor)) {
            return true;
        }
        String limpo = valor.trim();
        return limpo.length() > tamanhoMaximo || !TextoUtil.somenteDigitos(limpo);
    }
}
