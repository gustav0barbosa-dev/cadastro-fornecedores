/* ==========================================================================
   Telas 11.1 (Busca) e 11.2 (Resultado da Busca) – fluxos P1, P2 e E3.
   Os dados vêm da API REST (GET /api/fornecedores) e os domínios de
   GET /api/dominios (RNF0013).
   ========================================================================== */
(function () {
  var form = document.getElementById('formBusca');
  var campos = ['codigo', 'razaoSocial', 'nomeFantasia', 'cnpj', 'cidade', 'estado', 'status'];
  var elMensagem = document.getElementById('mensagem');
  var corpo = document.getElementById('corpoResultado');

  var botoes = {
    buscar: document.getElementById('btnBuscar'),
    novo: document.getElementById('btnNovo'),
    visualizar: document.getElementById('btnVisualizar'),
    alterar: document.getElementById('btnAlterar'),
    inativar: document.getElementById('btnInativar'),
    ativar: document.getElementById('btnAtivar')
  };

  var resultados = [];
  var selecionado = null;

  function falhar(erro) {
    LES.ui.mostrarMensagem(elMensagem, 'erro', LES.http.mensagemDeErro(erro));
  }

  /* ---------- Parâmetros ---------- */
  function lerParametros() {
    var p = {};
    campos.forEach(function (nome) { p[nome] = form[nome].value.trim(); });
    return p;
  }
  function restaurarParametros(p) {
    campos.forEach(function (nome) { if (p[nome] !== undefined) form[nome].value = p[nome]; });
  }

  /* ---------- Estado dos botões (P1.3 e P2) ---------- */
  function atualizarBotoes() {
    var temSelecao = selecionado !== null;
    LES.habilitar(botoes.visualizar, temSelecao);
    LES.habilitar(botoes.alterar, temSelecao);
    LES.habilitar(botoes.inativar, temSelecao && selecionado.status === LES.STATUS.ATIVO);
    LES.habilitar(botoes.ativar, temSelecao && selecionado.status === LES.STATUS.INATIVO);
  }

  /* Novo: habilitado após a consulta; desabilitado quando os parâmetros são modificados (P1.3, CA05) */
  function aoModificarParametros() { LES.habilitar(botoes.novo, false); }

  /* ---------- Tabela ---------- */
  function celula(texto) {
    var td = document.createElement('td');
    td.textContent = texto;
    return td;
  }

  function selecionar(fornecedor, linha) {
    selecionado = fornecedor;
    Array.prototype.forEach.call(corpo.querySelectorAll('tr'), function (tr) { tr.classList.remove('selecionada'); });
    linha.classList.add('selecionada');
    linha.querySelector('input[type="radio"]').checked = true;
    atualizarBotoes();
  }

  function renderizar() {
    corpo.innerHTML = '';
    selecionado = null;

    if (resultados.length === 0) {
      /* E3 – nenhum fornecedor encontrado, na própria tela de pesquisa */
      LES.ui.mostrarMensagem(elMensagem, 'info', 'Não foram encontrados fornecedores para os parâmetros informados.');
      var vazia = document.createElement('tr');
      vazia.className = 'sem-resultado';
      var td = celula('Nenhum fornecedor encontrado.');
      td.colSpan = 8;
      vazia.appendChild(td);
      corpo.appendChild(vazia);
      atualizarBotoes();
      return;
    }

    resultados.forEach(function (f, i) {
      var tr = document.createElement('tr');
      tr.tabIndex = -1;

      var tdSel = document.createElement('td');
      tdSel.className = 'col-selecao';
      var radio = document.createElement('input');
      radio.type = 'radio';
      radio.name = 'fornecedorSelecionado';
      radio.value = f.codigo;
      radio.id = 'sel' + i;
      radio.setAttribute('aria-label', 'Selecionar fornecedor ' + f.codigo + ' – ' + f.razaoSocial);
      tdSel.appendChild(radio);
      tr.appendChild(tdSel);

      tr.appendChild(celula(f.codigo));
      tr.appendChild(celula(f.razaoSocial));
      tr.appendChild(celula(f.nomeFantasia));
      tr.appendChild(celula(f.cnpj));
      tr.appendChild(celula(f.cidade));
      tr.appendChild(celula(f.estado));

      var tdStatus = document.createElement('td');
      var selo = document.createElement('span');
      selo.className = 'selo ' + (f.status === LES.STATUS.ATIVO ? 'selo-ativo' : 'selo-inativo');
      selo.textContent = f.status === LES.STATUS.ATIVO ? 'Ativo' : 'Inativo';
      tdStatus.appendChild(selo);
      tr.appendChild(tdStatus);

      /* Seleciona o registro ao clicar na linha ou ao marcar o botão de opção (somente um) */
      tr.addEventListener('click', function () { selecionar(f, tr); });
      radio.addEventListener('change', function () { selecionar(f, tr); });

      corpo.appendChild(tr);
    });
    atualizarBotoes();
  }

  /* ---------- P1.2 - Buscar (RNF0011: o servidor responde à consulta) ---------- */
  function definirCarregando(ativo) {
    if (ativo) {
      botoes.buscar.disabled = true;
    } else {
      LES.habilitar(botoes.buscar, true);
    }
    botoes.buscar.textContent = ativo ? 'Buscando...' : 'Buscar';
    document.getElementById('tabelaResultado').setAttribute('aria-busy', ativo ? 'true' : 'false');
  }

  function executarBusca() {
    var params = lerParametros();
    LES.ui.limparMensagem(elMensagem);
    LES.sessao.salvarBusca(params);
    definirCarregando(true);

    return LES.repositorio.buscar(params).then(function (lista) {
      resultados = lista;
      renderizar();
      LES.habilitar(botoes.novo, true); // habilitado após a consulta, inclusive sem resultados (E3)
    }).catch(function (erro) {
      resultados = [];
      renderizar();
      falhar(erro);
    }).finally(function () {
      definirCarregando(false);
    });
  }

  /* ---------- P2 – opções sobre o fornecedor selecionado ---------- */
  botoes.novo.addEventListener('click', function () {
    /* O CNPJ usado na consulta é recuperado no cadastro (P1.3 / P4.1) via última busca salva */
    LES.nav.ir(LES.paginas.cadastro, { modo: 'incluir' });
  });
  botoes.visualizar.addEventListener('click', function () {
    LES.nav.ir(LES.paginas.cadastro, { modo: 'visualizar', codigo: selecionado.codigo });
  });
  botoes.alterar.addEventListener('click', function () {
    LES.nav.ir(LES.paginas.cadastro, { modo: 'alterar', codigo: selecionado.codigo });
  });
  botoes.inativar.addEventListener('click', function () {
    LES.nav.ir(LES.paginas.inativacao, { operacao: 'inativar', codigo: selecionado.codigo });
  });
  botoes.ativar.addEventListener('click', function () {
    LES.nav.ir(LES.paginas.inativacao, { operacao: 'ativar', codigo: selecionado.codigo });
  });

  /* ---------- Carregamento da tela ---------- */
  function iniciar() {
    /* Domínios (RNF0013): estados e opções de status */
    LES.ui.preencherCombo(form.estado, LES.dominios.estados.map(function (e) {
      return { id: e.id, nome: LES.ui.rotuloEstado(e) };
    }), 'Selecione');
    LES.ui.preencherCombo(form.status, LES.dominios.statusFornecedor);
    form.status.value = 'TODOS'; // valor padrão: Todos

    LES.habilitar(botoes.buscar, true);
    atualizarBotoes();

    form.addEventListener('input', aoModificarParametros);
    form.addEventListener('change', aoModificarParametros);
    form.addEventListener('submit', function (ev) {
      ev.preventDefault();
      executarBusca();
    });

    var textoFlash = LES.sessao.consumirMensagem();
    var retorno = LES.nav.consumirRetorno();

    if (retorno) {
      var anterior = LES.sessao.obterBusca();
      if (anterior) restaurarParametros(anterior);
      executarBusca().then(function () {
        if (textoFlash) LES.ui.mostrarMensagem(elMensagem, 'sucesso', textoFlash);
      });
    }
  }

  LES.dominios.carregar().then(iniciar).catch(falhar);
})();
