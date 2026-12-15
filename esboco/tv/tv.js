import '../global/global.js';
import '../folha/folha.css';
import './tv.css';
import { marcaDaFolha } from '../folha/folha.js';
import { icone } from '../icones/icones.js';
import { prepararSom, somAtivo, tocarChamada, falarChamada } from './som.js';

const PREFERENCIA_SOM = 'aroeira-tv-som';

document.querySelector('[data-marca]').innerHTML = `
  <span class="tv__folha">${marcaDaFolha('folha--clara')}</span>
  <span class="tv__nome">Aroeira<span>Recepção</span></span>`;

function mostrarHora() {
  document.querySelector('[data-hora]').textContent = new Intl.DateTimeFormat('pt-BR', {
    timeZone: 'America/Sao_Paulo', hour: '2-digit', minute: '2-digit',
  }).format(new Date());
}
mostrarHora();
setInterval(mostrarHora, 15000);

// Dados de exemplo do esboço. No sistema, cada chamada chega pelo WebSocket (/topic/painel/{unidade}).
const proximas = [
  { codigo: 'N039', guiche: 3 },
  { codigo: 'P014', guiche: 1 },
  { codigo: 'N040', guiche: 2 },
  { codigo: 'N041', guiche: 3 },
  { codigo: 'P015', guiche: 1 },
];
let atual = { codigo: 'P013', guiche: 2 };
let ultimas = [
  { codigo: 'N038', guiche: 1 },
  { codigo: 'N037', guiche: 3 },
  { codigo: 'P012', guiche: 2 },
  { codigo: 'N036', guiche: 1 },
  { codigo: 'N035', guiche: 3 },
];

function folioloDaLista() {
  return '<svg class="tv__item-folha" viewBox="0 0 24 12" aria-hidden="true"><path d="M0 6 C 6 0, 18 0, 24 6 C 18 12, 6 12, 0 6 Z"/></svg>';
}

function desenhar() {
  document.querySelector('[data-atual]').innerHTML = `
    <p class="tv__senha numero"><span class="oculto">Senha </span>${atual.codigo}</p>
    <p class="tv__guiche"><span class="tv__guiche-rotulo">Guichê</span><span class="tv__guiche-numero numero">${atual.guiche}</span></p>`;
  document.querySelector('[data-ultimas]').innerHTML = ultimas
    .map((item) => `<li>${folioloDaLista()}<span class="tv__item-senha numero">${item.codigo}</span><span class="tv__item-guiche">Guichê <span class="numero">${item.guiche}</span></span></li>`)
    .join('');
}

function chamar(nova) {
  const trocar = () => {
    ultimas = [atual, ...ultimas].slice(0, 5);
    atual = nova;
    desenhar();
  };
  if (document.startViewTransition && !matchMedia('(prefers-reduced-motion: reduce)').matches) {
    document.startViewTransition(trocar);
  } else {
    trocar(); // Plano B: troca direta, com o som.
  }
  tocarChamada();
  falarChamada(nova.codigo, nova.guiche);
}

desenhar();

// Botão "Ativar som": o navegador bloqueia som automático; a escolha fica guardada.
const botaoSom = document.querySelector('[data-ativar-som]');
botaoSom.innerHTML = `${icone('som')}<span>Ativar som da chamada</span>`;

function atualizarBotaoSom() {
  botaoSom.hidden = somAtivo();
}

botaoSom.addEventListener('click', async () => {
  await prepararSom();
  try { localStorage.setItem(PREFERENCIA_SOM, 'sim'); } catch { /* sem armazenamento: pergunta de novo */ }
  atualizarBotaoSom();
  tocarChamada();
});

let preferencia = null;
try { preferencia = localStorage.getItem(PREFERENCIA_SOM); } catch { preferencia = null; }
if (preferencia === 'sim') prepararSom().then(atualizarBotaoSom).catch(atualizarBotaoSom);
atualizarBotaoSom();
setTimeout(atualizarBotaoSom, 300);

// No esboço, uma chamada nova a cada 10 segundos (?parar desliga).
if (!new URLSearchParams(location.search).has('parar')) {
  let indice = 0;
  setInterval(() => {
    chamar(proximas[indice % proximas.length]);
    indice += 1;
  }, 10000);
}
