/* ==========================================================================
   Repositório de fornecedores – integração com a API REST do back-end.
   --------------------------------------------------------------------------
   Antes (Etapa 1) os dados eram simulados em sessionStorage. Nesta etapa todos
   os métodos chamam os endpoints implementados em com.fornecedores.controller,
   que persistem no PostgreSQL (dados/01_ddl_cdu01_fornecedores.sql).
   A interface pública permanece a mesma para não alterar as telas.
   ========================================================================== */
window.LES = window.LES || {};

(function () {
  function numero(valor) {
    if (valor === '' || valor === null || valor === undefined) return null;
    var n = Number(valor);
    return isNaN(n) ? null : n;
  }

  /* Converte o objeto do formulário para o contrato da API (FornecedorRequest). */
  function paraRequisicao(f) {
    return {
      razaoSocial: f.razaoSocial,
      nomeFantasia: f.nomeFantasia,
      cnpj: f.cnpj,
      email: f.email,
      telefone: {
        tipoTelefone: numero(f.telefone.tipoTelefone),
        ddd: f.telefone.ddd,
        numeroTelefone: f.telefone.numeroTelefone
      },
      endereco: {
        tipoLogradouro: numero(f.endereco.tipoLogradouro),
        logradouro: f.endereco.logradouro,
        numero: f.endereco.numero,
        complemento: f.endereco.complemento,
        bairro: f.endereco.bairro,
        cep: f.endereco.cep,
        cidade: f.endereco.cidade,
        estado: numero(f.endereco.estado),
        pais: numero(f.endereco.pais)
      }
    };
  }

  LES.repositorio = {
    /** P1.2 / RF0085 – consulta com filtros combinados ou isolados (CA04). */
    buscar: function (parametros) {
      var query = new URLSearchParams();
      ['codigo', 'razaoSocial', 'nomeFantasia', 'cnpj', 'cidade', 'estado'].forEach(function (nome) {
        var valor = parametros[nome];
        if (valor !== undefined && valor !== null && String(valor).trim() !== '') {
          query.set(nome, String(valor).trim());
        }
      });
      /* "Todos" = ausência de filtro de status (11.1). */
      if (parametros.status && parametros.status !== 'TODOS') {
        query.set('status', parametros.status);
      }
      var qs = query.toString();
      return LES.http.requisitar('GET', '/fornecedores' + (qs ? '?' + qs : ''));
    },

    /** A2.1 – consulta pontual: todos os dados do fornecedor. */
    obterPorCodigo: function (codigo) {
      return LES.http.requisitar('GET', '/fornecedores/' + encodeURIComponent(codigo))
        .catch(function (erro) {
          if (erro && erro.status === 404) return null;
          throw erro;
        });
    },

    /** P8 – inclusão (POST, código gerado pelo banco) ou alteração (PUT, mantém status). */
    salvar: function (fornecedor) {
      var corpo = paraRequisicao(fornecedor);
      if (fornecedor.codigo) {
        return LES.http.requisitar('PUT', '/fornecedores/' + encodeURIComponent(fornecedor.codigo), corpo);
      }
      return LES.http.requisitar('POST', '/fornecedores', corpo);
    },

    /** A4.4 / A5.4 - inativação ou ativação com categoria e justificativa. */
    alterarStatus: function (codigo, novoStatus, categoria, justificativa) {
      var operacao = novoStatus === LES.STATUS.INATIVO ? 'inativar' : 'ativar';
      return LES.http.requisitar('PATCH', '/fornecedores/' + encodeURIComponent(codigo) + '/' + operacao, {
        categoria: numero(categoria),
        justificativa: justificativa
      });
    }
  };
})();
