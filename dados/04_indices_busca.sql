/* ============================================================================
   CDU01 – Índices opcionais de apoio à busca textual (P1.1 / RNF0011).
   ----------------------------------------------------------------------------
   A busca da tela 11.1 usa LIKE '%termo%' em razão social, nome fantasia,
   cidade e CNPJ normalizado. Os índices B-tree do DDL principal não ajudam
   nesse tipo de comparação; a extensão pg_trgm permite índices GIN que
   aceleram ILIKE/LIKE com curinga à esquerda.

   Este script é OPCIONAL. O sistema funciona sem ele; em bases pequenas a
   diferença é imperceptível. Execute-o depois do DDL e dos domínios:

     psql -U postgres -d fornecedores -f dados/04_indices_busca.sql

   Requer permissão para CREATE EXTENSION. Em PostgreSQL gerenciado, habilite
   a extensão pg_trgm pelo painel do provedor antes de executar.
   ============================================================================ */

BEGIN;

CREATE EXTENSION IF NOT EXISTS pg_trgm;

/* Busca por razão social / nome fantasia (UPPER(...) LIKE UPPER('%...%')). */
CREATE INDEX IF NOT EXISTS ix_fornecedor_razao_social_trgm
    ON fornecedor USING GIN (UPPER(razao_social) gin_trgm_ops);

CREATE INDEX IF NOT EXISTS ix_fornecedor_nome_fantasia_trgm
    ON fornecedor USING GIN (UPPER(nome_fantasia) gin_trgm_ops);

/* Busca por cidade do endereço. */
CREATE INDEX IF NOT EXISTS ix_endereco_fornecedor_cidade_trgm
    ON endereco_fornecedor USING GIN (UPPER(cidade) gin_trgm_ops);

/* Busca por CNPJ normalizado (sem pontuação). */
CREATE INDEX IF NOT EXISTS ix_fornecedor_cnpj_normalizado_trgm
    ON fornecedor USING GIN (UPPER(REGEXP_REPLACE(cnpj, '[^A-Za-z0-9]', '', 'g')) gin_trgm_ops);

COMMIT;
