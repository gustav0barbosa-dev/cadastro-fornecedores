package com.fornecedores.fachada;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fornecedores.dao.DominioDAO;
import com.fornecedores.dto.DominiosDTO;
import com.fornecedores.dto.OpcaoDTO;

/**
 * Fachada de leitura dos domínios do CDU01.
 *
 * <p>Os controllers conversam apenas com esta fachada; eles não conhecem o
 * {@link DominioDAO}. Requisitos: pré-condição 7.2 / RNF0013 (domínios
 * previamente cadastrados pelo script), comboboxes das telas 11.1, 11.3 e
 * 11.4 e validação das chaves estrangeiras antes da gravação.</p>
 */
@Service
public class DominioFachada {

    private final DominioDAO dominioDAO;

    public DominioFachada(DominioDAO dominioDAO) {
        this.dominioDAO = dominioDAO;
    }

    /** Carrega todos os domínios exibidos nas telas (RNF0013). */
    @Transactional(readOnly = true)
    public DominiosDTO listar() {
        DominiosDTO dto = new DominiosDTO();
        dto.setTiposTelefone(dominioDAO.listarTiposTelefone());
        dto.setTiposLogradouro(dominioDAO.listarTiposLogradouro());
        dto.setEstados(dominioDAO.listarEstados());
        dto.setPaises(dominioDAO.listarPaises());
        dto.setCategoriasInativacao(dominioDAO.listarCategoriasInativacao());
        dto.setCategoriasAtivacao(dominioDAO.listarCategoriasAtivacao());
        dto.setStatusFornecedor(List.of(
                new OpcaoDTO("ATIVO", "Ativo"),
                new OpcaoDTO("INATIVO", "Inativo"),
                new OpcaoDTO("TODOS", "Todos")));
        return dto;
    }
}
