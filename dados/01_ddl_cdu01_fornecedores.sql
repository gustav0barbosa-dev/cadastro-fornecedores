/* ============================================================================
   CDU01 – Manter Cadastro de Fornecedores | E-commerce de Livros
   ----------------------------------------------------------------------------
   Convenções: tabelas e colunas em snake_case; pk_ / fk_ / uk_ / ck_ / ix_ / ux_
   traz, em comentário, o requisito que a motivou.
   ============================================================================ */

BEGIN;

/* ----------------------------------------------------------------------------
   1. TABELAS DE DOMÍNIO (UC 7.2 / RNF0013)
      Carregadas somente pelo script de implantação de domínios.
   ---------------------------------------------------------------------------- */

CREATE TABLE tipo_telefone (                       -- combobox "Tipo de Telefone" (11.3)
    id_tipo_telefone   SMALLINT     NOT NULL,
    nome               VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_telefone PRIMARY KEY (id_tipo_telefone),
    CONSTRAINT uk_tipo_telefone_nome UNIQUE (nome)
);

CREATE TABLE tipo_logradouro (                     -- combobox "Tipo de Logradouro" (11.3)
    id_tipo_logradouro SMALLINT     NOT NULL,
    nome               VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_logradouro PRIMARY KEY (id_tipo_logradouro),
    CONSTRAINT uk_tipo_logradouro_nome UNIQUE (nome)
);

CREATE TABLE estado (                              -- combobox "Estado" (11.1 e 11.3)
    id_estado          SMALLINT     NOT NULL,
    sigla              CHAR(2)      NOT NULL,
    nome               VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_estado PRIMARY KEY (id_estado),
    CONSTRAINT uk_estado_sigla UNIQUE (sigla),
    CONSTRAINT uk_estado_nome UNIQUE (nome)
);

CREATE TABLE pais (                                -- combobox "País" (11.3)
    id_pais            SMALLINT     NOT NULL,
    nome               VARCHAR(60)  NOT NULL,
    CONSTRAINT pk_pais PRIMARY KEY (id_pais),
    CONSTRAINT uk_pais_nome UNIQUE (nome)
);

CREATE TABLE categoria_inativacao (                -- combobox "Categoria" na inativação (A4.1, RN0084)
    id_categoria_inativacao SMALLINT    NOT NULL,
    nome                    VARCHAR(60) NOT NULL,
    CONSTRAINT pk_categoria_inativacao PRIMARY KEY (id_categoria_inativacao),
    CONSTRAINT uk_categoria_inativacao_nome UNIQUE (nome)
);

CREATE TABLE categoria_ativacao (                  -- combobox "Categoria" na ativação (A5.1, RN0085)
    id_categoria_ativacao   SMALLINT    NOT NULL,
    nome                    VARCHAR(60) NOT NULL,
    CONSTRAINT pk_categoria_ativacao PRIMARY KEY (id_categoria_ativacao),
    CONSTRAINT uk_categoria_ativacao_nome UNIQUE (nome)
);

/* ----------------------------------------------------------------------------
   2. FORNECEDOR (P4.1)
   ---------------------------------------------------------------------------- */

/* RNF0081 – código único gerado pelo sistema no momento da persistência (P8.1).
   Formato 'FOR' + 7 dígitos = 10 caracteres (tamanho da tabela 11.3). Ver AMB-02. */
CREATE SEQUENCE seq_codigo_fornecedor
    START WITH 1 INCREMENT BY 1 MINVALUE 1 MAXVALUE 9999999 NO CYCLE;

CREATE TABLE fornecedor (
    codigo         VARCHAR(10)  NOT NULL
                   DEFAULT ('FOR' || LPAD(NEXTVAL('seq_codigo_fornecedor')::TEXT, 7, '0')),
    razao_social   VARCHAR(100) NOT NULL,          -- RN0081
    nome_fantasia  VARCHAR(60)  NOT NULL,          -- RN0081
    cnpj           VARCHAR(18)  NOT NULL,          -- RN0081
    email          VARCHAR(100) NOT NULL,          -- RN0081
    status         VARCHAR(7)   NOT NULL DEFAULT 'ATIVO',   -- P8.2: novo cadastro nasce ATIVO

    /* RNF0081 – unicidade do código do fornecedor */
    CONSTRAINT pk_fornecedor PRIMARY KEY (codigo),

    /* RN0083 / CA03 – CNPJ único, independentemente do status (a coluna status não participa) */
    CONSTRAINT uk_fornecedor_cnpj UNIQUE (cnpj),

    /* P8.2 / A4.4 / A5.4 – status ATIVO ou INATIVO */
    CONSTRAINT ck_fornecedor_status CHECK (status IN ('ATIVO', 'INATIVO')),

    /* RN0081 / P6 / CA02 – obrigatoriedade: além de NOT NULL, valor em branco não conta como preenchido */
    CONSTRAINT ck_fornecedor_razao_social_preenchida  CHECK (BTRIM(razao_social)  <> ''),
    CONSTRAINT ck_fornecedor_nome_fantasia_preenchido CHECK (BTRIM(nome_fantasia) <> ''),
    CONSTRAINT ck_fornecedor_cnpj_preenchido          CHECK (BTRIM(cnpj)          <> ''),
    CONSTRAINT ck_fornecedor_email_preenchido         CHECK (BTRIM(email)         <> '')
);

/* RN0083 – o mesmo CNPJ com ou sem pontuação (ex.: 11.222.333/0001-81 e 11222333000181)
   é o mesmo CNPJ. Índice único sobre o valor normalizado (somente letras e dígitos). Ver AMB-07. */
CREATE UNIQUE INDEX ux_fornecedor_cnpj_normalizado
    ON fornecedor (UPPER(REGEXP_REPLACE(cnpj, '[^A-Za-z0-9]', '', 'g')));

/* ----------------------------------------------------------------------------
   3. TELEFONE E ENDEREÇO (P4.2, P4.3) – 1:1 com o fornecedor (PK compartilhada). Ver AMB-12.
   ---------------------------------------------------------------------------- */

CREATE TABLE telefone_fornecedor (
    cod_fornecedor     VARCHAR(10)  NOT NULL,
    id_tipo_telefone   SMALLINT     NOT NULL,      -- RN0081
    ddd                VARCHAR(2)   NOT NULL,      -- RN0081 (Numérico, tam. 2)
    numero_telefone    VARCHAR(9)   NOT NULL,      -- RN0081 (Numérico, tam. 9)
    CONSTRAINT pk_telefone_fornecedor PRIMARY KEY (cod_fornecedor),
    CONSTRAINT fk_telefone_fornecedor_fornecedor FOREIGN KEY (cod_fornecedor)
        REFERENCES fornecedor (codigo) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_telefone_fornecedor_tipo FOREIGN KEY (id_tipo_telefone)
        REFERENCES tipo_telefone (id_tipo_telefone) ON DELETE RESTRICT ON UPDATE RESTRICT,
    /* "Numérico" (11.3): somente dígitos; guardado como texto para não perder zeros à esquerda (AMB-06) */
    CONSTRAINT ck_telefone_fornecedor_ddd_numerico    CHECK (ddd ~ '^[0-9]+$'),
    CONSTRAINT ck_telefone_fornecedor_numero_numerico CHECK (numero_telefone ~ '^[0-9]+$')
);

CREATE TABLE endereco_fornecedor (
    cod_fornecedor      VARCHAR(10)  NOT NULL,
    id_tipo_logradouro  SMALLINT     NOT NULL,     -- RN0082
    logradouro          VARCHAR(100) NOT NULL,     -- RN0082
    numero              VARCHAR(10)  NOT NULL,     -- RN0082 (Alfanumérico)
    complemento         VARCHAR(60),               -- RN0082 – único campo opcional
    bairro              VARCHAR(60)  NOT NULL,     -- RN0082
    cep                 VARCHAR(8)   NOT NULL,     -- RN0082 (Numérico, tam. 8)
    cidade              VARCHAR(60)  NOT NULL,     -- RN0082
    id_estado           SMALLINT     NOT NULL,     -- RN0082
    id_pais             SMALLINT     NOT NULL,     -- RN0082
    CONSTRAINT pk_endereco_fornecedor PRIMARY KEY (cod_fornecedor),
    CONSTRAINT fk_endereco_fornecedor_fornecedor FOREIGN KEY (cod_fornecedor)
        REFERENCES fornecedor (codigo) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_endereco_fornecedor_tipo_logradouro FOREIGN KEY (id_tipo_logradouro)
        REFERENCES tipo_logradouro (id_tipo_logradouro) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_endereco_fornecedor_estado FOREIGN KEY (id_estado)
        REFERENCES estado (id_estado) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_endereco_fornecedor_pais FOREIGN KEY (id_pais)
        REFERENCES pais (id_pais) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_endereco_fornecedor_logradouro_preenchido CHECK (BTRIM(logradouro) <> ''),
    CONSTRAINT ck_endereco_fornecedor_numero_preenchido     CHECK (BTRIM(numero)     <> ''),
    CONSTRAINT ck_endereco_fornecedor_bairro_preenchido     CHECK (BTRIM(bairro)     <> ''),
    CONSTRAINT ck_endereco_fornecedor_cidade_preenchida     CHECK (BTRIM(cidade)     <> ''),
    CONSTRAINT ck_endereco_fornecedor_cep_numerico          CHECK (cep ~ '^[0-9]+$'),
    /* complemento é opcional, mas, se informado, não pode ser apenas espaços */
    CONSTRAINT ck_endereco_fornecedor_complemento_nao_vazio CHECK (complemento IS NULL OR BTRIM(complemento) <> '')
);

/* ----------------------------------------------------------------------------
   4. LOG DE TRANSAÇÃO (RNF0012, CA08, P8.3) e MOTIVOS DE INATIVAÇÃO/ATIVAÇÃO (RN0084, RN0085)
      Ver AMB-03, AMB-04, AMB-05 e AMB-11.
   ---------------------------------------------------------------------------- */

/* Uma linha por operação de escrita: data, hora e usuário responsável (RNF0012). */
CREATE TABLE log_fornecedor (
    id_log          BIGINT       GENERATED ALWAYS AS IDENTITY,
    cod_fornecedor  VARCHAR(10)  NOT NULL,
    operacao        VARCHAR(10)  NOT NULL,
    data_hora       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,   -- data e hora
    usuario         VARCHAR(60)  NOT NULL,                             -- usuário responsável
    CONSTRAINT pk_log_fornecedor PRIMARY KEY (id_log),
    CONSTRAINT fk_log_fornecedor_fornecedor FOREIGN KEY (cod_fornecedor)
        REFERENCES fornecedor (codigo) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_log_fornecedor_operacao
        CHECK (operacao IN ('INCLUSAO', 'ALTERACAO', 'INATIVACAO', 'ATIVACAO')),     -- CA08
    CONSTRAINT ck_log_fornecedor_usuario_preenchido CHECK (BTRIM(usuario) <> ''),
    /* permite que inativação/ativação referenciem o log garantindo o tipo da operação */
    CONSTRAINT uk_log_fornecedor_id_operacao UNIQUE (id_log, operacao)
);

/* "Dados alterados" (RNF0012): um registro por campo modificado, com o valor anterior e o novo.
   Inclusão: valor_anterior nulo. Inativação/ativação: campo 'status'. */
CREATE TABLE log_fornecedor_dado_alterado (
    id_log          BIGINT       NOT NULL,
    campo           VARCHAR(40)  NOT NULL,
    valor_anterior  VARCHAR(100),
    valor_novo      VARCHAR(100),
    CONSTRAINT pk_log_fornecedor_dado_alterado PRIMARY KEY (id_log, campo),
    CONSTRAINT fk_log_dado_alterado_log FOREIGN KEY (id_log)
        REFERENCES log_fornecedor (id_log) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_log_dado_alterado_houve_mudanca CHECK (valor_anterior IS DISTINCT FROM valor_novo)
);

/* RN0084 / A4.4 – categoria e justificativa de cada inativação (histórico completo). */
CREATE TABLE inativacao_fornecedor (
    id_log                   BIGINT       NOT NULL,
    operacao                 VARCHAR(10)  NOT NULL DEFAULT 'INATIVACAO',   -- discriminador (integridade com o log)
    id_categoria_inativacao  SMALLINT     NOT NULL,
    justificativa            VARCHAR(255) NOT NULL,
    CONSTRAINT pk_inativacao_fornecedor PRIMARY KEY (id_log),
    CONSTRAINT ck_inativacao_fornecedor_operacao CHECK (operacao = 'INATIVACAO'),
    CONSTRAINT fk_inativacao_fornecedor_log FOREIGN KEY (id_log, operacao)
        REFERENCES log_fornecedor (id_log, operacao) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_inativacao_fornecedor_categoria FOREIGN KEY (id_categoria_inativacao)
        REFERENCES categoria_inativacao (id_categoria_inativacao) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_inativacao_fornecedor_justificativa_preenchida CHECK (BTRIM(justificativa) <> '')   -- E4 / CA06
);

/* RN0085 / A5.4 – categoria e justificativa de cada ativação (histórico completo). */
CREATE TABLE ativacao_fornecedor (
    id_log                 BIGINT       NOT NULL,
    operacao               VARCHAR(10)  NOT NULL DEFAULT 'ATIVACAO',
    id_categoria_ativacao  SMALLINT     NOT NULL,
    justificativa          VARCHAR(255) NOT NULL,
    CONSTRAINT pk_ativacao_fornecedor PRIMARY KEY (id_log),
    CONSTRAINT ck_ativacao_fornecedor_operacao CHECK (operacao = 'ATIVACAO'),
    CONSTRAINT fk_ativacao_fornecedor_log FOREIGN KEY (id_log, operacao)
        REFERENCES log_fornecedor (id_log, operacao) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_ativacao_fornecedor_categoria FOREIGN KEY (id_categoria_ativacao)
        REFERENCES categoria_ativacao (id_categoria_ativacao) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_ativacao_fornecedor_justificativa_preenchida CHECK (BTRIM(justificativa) <> '')     -- E4 / CA06
);

/* ----------------------------------------------------------------------------
   5. REGRAS GATILHO
   ---------------------------------------------------------------------------- */

/* UC 3 (Descrição) – "O fornecedor não é excluído da base"; RN0081/RN0082 – telefone e endereço
   são obrigatórios e, portanto, também não podem ser removidos. */
CREATE FUNCTION fn_bloqueia_exclusao() RETURNS TRIGGER
LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'Exclusão não permitida em %: o fornecedor é inativado, não excluído (UC CDU01).', TG_TABLE_NAME
        USING ERRCODE = '23001';  -- restrict_violation
END;
$$;

CREATE TRIGGER trg_fornecedor_sem_exclusao
    BEFORE DELETE ON fornecedor FOR EACH ROW EXECUTE FUNCTION fn_bloqueia_exclusao();
CREATE TRIGGER trg_telefone_fornecedor_sem_exclusao
    BEFORE DELETE ON telefone_fornecedor FOR EACH ROW EXECUTE FUNCTION fn_bloqueia_exclusao();
CREATE TRIGGER trg_endereco_fornecedor_sem_exclusao
    BEFORE DELETE ON endereco_fornecedor FOR EACH ROW EXECUTE FUNCTION fn_bloqueia_exclusao();

/* RN0081 / RN0082 – todo fornecedor possui telefone e endereço. A verificação é adiada para o
   COMMIT, pois o fornecedor (e seu código) é gravado antes de telefone e endereço. */
CREATE FUNCTION fn_fornecedor_exige_telefone_e_endereco() RETURNS TRIGGER
LANGUAGE plpgsql AS $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM telefone_fornecedor WHERE cod_fornecedor = NEW.codigo) THEN
        RAISE EXCEPTION 'RN0081: o fornecedor % deve possuir telefone.', NEW.codigo
            USING ERRCODE = '23514';  -- check_violation
    END IF;
    IF NOT EXISTS (SELECT 1 FROM endereco_fornecedor WHERE cod_fornecedor = NEW.codigo) THEN
        RAISE EXCEPTION 'RN0082: o fornecedor % deve possuir endereço.', NEW.codigo
            USING ERRCODE = '23514';
    END IF;
    RETURN NULL;
END;
$$;

CREATE CONSTRAINT TRIGGER trg_fornecedor_exige_telefone_e_endereco
    AFTER INSERT ON fornecedor
    DEFERRABLE INITIALLY DEFERRED
    FOR EACH ROW EXECUTE FUNCTION fn_fornecedor_exige_telefone_e_endereco();

/* ----------------------------------------------------------------------------
   6. ÍNDICES DE APOIO À BUSCA (P1.1, P1.2, RNF0011, CA04)
      codigo -> pk_fornecedor | cnpj -> uk_fornecedor_cnpj
   ---------------------------------------------------------------------------- */
CREATE INDEX ix_fornecedor_razao_social        ON fornecedor (razao_social);
CREATE INDEX ix_fornecedor_nome_fantasia       ON fornecedor (nome_fantasia);
CREATE INDEX ix_fornecedor_status              ON fornecedor (status);
CREATE INDEX ix_endereco_fornecedor_cidade     ON endereco_fornecedor (cidade);
CREATE INDEX ix_endereco_fornecedor_id_estado  ON endereco_fornecedor (id_estado);
CREATE INDEX ix_log_fornecedor_cod_fornecedor  ON log_fornecedor (cod_fornecedor, data_hora);


COMMIT;
