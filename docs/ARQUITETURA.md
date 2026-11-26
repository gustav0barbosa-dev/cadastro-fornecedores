# Arquitetura – CDU01 Manter Cadastro de Fornecedores

## Visão geral

A aplicação implementa o CDU01 com **Spring Boot + PostgreSQL + JDBC** em uma arquitetura em camadas que aplica **MVC**, **Facade**, **DAO** e **Strategy**. O frontend HTML/CSS/JS da Etapa 1 foi preservado e passou a consumir a API REST real.

```
telas/ (HTML + CSS + JS)
   │  fetch JSON (/api/...)
   ▼
controller/  (MVC - Controller)
   │  delega apenas para fachadas
   ▼
fachada/     (Facade)
   │  orquestra regras, DAOs, transação e log
   ├── regras/ (Strategy - RegraNegocio<T>)
   └── dao/    (DAO - SQL via JdbcTemplate)
          ▼
       PostgreSQL
```

## Camadas e responsabilidades

| Camada | Pacote | Responsabilidade |
|---|---|---|
| Controller | `com.fornecedores.controller` | Recebe HTTP, extrai parâmetros/cabeçalhos e delega à fachada. Não contém regra de negócio nem SQL. |
| Fachada | `com.fornecedores.fachada` | Ponto único de negócio. Executa estratégias, coordena DAOs, controla transação (`@Transactional`) e converte domínio/DTO. |
| Estratégias | `com.fornecedores.regras` | Cada regra implementa `RegraNegocio<T>` e é aplicada pelo Spring na ordem de `@Order`. |
| DAO | `com.fornecedores.dao` | SQL explícito com `JdbcTemplate`/`NamedParameterJdbcTemplate`. Sem regra de negócio. |
| DTO | `com.fornecedores.dto` | Contratos de entrada/saída da API. |
| Modelo | `com.fornecedores.model` | Entidades de domínio. |
| Exceção | `com.fornecedores.exception` | Exceções de negócio e `ApiExceptionHandler` centralizado. |
| Config | `com.fornecedores.config` | CORS e configuração de JDBC/transaction manager. |
| Util | `com.fornecedores.util` | Normalização de texto/CNPJ. |

## Padrões aplicados

### MVC
- **Model**: `model/` + DTOs.
- **View**: arquivos em `telas/`.
- **Controller**: `FornecedorController` e `DominioController`, apenas adaptadores HTTP.

### Facade
- `FornecedorFachada` centraliza inclusão, alteração, consulta, inativação, ativação, log e validação RN0086.
- `DominioFachada` centraliza leitura de domínios para a API.
- Controllers dependem somente de fachadas.

### DAO
- `FornecedorDAO`, `TelefoneDAO`, `EnderecoDAO`, `DominioDAO`, `LogDAO` encapsulam SQL.
- O controller não acessa DAO diretamente.
- O DDL existente é a fonte de verdade; o código gera fornecedor pela sequência/`RETURNING codigo`.

### Strategy
- Contrato: `RegraNegocio<T> { void aplicar(T contexto); }`
- Contextos: `ContextoInclusao`, `ContextoAlteracao`, `ContextoMudancaStatus`, `ContextoAtivacao`, `ContextoInativacao`.
- A fachada recebe `List<RegraNegocio<Contexto...>>` injetada pelo Spring. As estratégias são `@Component` e ordenadas com `@Order`.
- Regras atuais:
  - Inclusão: `ValidarDadosObrigatoriosInclusao`, `ValidarCnpjUnicoInclusao`, `MontarFornecedorInclusao`, `DefinirStatusInicialInclusao`.
  - Alteração: `ValidarDadosObrigatoriosAlteracao`, `ValidarCnpjUnicoAlteracao`, `PreservarStatusAlteracao`, `MontarFornecedorAlteracao`.
  - Inativação: `ValidarStatusPermiteInativacao`, `ValidarCategoriaInativacao`, `ValidarJustificativaInativacao`.
  - Ativação: `ValidarStatusPermiteAtivacao`, `ValidarCategoriaAtivacao`, `ValidarJustificativaAtivacao`.
  - Estoque/RN0086: `ValidarFornecedorAtivoParaEstoque`.

## Como adicionar a regra hipotética `RegraCnpjValido` (sem implementar)

A arquitetura permite incluir essa regra sem alterar controller, fachada ou DAOs:

1. **Criar a estratégia** em `com.fornecedores.regras.inclusao` (e, se aplicável, em `regras.alteracao`), por exemplo `ValidarCnpjValidoInclusao implements RegraNegocio<ContextoInclusao>`.
2. **Anotar com `@Component` e `@Order`** para definir quando ela roda (por exemplo, após obrigatoriedade e antes/depois da unicidade, conforme a política desejada).
3. **Usar o contexto**: ler `contexto.getRequest().getCnpj()`, normalizar/validar e lançar exceção de negócio apropriada (`RegraNegocioException` ou exceção específica mapeada pelo `ApiExceptionHandler`) quando inválido.
4. **Cobrir alteração se necessário**: criar `ValidarCnpjValidoAlteracao implements RegraNegocio<ContextoAlteracao>` para manter a mesma regra no fluxo de alteração.
5. **Adicionar testes**: teste unitário da estratégia e ajuste/cobertura nos testes de integração para o cenário de CNPJ com formato/dígitos inválidos.

Nenhuma mudança estrutural é necessária porque a fachada já executa todas as `RegraNegocio` do contexto injetadas pelo Spring.

## Transação e atomicidade

- `FornecedorFachada` marca inclusão/alteração/inativação/ativação com `@Transactional`.
- Inclusão grava fornecedor, telefone, endereço e log na mesma transação.
- Alteração atualiza fornecedor/telefone/endereço e grava log de alteração.
- Mudança de status atualiza status e grava log + motivo.
- O teste `FornecedorRollbackIntegrationTest` simula falha no `LogDAO` e comprova rollback sem registros parciais.

## CNPJ e RN0083

- A unicidade é validada no serviço/fachada antes de persistir, considerando fornecedores ativos e inativos.
- A consulta normaliza CNPJ removendo pontuação, para cobrir valores com/sem máscara.
- O banco mantém `uk_fornecedor_cnpj` e índice/constraint normalizado como proteção final.
- Na alteração, o próprio fornecedor é desconsiderado.

## RNF0012 / CA08 – Log

- `log_fornecedor` registra operação, data/hora e usuário.
- `log_fornecedor_dado_alterado` registra campo, valor anterior e valor novo; inclusão registra dados gravados; alteração registra apenas diferenças.
- `inativacao_fornecedor` e `ativacao_fornecedor` registram categoria e justificativa.

## RN0086 / CA07

- `ValidarFornecedorAtivoParaEstoque` rejeita fornecedor INATIVO.
- `FornecedorFachada.validarFornecedorParaEstoque` expõe o hook.
- Endpoint: `GET /api/fornecedores/{codigo}/elegivel-estoque`.

## API e tratamento de erros

- `ApiExceptionHandler` centraliza respostas JSON.
- Códigos usados: 200/201/400/404/409/422/500.
- 409 para CNPJ duplicado/integridade; 422 para regra de negócio; 400 para dados obrigatórios/requisição inválida.

## Observações de banco

- DDL/domínios: `dados/01_ddl_cdu01_fornecedores.sql`, `dados/02_dominios_cdu01_fornecedores.sql`.
- Carga opcional: `dados/03_carga_demonstracao_opcional.sql`.
- Índices opcionais de busca: `dados/04_indices_busca.sql` (extensão `pg_trgm` + índices trigram para cidade/razão/nome fantasia).
