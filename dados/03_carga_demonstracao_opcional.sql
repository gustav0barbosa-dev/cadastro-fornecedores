/* ============================================================================
   CDU01 – Manter Cadastro de Fornecedores | E-commerce de Livros
   Etapa 3 – CARGA OPCIONAL DE DEMONSTRAÇÃO
   ----------------------------------------------------------------------------
   Este script NÃO faz parte da implantação. Ele existe apenas para deixar a
   tela de busca com dados para apresentação/teste.
   Decisão AMB-09: os fornecedores NÃO são pré-carregados pelo script de
   domínios (02_dominios_...); por isso esta carga é separada e opcional.

   Executar APÓS 01_ddl_... e 02_dominios_.... Exemplo com o container do
   docker-compose.yml:
     docker exec -i fornecedores-db psql -U fornecedores -d fornecedores \
       < dados/03_carga_demonstracao_opcional.sql
   ============================================================================ */

BEGIN;

/* Fornecedores 1..4 ATIVOS e 5..6 INATIVOS (P8.2 / A4.4). */
INSERT INTO fornecedor (codigo, razao_social, nome_fantasia, cnpj, email, status) VALUES
    ('FOR0000001', 'Distribuidora Páginas Abertas Ltda', 'Páginas Abertas',
     '11.222.333/0001-81', 'contato@paginasabertas.com.br', 'ATIVO'),
    ('FOR0000002', 'Editora Horizonte S.A.', 'Horizonte Livros',
     '22.333.444/0001-92', 'vendas@horizontelivros.com.br', 'ATIVO'),
    ('FOR0000003', 'Livraria Atacadista Sul Ltda', 'Sul Atacado',
     '33.444.555/0001-03', 'comercial@sulatacado.com.br', 'INATIVO'),
    ('FOR0000004', 'Cia. Brasileira de Papel e Livros Ltda', 'Papel & Livros',
     '44.555.666/0001-14', 'fornecedor@papelelivros.com.br', 'ATIVO'),
    ('FOR0000005', 'Grupo Editorial Aurora Eireli', 'Aurora Editorial',
     '55.666.777/0001-25', 'atendimento@aurora.com.br', 'ATIVO'),
    ('FOR0000006', 'Distribuidora Nordeste de Livros Ltda', 'Nordeste Livros',
     '66.777.888/0001-36', 'contato@nordestelivros.com.br', 'INATIVO');

/* RN0081 – tipo (2 = Comercial, 3 = Celular), DDD e número. */
INSERT INTO telefone_fornecedor (cod_fornecedor, id_tipo_telefone, ddd, numero_telefone) VALUES
    ('FOR0000001', 2, '11', '30001234'),
    ('FOR0000002', 2, '21', '25557890'),
    ('FOR0000003', 2, '51', '32214567'),
    ('FOR0000004', 3, '31', '988776655'),
    ('FOR0000005', 2, '41', '33227788'),
    ('FOR0000006', 2, '81', '34456677');

/* RN0082 – tipo de logradouro (2 = Avenida, 6 = Rua), estado e país (30 = Brasil). */
INSERT INTO endereco_fornecedor
    (cod_fornecedor, id_tipo_logradouro, logradouro, numero, complemento,
     bairro, cep, cidade, id_estado, id_pais) VALUES
    ('FOR0000001', 6, 'Augusta', '1500', 'Sala 12', 'Consolação', '01304001', 'São Paulo', 25, 30),
    ('FOR0000002', 2, 'Rio Branco', '156', NULL, 'Centro', '20040901', 'Rio de Janeiro', 19, 30),
    ('FOR0000003', 2, 'Borges de Medeiros', '2200', 'Andar 3', 'Praia de Belas', '90110150', 'Porto Alegre', 21, 30),
    ('FOR0000004', 6, 'da Bahia', '1148', NULL, 'Centro', '30160011', 'Belo Horizonte', 13, 30),
    ('FOR0000005', 6, 'XV de Novembro', '700', 'Conj. 4', 'Centro', '80020310', 'Curitiba', 16, 30),
    ('FOR0000006', 2, 'Conde da Boa Vista', '800', NULL, 'Boa Vista', '50060004', 'Recife', 17, 30);

/* RNF0012 / A4.4 – histórico mínimo para os dois fornecedores inativos. */
WITH log3 AS (
    INSERT INTO log_fornecedor (cod_fornecedor, operacao, usuario)
    VALUES ('FOR0000003', 'INATIVACAO', 'admin') RETURNING id_log
)
INSERT INTO inativacao_fornecedor (id_log, id_categoria_inativacao, justificativa)
SELECT id_log, 1, 'Fornecedor encerrou as atividades.' FROM log3;

WITH log6 AS (
    INSERT INTO log_fornecedor (cod_fornecedor, operacao, usuario)
    VALUES ('FOR0000006', 'INATIVACAO', 'admin') RETURNING id_log
)
INSERT INTO inativacao_fornecedor (id_log, id_categoria_inativacao, justificativa)
SELECT id_log, 2, 'Descumprimento de prazos de entrega.' FROM log6;

/* Mantém a sequência de códigos à frente dos registros de demonstração (RNF0081). */
SELECT setval('seq_codigo_fornecedor', 6, true);

COMMIT;
