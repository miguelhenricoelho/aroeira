import '../global/global.js';
import '../folha/folha.css';
import './acompanhar.css';
import { montarMenu } from '../menu/menu.js';
import { montarRodape } from '../rodape/rodape.js';
import { desenharFolha, atualizarFolha } from '../folha/folha.js';
import { icone } from '../icones/icones.js';
import { linkWhatsApp, mensagens } from '../whatsapp/whatsapp.js';

montarMenu('acompanhar');
montarRodape();

// No esboço, os estados vêm do endereço (?estado=fila|perto|chamada|ausente|entrada). No sistema, vêm da API e do WebSocket.
const parametros = new URLSearchParams(location.search);
const estadoInicial = parametros.get('estado') ?? 'fila';

const SENHA = { codigo: 'N041', exame: 'Coleta de sangue', emitida: '07:12', guiche: 2, chamada: '07:31' };

const ESTADOS = {
  fila: (aFrente) => ({
    aFrente,
    titulo: `Faltam ${aFrente} pessoas antes de você.`,
    estimativa: aFrente > 4 ? 'Estimativa: 15 a 20 minutos.' : 'Estimativa: 5 a 10 minutos.',
    apoio: 'Pode aguardar sentado. Esta página muda sozinha quando chegar a sua vez.',
  }),
  perto: () => ({
    aFrente: 2,
    titulo: 'Faltam 2 pessoas. Fique perto da recepção.',
    estimativa: 'Estimativa: até 5 minutos.',
    apoio: 'A sua senha vai aparecer no painel da TV, com som e voz.',
  }),
  chamada: () => ({
    aFrente: 0,
    vez: true,
    titulo: `Sua vez. Dirija\u2011se ao guichê ${SENHA.guiche}.`,
    estimativa: `Senha chamada às ${SENHA.chamada}.`,
    apoio: 'Se você não estiver perto, a senha é chamada de novo.',
  }),
  ausente: () => ({
    aFrente: 0,
    titulo: 'Sua senha foi chamada 3 vezes.',
    estimativa: 'Procure a recepção: ela pode reativar a sua senha.',
    apoio: 'A recepção vê o histórico da sua senha, com a hora de cada chamada.',
  }),
};

function blocoAjuda() {
  return `
    <section class="ajuda" aria-labelledby="ajuda-titulo">
      <h2 id="ajuda-titulo">Dúvidas sobre a sua vez</h2>
      <details>
        <summary>Posso sair e voltar?</summary>
        <p>Pode, desde que volte antes da sua vez. A senha é chamada até 3 vezes antes de ficar ausente.</p>
      </details>
      <details>
        <summary>Por que a minha posição subiu?</summary>
        <p>A fila preferencial é chamada antes da normal, por lei. Quando chega alguém com prioridade, a sua posição pode subir um pouco.</p>
      </details>
      <a class="botao botao--secundario" data-zap target="_blank" rel="noopener" href="${linkWhatsApp(mensagens.senha(SENHA.codigo))}">
        ${icone('conversa')}Tirar dúvida sobre minha senha</a>
    </section>`;
}

function telaSenha(nomeDoEstado) {
  const dados = (ESTADOS[nomeDoEstado] ?? ESTADOS.fila)(6);
  const ehNormal = SENHA.codigo.startsWith('N');
  return `
    <article class="senha senha--${nomeDoEstado}">
      <header class="senha__cabeca">
        <p class="rotulo">Sua senha de hoje</p>
        <p class="senha__codigo numero">${SENHA.codigo}</p>
        <p class="senha__detalhe">${SENHA.exame} · emitida às <span class="numero">${SENHA.emitida}</span></p>
      </header>
      <div class="senha__estado" aria-live="polite">
        <h1 class="senha__titulo" data-titulo>${dados.titulo}</h1>
        <div class="senha__folha" data-folha>${desenharFolha({ aFrente: dados.aFrente, vez: Boolean(dados.vez) })}</div>
        <div class="senha__texto">
          <p class="senha__estimativa" data-estimativa>${dados.estimativa}</p>
          <p data-apoio>${dados.apoio}</p>
        </div>
      </div>
      ${ehNormal && nomeDoEstado === 'fila' ? '<p class="senha__lei">A fila preferencial é chamada antes, por lei. Por isso a sua posição pode subir um pouco.</p>' : ''}
    </article>
    ${blocoAjuda()}`;
}

function telaEntrada() {
  return `
    <section class="entrada" aria-labelledby="entrada-titulo">
      <h1 id="entrada-titulo">Acompanhar minha senha</h1>
      <p>Aponte a câmera do celular para o QR do ticket. Se preferir, digite a senha e o código impressos nele.</p>
      <form class="entrada__form" novalidate>
        <div class="campo">
          <label for="campo-senha">Senha</label>
          <input id="campo-senha" name="senha" autocomplete="off" autocapitalize="characters" spellcheck="false" maxlength="4" placeholder="N041" aria-describedby="erro-senha" />
          <p class="campo__erro" id="erro-senha">A senha tem uma letra e três números, como N041.</p>
        </div>
        <div class="campo">
          <label for="campo-codigo">Código do ticket</label>
          <input id="campo-codigo" name="codigo" autocomplete="off" autocapitalize="characters" spellcheck="false" maxlength="4" placeholder="7K3Q" aria-describedby="erro-codigo" />
          <p class="campo__erro" id="erro-codigo">O código tem 4 letras ou números, como 7K3Q.</p>
        </div>
        <button class="botao botao--primario" type="submit">Acompanhar</button>
      </form>
      <p class="entrada__nota">A página não pede nome nem documento. A senha vale só para hoje.</p>
    </section>`;
}

const tela = document.querySelector('[data-tela]');
tela.innerHTML = estadoInicial === 'entrada' ? telaEntrada() : telaSenha(estadoInicial);

// Validação ao sair do campo, sem gritar enquanto a pessoa digita.
const regras = { senha: /^[NP]\d{3}$/, codigo: /^[A-Z0-9]{4}$/ };
tela.querySelectorAll('.entrada__form input').forEach((campo) => {
  campo.addEventListener('input', () => { campo.value = campo.value.toUpperCase(); });
  campo.addEventListener('blur', () => validar(campo));
});

function validar(campo) {
  const valido = regras[campo.name].test(campo.value.trim());
  campo.setAttribute('aria-invalid', String(!valido));
  // O espaço do erro fica reservado: a mensagem aparece sem empurrar o botão para baixo.
  campo.parentElement.querySelector('.campo__erro').classList.toggle('campo__erro--visivel', !valido);
  return valido;
}

tela.querySelector('.entrada__form')?.addEventListener('submit', (evento) => {
  evento.preventDefault();
  const campos = [...evento.target.querySelectorAll('input')];
  const tudoCerto = campos.map(validar).every(Boolean);
  if (tudoCerto) location.search = '?estado=fila';
  else {
    campos.find((campo) => campo.getAttribute('aria-invalid') === 'true')?.focus();
  }
});

// No esboço, `?simular` mostra a folha esvaziando a cada chamada.
if (parametros.has('simular') && estadoInicial === 'fila') {
  let aFrente = 6;
  const folha = tela.querySelector('[data-folha] svg');
  const intervalo = setInterval(() => {
    aFrente -= 1;
    const dados = ESTADOS.fila(aFrente);
    atualizarFolha(folha, { aFrente });
    tela.querySelector('[data-titulo]').textContent = aFrente === 1 ? 'Falta 1 pessoa antes de você.' : dados.titulo;
    tela.querySelector('[data-estimativa]').textContent = dados.estimativa;
    if (aFrente <= 1) clearInterval(intervalo);
  }, 3000);
}

if (estadoInicial === 'chamada' && 'vibrate' in navigator) navigator.vibrate?.([300, 120, 300]);
