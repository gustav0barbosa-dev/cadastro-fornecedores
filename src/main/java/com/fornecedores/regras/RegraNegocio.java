package com.fornecedores.regras;

/**
 * Contrato do padrão <strong>Strategy</strong> para as regras de negócio do CDU01.
 *
 * <p>Cada regra concreta implementa esta interface para um contexto específico
 * ({@code ContextoInclusao}, {@code ContextoAlteracao}, {@code ContextoAtivacao},
 * {@code ContextoInativacao} ou {@code Fornecedor}). A {@link com.fornecedores.fachada.FornecedorFachada}
 * recebe as listas de regras por injeção de dependência e as executa na ordem
 * definida por {@code @Order}.</p>
 *
 * <p>Para adicionar uma nova regra (por exemplo, validar os dígitos
 * verificadores do CNPJ), basta criar uma nova classe que implemente
 * {@code RegraNegocio<ContextoInclusao>} (e/ou {@code ContextoAlteracao}) e
 * anotá-la com {@code @Component}. A Fachada, o Controller e os DAOs não
 * precisam ser alterados.</p>
 *
 * @param <T> contexto da operação sobre o qual a regra atua
 */
public interface RegraNegocio<T> {

    /**
     * Executa a regra. Regras de validação devem lançar uma exceção de negócio
     * quando a condição não for atendida; regras de preparação podem alterar o
     * contexto (por exemplo, definir o status inicial).
     *
     * @param contexto dados da operação em andamento
     */
    void aplicar(T contexto);
}
