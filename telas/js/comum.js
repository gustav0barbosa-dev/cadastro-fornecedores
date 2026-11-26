/* ==========================================================================
   Funções comuns às telas do CDU01 – usuário (P3), permissões, navegação,
   mensagens entre telas e utilitários de interface.
   ========================================================================== */
window.LES = window.LES || {};

/* ---------- Usuário autenticado e permissões (pré-condição 7.1) ----------
   Simulados. Na entrega final virão da sessão/autenticação do sistema. */
LES.config = {
  usuario: { nome: 'Administrador', login: 'admin', perfil: 'Administrador' },
  permissoes: [
    'FORNECEDOR_CONSULTAR', 'FORNECEDOR_INCLUIR', 'FORNECEDOR_ALTERAR',
    'FORNECEDOR_INATIVAR', 'FORNECEDOR_ATIVAR'
  ]
};

LES.temPermissao = function (permissao) {
  if (!permissao) return true;
  return permissao.split('|').some(function (p) { return LES.config.permissoes.indexOf(p) !== -1; });
};

/* Habilita o botão somente se a condição de estado é verdadeira E o usuário tem a permissão. */
LES.habilitar = function (botao, condicao) {
  botao.disabled = !(condicao && LES.temPermissao(botao.getAttribute('data-permissao')));
};

/* ---------- Navegação e estado entre telas ---------- */
LES.paginas = { busca: 'busca.html', cadastro: 'cadastro.html', inativacao: 'inativacao.html' };

/* ---------- Integração com o back-end (Spring Boot + PostgreSQL) ----------
   A API roda na mesma origem quando as telas são servidas pela aplicação.
   Se o arquivo HTML for aberto direto no navegador (file://), usa o endereço
   padrão do servidor local. Pode ser sobrescrito por window.LES_API_URL. */
LES.apiUrl = window.LES_API_URL || (window.location.protocol === 'file:'
  ? 'http://localhost:8080/api'
  : '/api');

LES.http = {
  /* Wrapper de fetch: envia o usuário logado (P3 / RNF0012) e converte
     respostas de erro do back-end em objetos { erro, mensagem, campos }. */
  requisitar: function (metodo, caminho, corpo) {
    var opcoes = {
      method: metodo,
      headers: {
        'Accept': 'application/json',
        'X-Usuario': LES.config.usuario.login
      }
    };
    if (corpo !== undefined) {
      opcoes.headers['Content-Type'] = 'application/json';
      opcoes.body = JSON.stringify(corpo);
    }

    return fetch(LES.apiUrl + caminho, opcoes)
      .catch(function () {
        throw { status: 0, mensagem: 'Não foi possível conectar ao servidor. Verifique se o back-end está em execução.' };
      })
      .then(function (resposta) {
        return resposta.text().then(function (texto) {
          var dados = null;
          if (texto) {
            try { dados = JSON.parse(texto); } catch (e) { dados = null; }
          }
          if (!resposta.ok) {
            var erro = dados || {};
            erro.status = resposta.status;
            throw erro;
          }
          return dados;
        });
      });
  },

  mensagemDeErro: function (erro) {
    if (erro && erro.mensagem) return erro.mensagem;
    return 'Não foi possível concluir a operação.';
  }
};

LES.sessao = {
  CH_BUSCA: 'les.fornecedor.ultimaBusca',
  CH_RETORNO: 'les.fornecedor.retornoBusca',
  CH_MSG: 'les.fornecedor.mensagem',

  salvarBusca: function (params) { sessionStorage.setItem(this.CH_BUSCA, JSON.stringify(params)); },
  obterBusca: function () {
    try { return JSON.parse(sessionStorage.getItem(this.CH_BUSCA)); } catch (e) { return null; }
  },
  definirMensagem: function (texto) { sessionStorage.setItem(this.CH_MSG, texto); },
  consumirMensagem: function () {
    var m = sessionStorage.getItem(this.CH_MSG);
    sessionStorage.removeItem(this.CH_MSG);
    return m;
  }
};

LES.nav = {
  ir: function (pagina, params) {
    var qs = params ? '?' + new URLSearchParams(params).toString() : '';
    window.location.href = pagina + qs;
  },
  /* "Volta a P1.2": retorna à busca, restaurando os parâmetros e refazendo a consulta. */
  voltarParaBusca: function () {
    sessionStorage.setItem(LES.sessao.CH_RETORNO, '1');
    window.location.href = LES.paginas.busca;
  },
  consumirRetorno: function () {
    var r = sessionStorage.getItem(LES.sessao.CH_RETORNO) === '1';
    sessionStorage.removeItem(LES.sessao.CH_RETORNO);
    return r;
  },
  parametro: function (nome) { return new URLSearchParams(window.location.search).get(nome); }
};

/* ---------- Interface ---------- */
LES.ui = {
  /* P3 – exibe a identificação do usuário em todas as telas */
  exibirUsuario: function () {
    var el = document.getElementById('usuarioLogado');
    if (!el) return;
    var u = LES.config.usuario;
    el.innerHTML = '';
    var linha1 = document.createElement('div');
    linha1.appendChild(document.createTextNode('Usuário: '));
    var nome = document.createElement('strong');
    nome.textContent = u.nome + ' (' + u.login + ')';
    linha1.appendChild(nome);
    var linha2 = document.createElement('div');
    linha2.className = 'perfil';
    linha2.textContent = 'Perfil: ' + u.perfil;
    el.appendChild(linha1);
    el.appendChild(linha2);
  },

  preencherCombo: function (select, lista, textoVazio) {
    select.innerHTML = '';
    if (textoVazio !== undefined && textoVazio !== null) {
      var vazio = document.createElement('option');
      vazio.value = '';
      vazio.textContent = textoVazio;
      select.appendChild(vazio);
    }
    lista.forEach(function (item) {
      var op = document.createElement('option');
      op.value = item.id;
      op.textContent = item.nome;
      select.appendChild(op);
    });
  },

  rotuloEstado: function (e) { return (e.sigla || e.id) + ' - ' + e.nome; },

  nomeDe: function (lista, id) {
    var achado = lista.filter(function (i) { return i.id === id; })[0];
    return achado ? achado.nome : '';
  },

  /* Restringe o campo a dígitos (campos "Numérico" das tabelas de elementos) */
  somenteDigitos: function (input) {
    input.addEventListener('input', function () {
      var limpo = input.value.replace(/\D/g, '');
      if (limpo !== input.value) input.value = limpo;
    });
  },

  mostrarMensagem: function (container, tipo, texto) {
    container.className = 'mensagem mensagem-' + tipo;
    container.textContent = texto;
    container.hidden = false;
  },

  limparMensagem: function (container) {
    container.hidden = true;
    container.textContent = '';
    container.className = 'mensagem';
  },

  /* Marca/limpa erro de um campo (exibe a mensagem logo abaixo dele) */
  marcarErro: function (campo, texto) {
    campo.classList.add('invalido');
    campo.setAttribute('aria-invalid', 'true');
    var erro = document.getElementById('erro-' + campo.id);
    if (erro) { erro.textContent = texto; erro.hidden = false; }
  },
  limparErro: function (campo) {
    campo.classList.remove('invalido');
    campo.removeAttribute('aria-invalid');
    var erro = document.getElementById('erro-' + campo.id);
    if (erro) { erro.textContent = ''; erro.hidden = true; }
  },

  rotuloDoCampo: function (campo) {
    var label = document.querySelector('label[for="' + campo.id + '"]');
    return label ? label.childNodes[0].textContent.trim() : campo.id;
  },

  /* Lista resumida de campos com problema, com links que levam o foco ao campo */
  mostrarResumoErros: function (container, titulo, campos) {
    container.innerHTML = '';
    container.className = 'mensagem mensagem-erro';
    var p = document.createElement('strong');
    p.textContent = titulo;
    container.appendChild(p);
    var ul = document.createElement('ul');
    campos.forEach(function (campo) {
      var li = document.createElement('li');
      var a = document.createElement('a');
      a.href = '#' + campo.id;
      a.textContent = LES.ui.rotuloDoCampo(campo);
      a.addEventListener('click', function (ev) { ev.preventDefault(); campo.focus(); });
      li.appendChild(a);
      ul.appendChild(li);
    });
    container.appendChild(ul);
    container.hidden = false;
  }
};

document.addEventListener('DOMContentLoaded', LES.ui.exibirUsuario);
