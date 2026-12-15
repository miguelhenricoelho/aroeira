import '../global/global.js';
import '../folha/folha.css';
import './guiche.css';
import { marcaDaFolha } from '../folha/folha.js';

document.querySelector('[data-marca]').innerHTML = `<span class="guiche__folha">${marcaDaFolha()}</span><span>Aroeira</span>`;

// Dados de exemplo do esboço. No sistema, a fila e a "próxima" vêm da API em tempo real.
const NIVEIS = { 0: 'Normal', 1: '80 anos ou mais', 2: 'Preferencial', 3: 'Doador de sangue' };
let fila = [
  { codigo: 'P013', nivel: 1, exames: 'Coleta de sangue', espera: 6 },
  { codigo: 'P014', nivel: 2, exames: 'Ultrassom', espera: 4 },
  { codigo: 'N039', nivel: 0, exames: 'Coleta de sangue, Eletrocardiograma', espera: 18 },
  { codigo: 'N040', nivel: 0, exames: 'Raio-x', espera: 16 },
  { codigo: 'N041', nivel: 0, exames: 'Coleta de sangue', espera: 14 },
  { codigo: 'N042', nivel: 0, exames: 'Coleta de sangue', espera: 9 },
];
let atual = { codigo: 'N038', nivel: 0, exames: 'Coleta de sangue, Eletrocardiograma', estado: 'chamada', chamadas: 1, esperou: 18 };
const MAXIMO_DE_CHAMADAS = 3;

const ESTADOS = {
  chamada: 'Chamada no painel',
  atendimento: 'Em atendimento',
};

function avisar(texto) {
  document.querySelector('[data-aviso]').textContent = texto;
}

function desenharCartao() {
  const cartao = document.querySelector('[data-cartao]');
  if (!atual) {
    cartao.innerHTML = `
      <div class="guiche__vazio">
        <p class="guiche__vazio-titulo">Nenhuma senha neste guichê.</p>
        <p>Quando estiver pronta, chame a próxima: o sistema escolhe pela regra de prioridade.</p>
      </div>`;
    return;
  }
  const chamadas = atual.estado === 'chamada' ? ` · ${atual.chamadas}ª chamada de ${MAXIMO_DE_CHAMADAS}` : '';
  cartao.innerHTML = `
    <p class="guiche__estado">${ESTADOS[atual.estado]}${chamadas}</p>
    <p class="guiche__senha numero">${atual.codigo}</p>
    <dl class="guiche__detalhes">
      <div><dt>Atendimento</dt><dd>${NIVEIS[atual.nivel]}</dd></div>
      <div><dt>Exames</dt><dd>${atual.exames}</dd></div>
      <div><dt>Esperou</dt><dd><span class="numero">${atual.esperou}</span> min</dd></div>
    </dl>`;
}

function desenharFila() {
  const preferenciais = fila.filter((item) => item.nivel > 0).length;
  const maiorEspera = Math.max(...fila.map((item) => item.espera), 0);
  document.querySelector('[data-numeros]').innerHTML = `
    <div><dt>Normal</dt><dd class="numero">${fila.length - preferenciais}</dd></div>
    <div><dt>Preferencial</dt><dd class="numero">${preferenciais}</dd></div>
    <div><dt>Maior espera</dt><dd class="numero">${maiorEspera}<small> min</small></dd></div>`;

  const proxima = fila[0];
  document.querySelector('[data-regra]').innerHTML = proxima
    ? `<p class="rotulo">Próxima pela regra</p>
       <p class="guiche__proxima"><span class="numero">${proxima.codigo}</span> · ${NIVEIS[proxima.nivel]}</p>
       <p>${proxima.nivel > 0 ? 'Modo imediata: havendo preferencial esperando, ela é a próxima, por lei.' : 'Sem preferencial esperando: segue a fila normal.'}</p>`
    : '<p>A fila está vazia.</p>';

  document.querySelector('[data-lista]').innerHTML = fila
    .map(
      (item) => `
      <li>
        <span class="guiche__item-senha numero">${item.codigo}</span>
        ${item.nivel > 0 ? `<span class="guiche__etiqueta">${NIVEIS[item.nivel]}</span>` : '<span class="guiche__normal">Normal</span>'}
        <span class="guiche__item-exames">${item.exames}</span>
        <span class="guiche__item-espera"><span class="numero">${item.espera}</span> min</span>
      </li>`,
    )
    .join('');
}

function atualizarBotoes() {
  const ativo = (acao, condicao) => { document.querySelector(`[data-acao="${acao}"]`).disabled = !condicao; };
  ativo('chamar', !atual && fila.length > 0);
  ativo('rechamar', atual?.estado === 'chamada' && atual.chamadas < MAXIMO_DE_CHAMADAS);
  ativo('iniciar', atual?.estado === 'chamada');
  ativo('finalizar', atual?.estado === 'atendimento');
  ativo('ausente', atual?.estado === 'chamada' && atual.chamadas >= MAXIMO_DE_CHAMADAS);
}

function desenhar() {
  desenharCartao();
  desenharFila();
  atualizarBotoes();
}

const ACOES = {
  chamar() {
    const proxima = fila.shift();
    atual = { ...proxima, estado: 'chamada', chamadas: 1, esperou: proxima.espera };
    avisar(`${atual.codigo} chamada no guichê 2. O painel e o celular já foram avisados.`);
  },
  rechamar() {
    atual.chamadas += 1;
    avisar(`${atual.codigo} chamada de novo (${atual.chamadas}ª vez).`);
  },
  iniciar() {
    atual.estado = 'atendimento';
    avisar(`Atendimento de ${atual.codigo} iniciado.`);
  },
  finalizar() {
    avisar(`Atendimento de ${atual.codigo} finalizado.`);
    atual = null;
  },
  ausente() {
    avisar(`${atual.codigo} marcada como ausente. A recepção pode reativá-la.`);
    atual = null;
  },
};

function executar(acao) {
  const botao = document.querySelector(`[data-acao="${acao}"]`);
  if (!botao || botao.disabled) return;
  ACOES[acao]();
  desenhar();
}

document.querySelectorAll('[data-acao]').forEach((botao) => {
  botao.addEventListener('click', () => executar(botao.dataset.acao));
});

const ATALHOS = { c: 'chamar', r: 'rechamar', i: 'iniciar', f: 'finalizar', a: 'ausente' };
document.addEventListener('keydown', (evento) => {
  if (evento.ctrlKey || evento.metaKey || evento.altKey) return;
  if (['INPUT', 'TEXTAREA', 'SELECT'].includes(document.activeElement?.tagName)) return;
  const acao = ATALHOS[evento.key.toLowerCase()];
  if (acao) {
    evento.preventDefault();
    executar(acao);
  }
});

desenhar();
