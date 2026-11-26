/* ==========================================================================
   Tela 11.3 – Cadastro de Fornecedor.
   Uma única tela para inclusão (P4/P5), alteração (A3) e visualização (A1).
   Modo definido pelo parâmetro de URL "modo": incluir | alterar | visualizar.
   A persistência é feita pela API REST (POST/PUT /api/fornecedores), que grava
   no PostgreSQL e registra o log de transação (RNF0012).
   ========================================================================== */
(function () {
  var MODOS = {
    incluir: { titulo: 'Novo fornecedor', permissao: 'FORNECEDOR_INCLUIR' },
    alterar: { titulo: 'Alterar fornecedor', permissao: 'FORNECEDOR_ALTERAR' },
    visualizar: { titulo: 'Visualizar fornecedor', permissao: null }
  };

  var modo = LES.nav.parametro('modo');
  var codigo = LES.nav.parametro('codigo');
  if (!MODOS[modo]) { LES.nav.voltarParaBusca(); return; }

  var form = document.getElementById('formFornecedor');
  var resumo = document.getElementById('resumoErros');
  var btnSalvar = document.getElementById('btnSalvar');
  var btnCancelar = document.getElementById('btnCancelar');

  document.getElementById('tituloTela').textContent = MODOS[modo].titulo;
  document.title = MODOS[modo].titulo + ' – CDU01';

  /* ---------- Conversão formulário <-> objeto ---------- */
  function lerFormulario() {
    return {
      codigo: form.codigo.value || undefined,
      razaoSocial: form.razaoSocial.value.trim(),
      nomeFantasia: form.nomeFantasia.value.trim(),
      cnpj: form.cnpj.value.trim(),
      email: form.email.value.trim(),
      telefone: {
        tipoTelefone: form.tipoTelefone.value,
        ddd: form.ddd.value.trim(),
        numeroTelefone: form.numeroTelefone.value.trim()
      },
      endereco: {
        tipoLogradouro: form.tipoLogradouro.value,
        logradouro: form.logradouro.value.trim(),
        numero: form.numero.value.trim(),
        complemento: form.complemento.value.trim(),
        bairro: form.bairro.value.trim(),
        cep: form.cep.value.trim(),
        cidade: form.cidade.value.trim(),
        estado: form.estado.value,
        pais: form.pais.value
      }
    };
  }

  function preencherFormulario(f) {
    form.codigo.value = f.codigo;
    form.status.value = f.status === LES.STATUS.ATIVO ? 'Ativo' : 'Inativo';
    form.razaoSocial.value = f.razaoSocial;
    form.nomeFantasia.value = f.nomeFantasia;
    form.cnpj.value = f.cnpj;
    form.email.value = f.email;

    form.tipoTelefone.value = f.telefone.tipoTelefone ? f.telefone.tipoTelefone.id : '';
    form.ddd.value = f.telefone.ddd;
    form.numeroTelefone.value = f.telefone.numeroTelefone;

    form.tipoLogradouro.value = f.endereco.tipoLogradouro ? f.endereco.tipoLogradouro.id : '';
    form.logradouro.value = f.endereco.logradouro;
    form.numero.value = f.endereco.numero;
    form.complemento.value = f.endereco.complemento || '';
    form.bairro.value = f.endereco.bairro;
    form.cep.value = f.endereco.cep;
    form.cidade.value = f.endereco.cidade;
    form.estado.value = f.endereco.estado ? f.endereco.estado.id : '';
    form.pais.value = f.endereco.pais ? f.endereco.pais.id : '';
  }

  /* ---------- Modo da tela ---------- */
  function aplicarSomenteLeitura() {
    Array.prototype.forEach.call(form.elements, function (el) {
      if (el.tagName === 'SELECT') el.disabled = true;
      else if (el.tagName === 'INPUT') el.readOnly = true;
    });
    form.codigo.tabIndex = 0;
    form.status.tabIndex = 0;
    document.getElementById('grupoStatus').hidden = false; // A1.1: além do status do fornecedor
    document.getElementById('legendaObrigatorio').hidden = true;
    Array.prototype.forEach.call(form.querySelectorAll('.obrig'), function (o) { o.hidden = true; });
    btnSalvar.hidden = true; // visualização não grava dados
  }

  /* ---------- P6 – verificar dados obrigatórios (E1) ---------- */
  function camposObrigatorios() {
    return Array.prototype.slice.call(form.querySelectorAll('[aria-required="true"]'));
  }

  function validar() {
    var pendentes = [];
    camposObrigatorios().forEach(function (campo) {
      if (campo.value.trim() === '') {
        LES.ui.marcarErro(campo, 'Campo obrigatório não preenchido.');
        pendentes.push(campo);
      } else {
        LES.ui.limparErro(campo);
      }
    });
    return pendentes;
  }

  /* ---------- Exibição de erros devolvidos pela API ---------- */
  function mostrarErro(erro) {
    var texto = LES.http.mensagemDeErro(erro);
    if (erro && erro.campos && erro.campos.length) {
      var elementos = [];
      erro.campos.forEach(function (id) {
        var campo = document.getElementById(id);
        if (campo) {
          LES.ui.marcarErro(campo, 'Campo obrigatório ou valor inválido.');
          elementos.push(campo);
        }
      });
      LES.ui.mostrarResumoErros(resumo, texto, elementos);
    } else {
      if (erro && erro.erro === 'CNPJ_DUPLICADO') {
        LES.ui.marcarErro(form.cnpj, texto); // E2
      }
      LES.ui.mostrarMensagem(resumo, 'erro', texto);
    }
    resumo.focus();
  }

  /* ---------- Carregamento da tela ---------- */
  function iniciar() {
    /* Domínios do banco (RNF0013) */
    LES.ui.preencherCombo(form.tipoTelefone, LES.dominios.tiposTelefone, 'Selecione');
    LES.ui.preencherCombo(form.tipoLogradouro, LES.dominios.tiposLogradouro, 'Selecione');
    LES.ui.preencherCombo(form.estado, LES.dominios.estados.map(function (e) {
      return { id: e.id, nome: LES.ui.rotuloEstado(e) };
    }), 'Selecione');
    LES.ui.preencherCombo(form.pais, LES.dominios.paises, 'Selecione');

    /* Campos numéricos aceitam somente dígitos */
    ['ddd', 'numeroTelefone', 'cep'].forEach(function (id) { LES.ui.somenteDigitos(form[id]); });

    camposObrigatorios().forEach(function (campo) {
      var evento = campo.tagName === 'SELECT' ? 'change' : 'input';
      campo.addEventListener(evento, function () {
        if (campo.value.trim() !== '') LES.ui.limparErro(campo);
      });
    });

    /* P5 / A3.2 – Salvar e Cancelar */
    form.addEventListener('submit', function (ev) {
      ev.preventDefault();
      if (modo === 'visualizar') return;

      var pendentes = validar();
      if (pendentes.length > 0) {
        /* E1 – exibe os campos pendentes e mantém os dados já digitados */
        LES.ui.mostrarResumoErros(resumo, 'Preencha os campos obrigatórios destacados.', pendentes);
        pendentes[0].focus();
        return;
      }
      LES.ui.limparMensagem(resumo);

      btnSalvar.disabled = true;
      var textoBotao = btnSalvar.textContent;
      btnSalvar.textContent = 'Salvando...';
      /* P8 - persistência no banco. A unicidade do CNPJ (P7) é verificada no back-end. */
      LES.repositorio.salvar(lerFormulario()).then(function (salvo) {
        var texto = 'Operação efetuada com sucesso.';
        if (modo === 'incluir') texto += ' Código do fornecedor: ' + salvo.codigo + '.'; // P8.1
        LES.sessao.definirMensagem(texto);
        LES.nav.voltarParaBusca(); // P8.4
      }).catch(function (erro) {
        btnSalvar.disabled = false;
        btnSalvar.textContent = textoBotao;
        mostrarErro(erro);
      });
    });

    btnCancelar.addEventListener('click', function () {
      LES.nav.voltarParaBusca(); // P5 'b', A3.2 'b' e A1.2: volta a P1.2
    });

    if (modo === 'incluir') {
      form.codigo.placeholder = 'Gerado pelo sistema';
      var busca = LES.sessao.obterBusca();
      if (busca && busca.cnpj) form.cnpj.value = busca.cnpj; // P4.1 – CNPJ da consulta
      btnSalvar.setAttribute('data-permissao', MODOS.incluir.permissao);
      LES.habilitar(btnSalvar, true);
      return Promise.resolve();
    }

    /* A2.1 – consulta pontual do fornecedor selecionado */
    return LES.repositorio.obterPorCodigo(codigo).then(function (f) {
      if (!f) { LES.nav.voltarParaBusca(); return; }
      preencherFormulario(f);
      if (modo === 'visualizar') {
        aplicarSomenteLeitura();
      } else {
        btnSalvar.setAttribute('data-permissao', MODOS.alterar.permissao); // A3.1 – código segue não editável
        LES.habilitar(btnSalvar, true);
      }
    }).catch(function (erro) {
      LES.ui.mostrarMensagem(resumo, 'erro', LES.http.mensagemDeErro(erro));
    });
  }

  LES.dominios.carregar().then(iniciar).catch(function (erro) {
    LES.ui.mostrarMensagem(resumo, 'erro', LES.http.mensagemDeErro(erro));
  });
})();
