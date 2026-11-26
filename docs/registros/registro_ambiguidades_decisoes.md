# Registro de Ambiguidades e Decisões de Modelagem – CDU01 (Etapa 2)

Referências: Especificação de Caso de Uso (UC) v1.0 e DRS_LES_2_2026 v0.7 (únicas fontes da modelagem).


---

## 1. Ambiguidades e inconsistências

| ID | Onde | Problema | Tratamento provisório adotado | Impacto se a resposta for diferente |
|---|---|---|---|---|
| AMB-01 | Enunciado ("linguagem adotada") / DRS | Os documentos não definem a linguagem de programação nem o SGBD. | Java 17 (classes simples, sem framework) e PostgreSQL 14+. | Trocar a sintaxe do DDL (sequência com DEFAULT, índice sobre expressão, gatilhos em plpgsql, `GENERATED ... AS IDENTITY`) e reescrever as classes. A estrutura de tabelas e classes se mantém. |
| AMB-02 | RNF0081; UC 11.3 (Código: Alfanumérico, 10, gerado na persistência) | Só exige "código único". O formato e a regra de geração não são definidos. | `FOR` + 7 dígitos (ex.: `FOR0000001`), gerado por sequência do banco. Limite de 9.999.999 fornecedores. | Alterar o DEFAULT da coluna `codigo` e a sequência. |
| AMB-03 | RNF0012 ("manter os dados alterados") | Não diz **o que** guardar: valor anterior, valor novo ou cópia completa do registro. | Registro **campo a campo**, com valor anterior e valor novo (inclusão: anterior nulo). | Trocar `log_fornecedor_dado_alterado` por outra estrutura (ex.: cópia do registro). |
| AMB-04 | RNF0012 × CA08 / A4.4 / A5.4 | O DRS fala em operações de escrita "Inserção ou Alteração"; o caso de uso exige log também para inativação e ativação. | Seguido o caso de uso: o log cobre as 4 operações (INCLUSAO, ALTERACAO, INATIVACAO, ATIVACAO). | Reduzir o CHECK de `log_fornecedor.operacao` e o enum `TipoOperacao`. |
| AMB-05 | RNF0012; P3; A4.4 ("usuário responsável") | Não existe entidade "usuário" nos documentos (o UC 7.1 só cita autenticação e perfil). Identificador e tamanho não são definidos. | Texto de até 60 caracteres com o identificador do usuário autenticado, **sem chave estrangeira**. | Quando houver o cadastro/autenticação de usuários, trocar por FK. |
| AMB-06 | UC 11.3 (colunas "Tipo" e "Tam") | "Tam" é tamanho máximo ou exato? "Numérico" aceita zeros à esquerda (DDD 01, CEP 01304001)? | `Tam` = máximo. Numérico = somente dígitos, guardado como texto (VARCHAR) para preservar zeros. Não há tamanho mínimo no banco. | Incluir CHECK de tamanho exato (ex.: CEP com 8 dígitos) se for o caso. |
| AMB-07 | UC 11.3 (CNPJ: Alfanumérico, 18) | 18 caracteres sugere o CNPJ com máscara (`00.000.000/0000-00`); sem máscara seriam 14. "Mesmo CNPJ" (RN0083) com e sem pontuação é duplicidade? Também não há regra de dígito verificador. | Valor guardado como digitado (até 18) e unicidade comparada **ignorando pontuação e maiúsculas/minúsculas** (`ux_fornecedor_cnpj_normalizado`). Dígito verificador não validado (não previsto). | Remover o índice normalizado (se for "como digitado") ou normalizar o dado na gravação. |
| AMB-08 | UC 11.1 (comportamento dos filtros) | Os filtros comparam por igualdade ou por trecho ("contém")? Diferenciam maiúsculas/minúsculas e acentos? Afeta o desempenho exigido em RNF0011. | Índices comuns nas colunas filtradas. Se o filtro for por trecho, avaliar índices de trigramas (extensão `pg_trgm`). | Ajuste de índices apenas. |
| AMB-09 | DRS RNF0013 × UC 7.2 | O RNF0013 cita "fornecedor" entre as tabelas de domínio carregadas por script; o UC 7.2 lista apenas 6 domínios e trata o fornecedor como cadastro mantido pelo usuário. | Seguido o UC 7.2: **fornecedores não são pré-carregados**. | Incluir carga de fornecedores no script de domínios. |
| AMB-10 | UC 7.2 / RNF0013 | Os documentos citam os domínios, mas não dizem **quais valores** nem tamanhos de nome. | Valores provisórios: tipos de telefone (Residencial, Comercial, Celular); tipos de logradouro (Alameda, Avenida, Estrada, Praça, Rodovia, Rua, Travessa); 5 categorias de inativação e 5 de ativação (as mesmas da Etapa 1); 27 UFs; 249 países (ISO 3166-1, nomes em português). Nomes com 30 ou 60 caracteres. | Editar `02_dominios_cdu01_fornecedores.sql`. |
| AMB-11 | A4.4 / A5.4 (“persiste a categoria e a justificativa”) × enunciado ("de cada inativação e ativação") | O UC não diz se guarda só a última categoria/justificativa ou o histórico de todas. | Histórico completo: uma linha por inativação e por ativação. | Reduzir para colunas no próprio fornecedor (somente a última). |
| AMB-12 | RN0081, RN0082, P4.2, P4.3 | Falam em "o telefone" e "o endereço" (singular). Não há previsão de vários, ao contrário do cliente (RF0026). | Exatamente **1 telefone e 1 endereço** por fornecedor (1:1). | Trocar a PK compartilhada por chave própria e permitir 1:N. |
| AMB-13 | UC 11.3 (Estado e País obrigatórios) | O País é um domínio com vários países, mas o Estado é obrigatório e vem de uma "tabela de estados". Para fornecedor estrangeiro, qual estado? A tabela de estados inclui estados de outros países? | A tabela `estado` contém as UFs do Brasil; **não há validação cruzada** entre país e estado. | Incluir `id_pais` em `estado` e validação, ou tornar o Estado opcional para país ≠ Brasil. |
| AMB-14 | RN0050, RN0086, CA07 | Não define onde a regra "só fornecedor ATIVO em entrada em estoque" é verificada (banco ou aplicação). A entrada em estoque não faz parte desta etapa. | O modelo oferece a chave (`fornecedor.codigo`) e o status (`fornecedor.status`); a verificação será definida ao modelar o estoque. | – |


---

## 2. Decisões de modelagem

| ID | Decisão | Justificativa (requisito) |
|---|---|---|
| D-01 | A **chave primária de `fornecedor` é o próprio `codigo`** (VARCHAR(10)), sem chave artificial, com geração por sequência. | RNF0081 pede código único por fornecedor; o UC 11.3 define o código como campo da tela (10 posições, gerado na persistência, P8.1). Evita atributo que não existe nos documentos. A unicidade é garantida pela PK. |
| D-02 | **Telefone e endereço são entidades próprias**, ligadas 1:1 ao fornecedor com PK compartilhada (`cod_fornecedor`). Como o banco não obriga a existência da linha filha por restrição simples, um **gatilho adiado até o COMMIT** exige telefone e endereço em todo fornecedor inserido; telefone e endereço não podem ser excluídos. | RN0081 e RN0082 são conceitos compostos (telefone = tipo+DDD+número; endereço = 8 campos + complemento) e obrigatórios; os requisitos pedem que as regras sejam garantidas no banco (AMB-12). |
| D-03 | **Status** é uma coluna com CHECK (`'ATIVO'`,`'INATIVO'`), padrão `'ATIVO'`, e um enum `StatusFornecedor` na classe; **não** é tabela de domínio. | O UC 7.2 não inclui status entre os domínios; os dois valores são fixos (P8.2, A4.4, A5.4, RN0086). A tela mostra "Ativo/Inativo"; o banco guarda a constante em maiúsculas. |
| D-04 | Campos "Numérico" (DDD, número do telefone, CEP) são **VARCHAR com CHECK de dígitos**. | Preserva zeros à esquerda e respeita o tipo "Numérico" e o tamanho da tabela 11.3 (AMB-06). |
| D-05 | Obrigatoriedade = `NOT NULL` **e** CHECK de "não vazio" (`BTRIM(...) <> ''`). | RN0081/RN0082, P6 e CA02: texto em branco não conta como preenchido (a tela da Etapa 1 também ignora espaços). |
| D-06 | O log tem **uma linha por operação** (`log_fornecedor`: fornecedor, operação, data/hora, usuário). | RNF0012 e CA08 pedem data, hora e usuário para toda inclusão, alteração, inativação e ativação (AMB-04). |
| D-07 | Os "dados alterados" ficam em `log_fornecedor_dado_alterado`, **um registro por campo** (valor anterior e novo), com CHECK de que houve mudança. | RNF0012 ("manter os dados alterados"); permite saber exatamente o que mudou em cada operação (AMB-03). |
| D-08 | Data e hora em **uma só coluna `TIMESTAMP`** (`data_hora`); usuário em `VARCHAR(60)` sem FK. | RNF0012 pede data e hora: um `TIMESTAMP` guarda as duas informações. Usuário: AMB-05. |
| D-09 | Inativação e ativação em **tabelas próprias** (`inativacao_fornecedor`, `ativacao_fornecedor`), cada uma com PK = `id_log` e **FK composta (`id_log`,`operacao`) para o log**, garantindo que uma inativação só aponte para log do tipo INATIVACAO (e vice-versa). Data, hora e usuário vêm do log, sem duplicar. | RN0084, RN0085, A4.4, A5.4: categoria e justificativa de cada evento (AMB-11). Tabelas separadas seguem os dois domínios separados do UC 7.2 e permitem `NOT NULL` simples. |
| D-10 | CNPJ único **também de forma normalizada** (sem pontuação e sem diferenciar maiúsculas), além do UNIQUE simples. | RN0083 / CA03: o mesmo CNPJ não pode ser cadastrado de novo, independentemente do status e (AMB-07) do formato digitado. |
| D-11 | **Proibida a exclusão** de fornecedor (gatilho) e todas as FKs com `ON DELETE RESTRICT`. | UC 3: "o fornecedor não é excluído da base"; preserva o histórico das entradas em estoque. |
| D-12 | Seis **tabelas de domínio** (tipo de telefone, tipo de logradouro, estado, país, categoria de inativação, categoria de ativação), com identificador `SMALLINT` fixo e nome único, carregadas só pelo script. | UC 7.2 e RNF0013. Identificadores fixos tornam o script repetível entre ambientes. |
| D-13 | A tabela `estado` tem o atributo adicional **`sigla`** (CHAR(2)). | A tela de resultado (11.2) exibe o estado de forma compacta e a Etapa 1 mostra "SP - São Paulo"; a sigla é inerente ao conceito de estado. |
| D-14 | Índices em razão social, nome fantasia, status, cidade, estado e log (por fornecedor/data). Código e CNPJ já são indexados pela PK e UK. | P1.1, RF0085, RNF0011, CA04: todos os filtros da busca precisam de acesso rápido (AMB-08). |
| D-15 | **Classes de domínio**: só atributos, construtores (vazio e completo) e getters/setters, sem regra de negócio, sem superclasse comum e sem persistência. Associações com tipo da classe (e `List` para multiplicidade `0..*`); `Telefone` e `Endereco` não têm identificador (dependem de `Fornecedor`). `RegistroLog` aponta para `Fornecedor` (navegação em um só sentido). | Enunciado: "as classes devem conter apenas a representação do domínio"; DAOs, controle e padrões ficam para as próximas etapas. |
| D-16 | **Entrada em estoque** não é modelada; apenas indicada por nota nos diagramas e por comentário no DDL (FK futura para `fornecedor.codigo`; elegibilidade pelo status). | Enunciado (ponto 4); RN0050, RN0086, CA07 (AMB-14). |
| D-17 | PostgreSQL e Java adotados provisoriamente. | AMB-01. |

---

## 3. Ajustes na Etapa 1

**Nomes de campos: nenhum ajuste foi necessário.** Os ids dos campos das telas (`codigo`, `razaoSocial`, `nomeFantasia`, `cnpj`, `email`, `tipoTelefone`, `ddd`, `numeroTelefone`, `tipoLogradouro`, `logradouro`, `numero`, `complemento`, `bairro`, `cep`, `cidade`, `estado`, `pais`, `status`, `categoria`, `justificativa`) correspondem 1:1 a atributos das classes (mesmo nome em camelCase) e a colunas do banco (mesmo nome em snake_case; chaves estrangeiras de domínio com prefixo `id_`). A correspondência completa está na matriz de rastreabilidade (seção 1).

