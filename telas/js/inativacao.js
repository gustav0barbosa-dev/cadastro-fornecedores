/* ==========================================================================
   Tela 11.4 – Inativação e Ativação de Fornecedor (A4 e A5).
   A mesma tela atende às duas operações; o parâmetro de URL "operacao"
   (inativar | ativar) altera o título e as categorias disponíveis.
   As categorias vêm das tabelas de domínio (RNF0013) e a gravação é feita
   pela API REST, que atualiza o status e persiste categoria/justificativa.
   ========================================================================== */
(function () {
  var OPERACOES = {
    inativar: {
      titulo: 'Inativar fornecedor',
      statusAtual: LES.STATUS.ATIVO,
      novoStatus: LES.STATUS.INATIVO,
      categorias: function () { return LES.dominios.categoriasInativacao; },
      permissao: 'FORNECEDOR_INATIVAR',
      rotuloCategoria: 'categoria de inativação',
      rotuloJustificativa: 'justificativa da inativação'
    },
    ativar: {
      titulo: 'Ativar fornecedor',
      statusAtual: LES.STATUS.INATIVO,
      novoStatus: LES.STATUS.ATIVO,
      categorias: function () { return LES.dominios.categoriasAtivacao; },
      permissao: 'FORNECEDOR_ATIVAR',
      rotuloCategoria: 'categoria de ativação',
      rotuloJustificativa: 'justificativa da ativação'
    }
  };

  var chave = LES.nav.parametro('operacao');
  var codigo = LES.nav.parametro('codigo');
  var op = OPERACOES[chave];
  if (!op || !codigo) { LES.nav.voltarParaBusca(); return; }

  var form = document.getElementById('formStatus');
  var resumo = document.getElementById('resumoErros');
  var btnConfirmar = document.getElementById('btnConfirmar');

  function mostrarErro(erro) {
    var texto = LES.http.mensagemDeErro(erro);
    if (erro && erro.campos && erro.campos.length) {
      var elementos = [];
      erro.campos.forEach(function (id) {
        var campo = document.getElementById(id);
        if (campo) {
          LES.ui.marcarErro(campo, 'Campo obrigatório não preenchido.');
          elementos.push(campo);
        }
      });
      LES.ui.mostrarResumoErros(resumo, texto, elementos);
    } else {
      LES.ui.mostrarMensagem(resumo, 'erro', texto);
    }
    resumo.focus();
  }

  function iniciar() {
    document.getElementById('tituloTela').textContent = op.titulo;
    document.title = op.titulo + ' – CDU01';
    btnConfirmar.setAttribute('data-permissao', op.permissao);
    if (chave === 'inativar') btnConfirmar.classList.add('btn-perigo'); // ação destrutiva em vermelho; ativar usa o azul principal

    /* A4.1 / A5.1 – categorias do banco (RNF0013) */
    LES.ui.preencherCombo(form.categoria, op.categorias(), 'Selecione');

    ['categoria', 'justificativa'].forEach(function (nome) {
      var campo = form[nome];
      campo.addEventListener(campo.tagName === 'SELECT' ? 'change' : 'input', function () {
        if (campo.value.trim() !== '') LES.ui.limparErro(campo);
      });
    });

    /* A2.1 – consulta pontual; a operação só vale para o status correspondente (A4 / A5) */
    LES.repositorio.obterPorCodigo(codigo).then(function (f) {
      if (!f || f.status !== op.statusAtual) { LES.nav.voltarParaBusca(); return; }
      document.getElementById('fornecedorCodigo').textContent = f.codigo;
      document.getElementById('fornecedorRazaoSocial').textContent = f.razaoSocial;
      LES.habilitar(btnConfirmar, true);
    }).catch(function (erro) {
      LES.ui.mostrarMensagem(resumo, 'erro', LES.http.mensagemDeErro(erro));
    });

    /* A4.3 / A5.3 – verificar categoria e justificativa (E4) */
    form.addEventListener('submit', function (ev) {
      ev.preventDefault();
      var pendentes = [];

      if (form.categoria.value === '') {
        LES.ui.marcarErro(form.categoria, 'Informe a ' + op.rotuloCategoria + '.');
        pendentes.push(form.categoria);
      }
      if (form.justificativa.value.trim() === '') {
        LES.ui.marcarErro(form.justificativa, 'Informe a ' + op.rotuloJustificativa + '.');
        pendentes.push(form.justificativa);
      }

      if (pendentes.length > 0) {
        LES.ui.mostrarResumoErros(resumo, 'Preencha os campos obrigatórios destacados.', pendentes);
        pendentes[0].focus();
        return;
      }
      LES.ui.limparMensagem(resumo);

      btnConfirmar.disabled = true;
      var textoBotao = btnConfirmar.textContent;
      btnConfirmar.textContent = 'Processando...';
      /* A4.4 / A5.4 - altera o status, persiste categoria/justificativa e registra o log.
         A4.5 / A5.5 - mensagem de sucesso e volta a P1.2. */
      LES.repositorio.alterarStatus(codigo, op.novoStatus, form.categoria.value, form.justificativa.value.trim())
        .then(function () {
          LES.sessao.definirMensagem('Operação efetuada com sucesso.');
          LES.nav.voltarParaBusca();
        })
        .catch(function (erro) {
          btnConfirmar.disabled = false;
          btnConfirmar.textContent = textoBotao;
          mostrarErro(erro);
        });
    });

    document.getElementById('btnCancelar').addEventListener('click', function () {
      LES.nav.voltarParaBusca(); // A4.2 / A5.2 – Cancelar volta a P1.2
    });
  }

  LES.dominios.carregar().then(iniciar).catch(function (erro) {
    LES.ui.mostrarMensagem(resumo, 'erro', LES.http.mensagemDeErro(erro));
  });
})();
