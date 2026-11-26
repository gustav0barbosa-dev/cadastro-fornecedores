# CDU01 – Manter Cadastro de Fornecedores

Projeto da disciplina **Engenharia de Software III ** (FATEC), implementando o CDU01 com **Spring Boot, PostgreSQL, JDBC, HTML/CSS/JS** e arquitetura em camadas com **MVC, Facade, DAO e Strategy**.

## Objetivo

Entregar uma aplicação funcional para cadastro de fornecedores, preservando o frontend existente e garantindo:

- persistência real em PostgreSQL;
- regras de negócio centralizadas fora do controller;
- uso de Strategy para regras por operação;
- logs de inclusão/alteração/inativação/ativação;
- testes unitários e de integração com banco real.

## Arquitetura

```
telas/ (HTML/CSS/JS)
  -> controller/        (MVC: recebe HTTP e delega)
  -> fachada/           (Facade: orquestra regras, DAOs, transação)
  -> regras/            (Strategy: RegraNegocio<T> por contexto/operação)
  -> dao/               (DAO: SQL com JdbcTemplate)
  -> PostgreSQL
```

Detalhes: [`docs/ARQUITETURA.md`](docs/ARQUITETURA.md)  
Diagramas: [`docs/diagramas/diagramas.md`](docs/diagramas/diagramas.md)

## Stack

- Java 17
- Spring Boot 4.1.1
- Spring Web MVC + Spring JDBC
- PostgreSQL
- Maven Wrapper (`mvnw.cmd`)
- HTML5, CSS3, JavaScript

## Estrutura principal

```text
cadastro-fornecedores/
├── dados/
│   ├── 01_ddl_cdu01_fornecedores.sql
│   ├── 02_dominios_cdu01_fornecedores.sql
│   ├── 03_carga_demonstracao_opcional.sql
│   └── 04_indices_busca.sql
├── docs/
│   ├── ARQUITETURA.md
│   ├── diagramas/
│   └── registros/
├── src/main/java/com/fornecedores/
│   ├── controller/
│   ├── fachada/
│   ├── dao/
│   ├── regras/
│   ├── dto/
│   ├── model/
│   ├── exception/
│   ├── config/
│   └── util/
├── src/test/java/com/fornecedores/
└── telas/
```

## Pré-requisitos

- Java 17+
- PostgreSQL 14+ (testado com PostgreSQL 18)
- Maven Wrapper incluído (não exige Maven instalado)

## Configuração do banco

### 1. Criar bancos

```sql
CREATE DATABASE fornecedores;
CREATE DATABASE fornecedores_teste;
```

### 2. Aplicar scripts

No banco `fornecedores` e, para testes, no `fornecedores_teste`:

```powershell
psql -U postgres -d fornecedores -f dados\01_ddl_cdu01_fornecedores.sql
psql -U postgres -d fornecedores -f dados\02_dominios_cdu01_fornecedores.sql
psql -U postgres -d fornecedores -f dados\04_indices_busca.sql

psql -U postgres -d fornecedores_teste -f dados\01_ddl_cdu01_fornecedores.sql
psql -U postgres -d fornecedores_teste -f dados\02_dominios_cdu01_fornecedores.sql
psql -U postgres -d fornecedores_teste -f dados\04_indices_busca.sql
```

Opcional (dados demo):

```powershell
psql -U postgres -d fornecedores -f dados\03_carga_demonstracao_opcional.sql
```

> `04_indices_busca.sql` é opcional para funcionalidade, mas recomendado para a RNF0011 (usa `pg_trgm`).

## Execução

### Variáveis de ambiente

| Variável | Padrão | Descrição |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/fornecedores` | JDBC da aplicação |
| `DB_USER` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | *(vazio)* | Senha do banco |
| `PORT` | `8080` | Porta HTTP |

### Subir aplicação

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/fornecedores"
$env:DB_USER="postgres"
$env:DB_PASSWORD="sua_senha"
.\mvnw.cmd spring-boot:run
```

Acesse: `http://localhost:8080/`

## Testes

Os testes de integração usam PostgreSQL real e são habilitados quando o banco de teste está disponível.

```powershell
$env:TEST_DB_URL="jdbc:postgresql://localhost:5432/fornecedores_teste"
$env:TEST_DB_USER="postgres"
$env:TEST_DB_PASSWORD="sua_senha"
.\mvnw.cmd clean test
```

Cobertura inclui: consulta, inclusão, obrigatoriedade, CNPJ duplicado (inclusive inativo), visualização/alteração, ativação/inativação, logs, rollback/atomicidade, ausência de registros parciais e verificação de desempenho RNF0011.

## Empacotamento

```powershell
.\mvnw.cmd -DskipTests package
```

Gera: `target/demo-0.0.1-SNAPSHOT.jar`

## API REST

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/dominios` | Domínios (tipos, estados, países, categorias, status) |
| GET | `/api/fornecedores` | Busca por filtros combináveis |
| GET | `/api/fornecedores/{codigo}` | Consulta por código |
| POST | `/api/fornecedores` | Inclusão (código gerado pelo banco) |
| PUT | `/api/fornecedores/{codigo}` | Alteração (preserva status) |
| PATCH/POST | `/api/fornecedores/{codigo}/inativar` | Inativação com categoria/justificativa |
| PATCH/POST | `/api/fornecedores/{codigo}/ativar` | Ativação com categoria/justificativa |
| GET | `/api/fornecedores/{codigo}/elegivel-estoque` | Hook RN0086 para módulo de estoque |

### Códigos HTTP

- `200` consulta/alteração/status/eligibilidade
- `201` inclusão
- `400` dados obrigatórios/requisição inválida
- `404` fornecedor não encontrado
- `409` CNPJ duplicado/integridade
- `422` regra de negócio
- `500` erro interno

## Regras e requisitos atendidos

- **RN0081/RN0082**: validação de obrigatoriedade e tamanhos.
- **RN0083**: CNPJ único considerando ativos e inativos, com normalização; banco como proteção final.
- **RN0084/RN0085**: inativação/ativação exigem categoria e justificativa; apenas status permitido.
- **RN0086**: validação de fornecedor ATIVO para estoque via estratégia/hook.
- **RNF0011**: consulta com índices; teste de desempenho.
- **RNF0012**: logs com usuário, data/hora e dados alterados.
- **RNF0013**: domínios carregados do banco/API.
- **RNF0081**: código gerado por sequência/PostgreSQL.
- **E1-E4, P1.3, A1, A3, A4, A5**: tratados na fachada, API e frontend.

## Extensibilidade (Strategy)

Para adicionar a regra hipotética `RegraCnpjValido` **sem implementá-la agora**:

1. Criar `@Component` implementando `RegraNegocio<ContextoInclusao>` (e/ou `ContextoAlteracao`).
2. Definir `@Order` adequado.
3. Validar o CNPJ no contexto e lançar exceção de negócio em caso de inválido.
4. Adicionar testes unitários/integração.

Nenhuma alteração é necessária no controller, na fachada ou nos DAOs, pois a fachada já recebe e executa as estratégias do contexto pelo Spring. Ver detalhes em [`docs/ARQUITETURA.md`](docs/ARQUITETURA.md).

## Frontend

- Telas preservadas: `busca.html`, `cadastro.html`, `inativacao.html`.
- `repositorio.js` usa API real; status usa `PATCH`.
- Domínios e status carregados de `/api/dominios`.
- Estados de loading/sucesso/erro e preservação de dados em falha.

## Decisões/limitações

- Autenticação real fora do escopo; usuário enviado por `X-Usuario` (padrão `admin`).
- Entrada em estoque fora do escopo; RN0086 exposta como hook/endpoint.
- A exclusão física é bloqueada pelo DDL; fornecedores são inativados.
- `04_indices_busca.sql` depende de permissão para `CREATE EXTENSION pg_trgm`.