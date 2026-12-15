import { marcaDaFolha } from '../folha/folha.js';
import { icone } from '../icones/icones.js';
import { linkWhatsApp, mensagens } from '../whatsapp/whatsapp.js';
import './menu.css';

const LINKS = [
  { id: 'inicio', texto: 'Início', href: '/' },
  { id: 'historia', texto: 'Nossa história', href: '/nossa-historia/nossa-historia.html' },
];

function marca() {
  return `
    <a class="marca" href="/" aria-label="Clínica Aroeira Diagnósticos, ir para o início">
      <span class="marca__folha">${marcaDaFolha()}</span>
      <span class="marca__nome">Aroeira<span class="marca__sub">Diagnósticos</span></span>
    </a>`;
}

export function montarMenu(paginaAtual) {
  const alvo = document.querySelector('#menu');
  const links = LINKS.map(
    (link) =>
      `<li><a href="${link.href}" ${link.id === paginaAtual ? 'aria-current="page"' : ''}>${link.texto}</a></li>`,
  ).join('');

  alvo.className = 'menu';
  alvo.innerHTML = `
    <div class="menu__barra container">
      ${marca()}
      <nav class="menu__nav" aria-label="Principal">
        <ul>${links}</ul>
        <a class="botao botao--primario menu__acao" href="/acompanhar/acompanhar.html">Acompanhar senha</a>
      </nav>
      <button class="menu__abrir" type="button" aria-expanded="false" aria-controls="menu-celular">
        ${icone('menu')}<span>Menu</span>
      </button>
    </div>
    <div class="menu__celular" id="menu-celular" hidden>
      <div class="menu__celular-topo container">
        ${marca()}
        <button class="menu__fechar" type="button">${icone('fechar')}<span>Fechar</span></button>
      </div>
      <nav class="menu__celular-nav container" aria-label="Principal no celular">
        <ul>${links}<li><a href="/acompanhar/acompanhar.html">Acompanhar minha senha</a></li></ul>
        <a class="botao botao--secundario" data-zap href="${linkWhatsApp(mensagens.contatoAberto)}" target="_blank" rel="noopener">
          ${icone('conversa')} Tirar dúvida pelo WhatsApp
        </a>
      </nav>
    </div>`;

  const abrir = alvo.querySelector('.menu__abrir');
  const painel = alvo.querySelector('.menu__celular');
  const fechar = alvo.querySelector('.menu__fechar');

  function definir(aberto) {
    painel.hidden = !aberto;
    abrir.setAttribute('aria-expanded', String(aberto));
    document.documentElement.classList.toggle('sem-rolagem', aberto);
    (aberto ? fechar : abrir).focus();
  }

  abrir.addEventListener('click', () => definir(true));
  fechar.addEventListener('click', () => definir(false));
  painel.addEventListener('keydown', (evento) => {
    if (evento.key === 'Escape') definir(false);
  });
  painel.querySelectorAll('a').forEach((link) => link.addEventListener('click', () => definir(false)));
}
