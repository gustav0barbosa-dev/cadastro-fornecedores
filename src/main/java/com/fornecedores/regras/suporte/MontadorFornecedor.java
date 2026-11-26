package com.fornecedores.regras.suporte;

import org.springframework.stereotype.Component;

import com.fornecedores.dao.DominioDAO;
import com.fornecedores.dto.FornecedorRequest;
import com.fornecedores.exception.RegraNegocioException;
import com.fornecedores.model.Endereco;
import com.fornecedores.model.Estado;
import com.fornecedores.model.Fornecedor;
import com.fornecedores.model.Pais;
import com.fornecedores.model.Telefone;
import com.fornecedores.model.TipoLogradouro;
import com.fornecedores.model.TipoTelefone;
import com.fornecedores.util.TextoUtil;

/**
 * Converte o contrato da API ({@link FornecedorRequest}) nas classes de
 * domínio do CDU01, resolvendo os objetos de domínio (tipo de telefone, tipo
 * de logradouro, estado e país) por meio do {@link DominioDAO}.
 *
 * <p>É reutilizado pelas estratégias de inclusão e de alteração. A validação
 * prévia é responsabilidade de {@link ValidadorDadosFornecedor}; por isso, os
 * domínios já chegam válidos.</p>
 */
@Component
public class MontadorFornecedor {

    public Fornecedor montar(FornecedorRequest request, DominioDAO dominioDAO) {
        TipoTelefone tipoTelefone = dominioDAO.buscarTipoTelefone(request.getTelefone().getTipoTelefone())
                .orElseThrow(() -> new RegraNegocioException("Tipo de telefone inválido."));

        FornecedorRequest.EnderecoRequest enderecoRequest = request.getEndereco();
        TipoLogradouro tipoLogradouro = dominioDAO
                .buscarTipoLogradouro(enderecoRequest.getTipoLogradouro())
                .orElseThrow(() -> new RegraNegocioException("Tipo de logradouro inválido."));
        Estado estado = dominioDAO.buscarEstado(enderecoRequest.getEstado())
                .orElseThrow(() -> new RegraNegocioException("Estado inválido."));
        Pais pais = dominioDAO.buscarPais(enderecoRequest.getPais())
                .orElseThrow(() -> new RegraNegocioException("País inválido."));

        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setRazaoSocial(request.getRazaoSocial().trim());
        fornecedor.setNomeFantasia(request.getNomeFantasia().trim());
        fornecedor.setCnpj(request.getCnpj().trim());
        fornecedor.setEmail(request.getEmail().trim());

        fornecedor.setTelefone(new Telefone(
                request.getTelefone().getDdd().trim(),
                request.getTelefone().getNumeroTelefone().trim(),
                tipoTelefone));

        fornecedor.setEndereco(new Endereco(
                enderecoRequest.getLogradouro().trim(),
                enderecoRequest.getNumero().trim(),
                TextoUtil.limpar(enderecoRequest.getComplemento()),
                enderecoRequest.getBairro().trim(),
                enderecoRequest.getCep().trim(),
                enderecoRequest.getCidade().trim(),
                tipoLogradouro,
                estado,
                pais));

        return fornecedor;
    }
}
