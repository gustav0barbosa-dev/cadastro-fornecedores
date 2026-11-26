# Diagramas – CDU01 Manter Cadastro de Fornecedores

## Diagrama de classes (implementação)

```mermaid
classDiagram
    direction LR

    class FornecedorController {
      +buscar(...)
      +buscarPorCodigo(codigo)
      +incluir(request, usuario)
      +alterar(codigo, request, usuario)
      +inativar(codigo, motivo, usuario)
      +ativar(codigo, motivo, usuario)
      +elegivelParaEstoque(codigo)
    }
    class DominioController {
      +consultar()
    }

    class FornecedorFachada {
      +buscar(filtro)
      +buscarPorCodigo(codigo)
      +incluir(request, usuario)
      +alterar(codigo, request, usuario)
      +inativar(codigo, motivo, usuario)
      +ativar(codigo, motivo, usuario)
      +validarFornecedorParaEstoque(codigo)
    }
    class DominioFachada {
      +consultar()
    }

    class RegraNegocio~T~ {
      <<interface>>
      +aplicar(contexto: T)
    }

    class ContextoInclusao
    class ContextoAlteracao
    class ContextoMudancaStatus
    class ContextoInativacao
    class ContextoAtivacao

    class ValidarDadosObrigatoriosInclusao
    class ValidarCnpjUnicoInclusao
    class MontarFornecedorInclusao
    class DefinirStatusInicialInclusao
    class ValidarDadosObrigatoriosAlteracao
    class ValidarCnpjUnicoAlteracao
    class PreservarStatusAlteracao
    class MontarFornecedorAlteracao
    class ValidarStatusPermiteInativacao
    class ValidarCategoriaInativacao
    class ValidarJustificativaInativacao
    class ValidarStatusPermiteAtivacao
    class ValidarCategoriaAtivacao
    class ValidarJustificativaAtivacao
    class ValidarFornecedorAtivoParaEstoque

    class FornecedorDAO
    class TelefoneDAO
    class EnderecoDAO
    class DominioDAO
    class LogDAO

    class Fornecedor
    class Telefone
    class Endereco
    class StatusFornecedor
    class TipoOperacao

    FornecedorController --> FornecedorFachada
    DominioController --> DominioFachada
    DominioFachada --> DominioDAO

    FornecedorFachada --> RegraNegocio~ContextoInclusao~
    FornecedorFachada --> RegraNegocio~ContextoAlteracao~
    FornecedorFachada --> RegraNegocio~ContextoInativacao~
    FornecedorFachada --> RegraNegocio~ContextoAtivacao~
    FornecedorFachada --> ValidarFornecedorAtivoParaEstoque
    FornecedorFachada --> FornecedorDAO
    FornecedorFachada --> TelefoneDAO
    FornecedorFachada --> EnderecoDAO
    FornecedorFachada --> LogDAO

    RegraNegocio <|.. ValidarDadosObrigatoriosInclusao
    RegraNegocio <|.. ValidarCnpjUnicoInclusao
    RegraNegocio <|.. MontarFornecedorInclusao
    RegraNegocio <|.. DefinirStatusInicialInclusao
    RegraNegocio <|.. ValidarDadosObrigatoriosAlteracao
    RegraNegocio <|.. ValidarCnpjUnicoAlteracao
    RegraNegocio <|.. PreservarStatusAlteracao
    RegraNegocio <|.. MontarFornecedorAlteracao
    RegraNegocio <|.. ValidarStatusPermiteInativacao
    RegraNegocio <|.. ValidarCategoriaInativacao
    RegraNegocio <|.. ValidarJustificativaInativacao
    RegraNegocio <|.. ValidarStatusPermiteAtivacao
    RegraNegocio <|.. ValidarCategoriaAtivacao
    RegraNegocio <|.. ValidarJustificativaAtivacao

    ContextoInativacao --|> ContextoMudancaStatus
    ContextoAtivacao --|> ContextoMudancaStatus

    FornecedorDAO --> Fornecedor
    TelefoneDAO --> Telefone
    EnderecoDAO --> Endereco
    Fornecedor --> StatusFornecedor
    LogDAO --> TipoOperacao
```

## Diagramas de sequência

### 1. Inclusão de fornecedor (RF0081)

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuário
    participant V as Tela Cadastro (JS)
    participant C as FornecedorController
    participant F as FornecedorFachada
    participant R as Regras Inclusão
    participant FD as FornecedorDAO
    participant TD as TelefoneDAO
    participant ED as EnderecoDAO
    participant LD as LogDAO
    participant DB as PostgreSQL

    U->>V: Preenche dados e clica Salvar
    V->>C: POST /api/fornecedores (JSON, X-Usuario)
    C->>F: incluir(request, usuario)
    F->>R: aplicar(ContextoInclusao) [@Order]
    R-->>F: valida/normaliza/monta fornecedor
    F->>FD: inserir(fornecedor)
    FD->>DB: INSERT ... RETURNING codigo (sequência)
    DB-->>FD: codigo
    F->>TD: inserir(codigo, telefone)
    TD->>DB: INSERT telefone_fornecedor
    F->>ED: inserir(codigo, endereco)
    ED->>DB: INSERT endereco_fornecedor
    F->>LD: inserir log INCLUSAO
    LD->>DB: INSERT log_fornecedor/log_fornecedor_dado_alterado
    F->>FD: buscarPorCodigo(codigo)
    FD->>DB: SELECT completo
    DB-->>F: Fornecedor
    F-->>C: FornecedorDTO
    C-->>V: 201 Created + JSON
    V-->>U: Sucesso e atualização da tela
```

### 2. Consulta/Busca de fornecedores (RF0085)

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuário
    participant V as Tela Busca (JS)
    participant C as FornecedorController
    participant F as FornecedorFachada
    participant FD as FornecedorDAO
    participant DB as PostgreSQL

    U->>V: Informa filtros e clica Buscar
    V->>C: GET /api/fornecedores?... 
    C->>F: buscar(filtro)
    F->>F: normalizarStatusBusca()
    F->>FD: buscar(filtro)
    FD->>DB: SELECT com filtros combináveis
    DB-->>FD: linhas
    FD-->>F: List<FornecedorResumoDTO>
    F-->>C: lista
    C-->>V: 200 OK + JSON
    V-->>U: Exibe resultado ou E3
```

### 3. Alteração de fornecedor (RF0082)

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuário
    participant V as Tela Cadastro (JS)
    participant C as FornecedorController
    participant F as FornecedorFachada
    participant R as Regras Alteração
    participant FD as FornecedorDAO
    participant TD as TelefoneDAO
    participant ED as EnderecoDAO
    participant LD as LogDAO
    participant DB as PostgreSQL

    U->>V: Altera dados e salva
    V->>C: PUT /api/fornecedores/{codigo}
    C->>F: alterar(codigo, request, usuario)
    F->>FD: buscarPorCodigo(codigo)
    FD->>DB: SELECT atual
    F->>R: aplicar(ContextoAlteracao)
    R-->>F: valida, preserva status, monta fornecedor
    F->>FD: atualizar(fornecedor)
    FD->>DB: UPDATE fornecedor
    F->>TD: atualizar(codigo, telefone)
    TD->>DB: UPDATE telefone_fornecedor
    F->>ED: atualizar(codigo, endereco)
    ED->>DB: UPDATE endereco_fornecedor
    F->>LD: inserir ALTERACAO + diferenças
    LD->>DB: INSERT log e dados alterados
    F-->>C: FornecedorDTO
    C-->>V: 200 OK
```

### 4. Inativação de fornecedor (RF0083)

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuário
    participant V as Tela Inativação (JS)
    participant C as FornecedorController
    participant F as FornecedorFachada
    participant R as Regras Inativação
    participant FD as FornecedorDAO
    participant LD as LogDAO
    participant DB as PostgreSQL

    U->>V: Seleciona categoria/justificativa e confirma
    V->>C: PATCH /api/fornecedores/{codigo}/inativar
    C->>F: inativar(codigo, motivo, usuario)
    F->>FD: buscarPorCodigo(codigo)
    F->>R: aplicar(ContextoInativacao)
    R-->>F: valida status ATIVO, categoria e justificativa
    F->>FD: atualizarStatus(codigo, INATIVO)
    FD->>DB: UPDATE fornecedor.status
    F->>LD: inserir INATIVACAO + motivo
    LD->>DB: INSERT log_fornecedor, dado status, inativacao_fornecedor
    F-->>C: FornecedorDTO
    C-->>V: 200 OK
```

### 5. Ativação de fornecedor (RF0084)

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuário
    participant V as Tela Inativação (JS)
    participant C as FornecedorController
    participant F as FornecedorFachada
    participant R as Regras Ativação
    participant FD as FornecedorDAO
    participant LD as LogDAO
    participant DB as PostgreSQL

    U->>V: Seleciona categoria/justificativa e confirma
    V->>C: PATCH /api/fornecedores/{codigo}/ativar
    C->>F: ativar(codigo, motivo, usuario)
    F->>FD: buscarPorCodigo(codigo)
    F->>R: aplicar(ContextoAtivacao)
    R-->>F: valida status INATIVO, categoria e justificativa
    F->>FD: atualizarStatus(codigo, ATIVO)
    FD->>DB: UPDATE fornecedor.status
    F->>LD: inserir ATIVACAO + motivo
    LD->>DB: INSERT log_fornecedor, dado status, ativacao_fornecedor
    F-->>C: FornecedorDTO
    C-->>V: 200 OK
```

### 6. Consulta de elegibilidade para estoque (RN0086)

```mermaid
sequenceDiagram
    autonumber
    participant E as Módulo Estoque (futuro)
    participant C as FornecedorController
    participant F as FornecedorFachada
    participant RE as ValidarFornecedorAtivoParaEstoque
    participant FD as FornecedorDAO
    participant DB as PostgreSQL

    E->>C: GET /api/fornecedores/{codigo}/elegivel-estoque
    C->>F: validarFornecedorParaEstoque(codigo)
    F->>FD: buscarPorCodigo(codigo)
    FD->>DB: SELECT fornecedor
    DB-->>FD: Fornecedor
    F->>RE: aplicar(fornecedor)
    alt fornecedor ATIVO
        RE-->>F: OK
        F-->>C: sem exceção
        C-->>E: 200 {"elegivel": true}
    else fornecedor INATIVO
        RE-->>F: RegraNegocioException
        F-->>C: exceção
        C-->>E: 422 REGRA_NEGOCIO (RN0086)
    end
```