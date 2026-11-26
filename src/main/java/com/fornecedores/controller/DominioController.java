package com.fornecedores.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fornecedores.dto.DominiosDTO;
import com.fornecedores.fachada.DominioFachada;

/**
 * Disponibiliza os domínios do script de implantação para as telas
 * (pré-condição 7.2 / RNF0013): tipos de telefone, tipos de logradouro,
 * estados, países, categorias de inativação/ativação e opções de status.
 *
 * <p>O controller não acessa DAO: delega à {@link DominioFachada}.</p>
 */
@RestController
@RequestMapping("/api/dominios")
public class DominioController {

    private final DominioFachada dominioFachada;

    public DominioController(DominioFachada dominioFachada) {
        this.dominioFachada = dominioFachada;
    }

    @GetMapping
    public DominiosDTO listar() {
        return dominioFachada.listar();
    }
}
