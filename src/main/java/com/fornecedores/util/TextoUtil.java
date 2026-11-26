package com.fornecedores.util;

import java.text.Normalizer;

/**
 * Utilitários de texto usados nas regras de negócio do CDU01.
 *
 * <p>Requisitos atendidos: RN0083 / CA03 / AMB-07 (comparação de CNPJ sem
 * pontuação e sem diferenciar maiúsculas de minúsculas) e RN0081 / RN0082 /
 * CA02 (texto em branco não conta como preenchido, D-05).</p>
 */
public final class TextoUtil {

    private TextoUtil() {
        // classe utilitária
    }

    /** RN0081/RN0082/D-05: considera preenchido somente quando há caracteres não brancos. */
    public static boolean preenchido(String valor) {
        return valor != null && !valor.trim().isEmpty();
    }

    /** Remove espaços das extremidades; devolve {@code null} para texto vazio. */
    public static String limpar(String valor) {
        if (valor == null) {
            return null;
        }
        String limpo = valor.trim();
        return limpo.isEmpty() ? null : limpo;
    }

    /**
     * RN0083 / AMB-07 / D-10: normaliza o CNPJ para comparação de unicidade.
     * Remove acentos, pontuação (pontos, barra, hífen) e converte para maiúsculas,
     * reproduzindo o índice {@code ux_fornecedor_cnpj_normalizado} do DDL.
     */
    public static String normalizarCnpj(String cnpj) {
        if (cnpj == null) {
            return null;
        }
        String semAcento = Normalizer.normalize(cnpj, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        String normalizado = semAcento.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        return normalizado.isEmpty() ? null : normalizado;
    }

    /** Mantém apenas letras e dígitos (usado nos filtros de código da busca – P1.1). */
    public static String somenteAlfanumerico(String valor) {
        if (valor == null) {
            return null;
        }
        String limpo = valor.replaceAll("[^A-Za-z0-9]", "");
        return limpo.isEmpty() ? null : limpo;
    }

    /** Verifica se o texto contém apenas dígitos – campos "Numérico" da tabela 11.3 (AMB-06). */
    public static boolean somenteDigitos(String valor) {
        return valor != null && valor.matches("^[0-9]+$");
    }
}
