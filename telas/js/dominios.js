/* ==========================================================================
   Domínios (pré-condição 7.2 / RNF0013).
   --------------------------------------------------------------------------
   Na Etapa 1 os valores eram fixos neste arquivo. Agora são carregados do
   banco de dados (tabelas de domínio criadas por 02_dominios_...sql) por meio
   de GET /api/dominios, garantindo que os comboboxes usem exatamente os
   identificadores gravados nas chaves estrangeiras.
   ========================================================================== */
window.LES = window.LES || {};

LES.dominios = {
  tiposTelefone: [],
  tiposLogradouro: [],
  estados: [],
  paises: [],
  categoriasInativacao: [],
  categoriasAtivacao: [],
  statusFornecedor: [],

  _promessa: null,

  /* Carrega os domínios uma única vez por página. Retorna uma Promise. */
  carregar: function () {
    if (this._promessa) return this._promessa;
    var self = this;

    this._promessa = LES.http.requisitar('GET', '/dominios').then(function (dados) {
      self.tiposTelefone = dados.tiposTelefone || [];
      self.tiposLogradouro = dados.tiposLogradouro || [];
      self.estados = dados.estados || [];
      self.paises = dados.paises || [];
      self.categoriasInativacao = dados.categoriasInativacao || [];
      self.categoriasAtivacao = dados.categoriasAtivacao || [];
      self.statusFornecedor = dados.statusFornecedor || [];
      return self;
    });

    return this._promessa;
  }
};

LES.STATUS = { ATIVO: 'ATIVO', INATIVO: 'INATIVO' };
