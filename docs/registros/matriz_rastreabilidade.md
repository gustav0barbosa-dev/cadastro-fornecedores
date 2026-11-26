# Matriz de Rastreabilidade – CDU01 Manter Cadastro de Fornecedores

Atualizada para a implementação final (Spring Boot + PostgreSQL + MVC/Facade/DAO/Strategy).

## 1. Requisitos e regras -> implementação

| Requisito / Regra | Implementação principal | Teste / Evidência |
|---|---|---|
| RF0081 Incluir fornecedor | `FornecedorController.incluir` -> `FornecedorFachada.incluir` -> `FornecedorDAO/TelefoneDAO/EnderecoDAO/LogDAO`; regras `regras.inclusao.*` | `FornecedorApiIntegrationTest.deveCadastrarFornecedorComSucesso`, `FornecedorFachadaTest` |
| RF0082 Alterar fornecedor | `FornecedorController.alterar` -> `FornecedorFachada.alterar`; regras `regras.alteracao.*`; preserva status | `deveVisualizarEAlterarFornecedor`, `PreservarStatusAlteracao` |
| RF0083 Inativar fornecedor | `PATCH/POST /{codigo}/inativar` -> `FornecedorFachada.inativar`; regras `regras.inativacao.*` | `deveInativarEAtivarFornecedorComLog` |
| RF0084 Ativar fornecedor | `PATCH/POST /{codigo}/ativar` -> `FornecedorFachada.ativar`; regras `regras.ativacao.*` | `deveInativarEAtivarFornecedorComLog` |
| RF0085 Consultar fornecedores | `FornecedorController.buscar` -> `FornecedorFachada.buscar` -> `FornecedorDAO.buscar` com filtros combináveis | `deveConsultarFornecedorComFiltrosCombinados` |
| RN0081 Dados obrigatórios fornecedor/telefone | `ValidadorDadosFornecedor` + `ValidarDadosObrigatoriosInclusao/Alteracao` | `deveRejeitarCamposObrigatorios`, `RegrasNegocioTest` |
| RN0082 Dados obrigatórios endereço | `ValidadorDadosFornecedor` + estratégias de inclusão/alteração | `deveRejeitarCamposObrigatorios` |
| RN0083 CNPJ único (ativos e inativos) | `ValidarCnpjUnicoInclusao/Alteracao`, `FornecedorDAO.buscarCodigoPorCnpj` com normalização, constraints/indexes no DDL | `deveRejeitarCnpjDuplicadoMesmoInativo` |
| RN0084 Inativação com categoria/justificativa e status ATIVO | `ValidarStatusPermiteInativacao`, `ValidarCategoriaInativacao`, `ValidarJustificativaInativacao` | `RegrasNegocioTest`, `deveInativarEAtivarFornecedorComLog` |
| RN0085 Ativação com categoria/justificativa e status INATIVO | `ValidarStatusPermiteAtivacao`, `ValidarCategoriaAtivacao`, `ValidarJustificativaAtivacao` | `RegrasNegocioTest`, `deveInativarEAtivarFornecedorComLog` |
| RN0086 Fornecedor ATIVO para estoque | `ValidarFornecedorAtivoParaEstoque`, `FornecedorFachada.validarFornecedorParaEstoque`, endpoint `GET /{codigo}/elegivel-estoque` | `deveValidarFornecedorAtivoParaEstoque_RN0086` |
| RNF0011 Resposta consulta | `FornecedorDAO` com SQL parametrizado e índices `dados/04_indices_busca.sql` + índices DDL | `deveResponderConsultaDentroDoPrazo` |
| RNF0012 Log de transações | `LogDAO`, `FornecedorFachada` registra inclusão/alteração/inativação/ativação, dados alterados, usuário, data/hora | `deveInativarEAtivarFornecedorComLog`, rollback test |
| RNF0013 Domínios via BD/API | `DominioDAO`, `DominioFachada`, `DominioController`, `/api/dominios`; frontend `dominios.js` | `deveListarDominios` |
| RNF0081 Código gerado no banco | `FornecedorDAO.inserir` usa `INSERT ... RETURNING codigo`; sequência/default no DDL | `deveCadastrarFornecedorComSucesso` |
| E1 Campos obrigatórios | `DadosObrigatoriosException` + `ApiExceptionHandler` 400 | `deveRejeitarCamposObrigatorios` |
| E2 CNPJ duplicado | `CnpjDuplicadoException` + `ApiExceptionHandler` 409 | `deveRejeitarCnpjDuplicadoMesmoInativo` |
| E3 Sem resultados | Frontend `busca.js` trata lista vazia; API retorna 200 + lista vazia | Smoke/manual, frontend |
| E4 Motivo inválido | validações de categoria/justificativa em regras de status + 400/422 conforme caso | `RegrasNegocioTest`, integração status |
| P1.3 Sem seleção desabilita ações | `telas/js/busca.js` controla estado dos botões | Verificação frontend/manual |
| A1 Visualização somente leitura | `cadastro.js` modo visualizar; endpoint GET por código | `deveVisualizarEAlterarFornecedor` |
| A3 Alteração | PUT + preservação de status + log de diferenças | `deveVisualizarEAlterarFornecedor` |
| A4 Inativação | endpoint inativar, motivo, status/log | `deveInativarEAtivarFornecedorComLog` |
| A5 Ativação | endpoint ativar, motivo, status/log | `deveInativarEAtivarFornecedorComLog` |

## 2. Arquitetura -> arquivos

| Camada | Arquivos principais |
|---|---|
| Controller | `controller/FornecedorController.java`, `controller/DominioController.java` |
| Fachada | `fachada/FornecedorFachada.java`, `fachada/DominioFachada.java` |
| DAO | `dao/FornecedorDAO.java`, `dao/TelefoneDAO.java`, `dao/EnderecoDAO.java`, `dao/DominioDAO.java`, `dao/LogDAO.java` |
| Strategy | `regras/RegraNegocio.java`, `regras/contexto/*`, `regras/inclusao/*`, `regras/alteracao/*`, `regras/inativacao/*`, `regras/ativacao/*`, `regras/estoque/*`, `regras/suporte/*` |
| Exceções | `exception/ApiExceptionHandler.java`, `exception/*Exception.java` |
| Config | `config/DatabaseConfig.java`, `config/CorsConfig.java` |
| Frontend | `telas/js/repositorio.js`, `telas/js/dominios.js`, `telas/js/busca.js`, `telas/js/cadastro.js`, `telas/js/inativacao.js` |

## 3. Testes -> cobertura

| Tipo | Arquivo | Escopo |
|---|---|---|
| Unitário | `src/test/java/com/fornecedores/unit/TextoUtilTest.java` | normalização CNPJ/texto |
| Unitário | `src/test/java/com/fornecedores/unit/RegrasNegocioTest.java` | estratégias e regras de negócio |
| Unitário | `src/test/java/com/fornecedores/unit/FornecedorFachadaTest.java` | orquestração da fachada com mocks |
| Integração | `src/test/java/com/fornecedores/integracao/FornecedorApiIntegrationTest.java` | API real + PostgreSQL real |
| Integração | `src/test/java/com/fornecedores/integracao/FornecedorRollbackIntegrationTest.java` | atomicidade/rollback sem registros parciais |

## 4. Observações

- O CNPJ é validado por obrigatoriedade/unicidade/normalização conforme escopo atual; a inclusão de `RegraCnpjValido` foi documentada como extensão de Strategy sem implementação.
- RN0086 possui hook na fachada e endpoint REST para uso futuro pelo módulo de estoque.
- Os testes de integração são condicionados à disponibilidade do banco de teste (`BancoDisponivel`).