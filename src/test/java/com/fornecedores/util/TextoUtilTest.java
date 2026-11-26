package com.fornecedores.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TextoUtilTest {

    @Test
    @DisplayName("preenchido ignora espaços e nulos")
    void preenchido() {
        assertThat(TextoUtil.preenchido("abc")).isTrue();
        assertThat(TextoUtil.preenchido("  abc  ")).isTrue();
        assertThat(TextoUtil.preenchido("   ")).isFalse();
        assertThat(TextoUtil.preenchido(null)).isFalse();
    }

    @Test
    @DisplayName("limpar remove espaços e devolve null para vazio")
    void limpar() {
        assertThat(TextoUtil.limpar("  abc  ")).isEqualTo("abc");
        assertThat(TextoUtil.limpar("   ")).isNull();
        assertThat(TextoUtil.limpar(null)).isNull();
    }

    @Test
    @DisplayName("normalizarCnpj remove pontuação e uniformiza maiúsculas (RN0083/AMB-07)")
    void normalizarCnpj() {
        assertThat(TextoUtil.normalizarCnpj("11.222.333/0001-81")).isEqualTo("11222333000181");
        assertThat(TextoUtil.normalizarCnpj("11 222 333 0001 81")).isEqualTo("11222333000181");
        assertThat(TextoUtil.normalizarCnpj("ab.cd/ef-01")).isEqualTo("ABCDEF01");
        assertThat(TextoUtil.normalizarCnpj("...")).isNull();
        assertThat(TextoUtil.normalizarCnpj(null)).isNull();
    }

    @Test
    @DisplayName("somenteAlfanumerico mantém letras e dígitos")
    void somenteAlfanumerico() {
        assertThat(TextoUtil.somenteAlfanumerico("FOR-0001/23")).isEqualTo("FOR000123");
        assertThat(TextoUtil.somenteAlfanumerico("---")).isNull();
        assertThat(TextoUtil.somenteAlfanumerico(null)).isNull();
    }

    @Test
    @DisplayName("somenteDigitos aceita apenas 0-9")
    void somenteDigitos() {
        assertThat(TextoUtil.somenteDigitos("12345")).isTrue();
        assertThat(TextoUtil.somenteDigitos("12a45")).isFalse();
        assertThat(TextoUtil.somenteDigitos("")).isFalse();
        assertThat(TextoUtil.somenteDigitos(null)).isFalse();
    }
}
