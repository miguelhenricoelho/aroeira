// "A folha da vez": a folha composta do logo da Aroeira vira o indicador da fila.
// Cada folíolo é uma pessoa antes de você; o folíolo da ponta é você.

const LARGURA = 220;
const ALTURA = 380;
const BASE = { x: 112, y: 368 };
const CONTROLE = { x: 136, y: 196 };
const PONTA = { x: 104, y: 92 };
const POSICOES_DOS_PARES = [0.16, 0.33, 0.5, 0.66, 0.8];
const ANGULO_DOS_FOLIOLOS = 56;

function pontoNaNervura(t) {
  const u = 1 - t;
  return {
    x: u * u * BASE.x + 2 * u * t * CONTROLE.x + t * t * PONTA.x,
    y: u * u * BASE.y + 2 * u * t * CONTROLE.y + t * t * PONTA.y,
  };
}

function anguloDaNervura(t) {
  const dx = 2 * (1 - t) * (CONTROLE.x - BASE.x) + 2 * t * (PONTA.x - CONTROLE.x);
  const dy = 2 * (1 - t) * (CONTROLE.y - BASE.y) + 2 * t * (PONTA.y - CONTROLE.y);
  return (Math.atan2(dx, -dy) * 180) / Math.PI;
}

function caminhoDoFoliolo(comprimento) {
  const c = comprimento;
  return `M0 0 C 15 -${c * 0.16}, 19 -${c * 0.72}, 0 -${c} C -17 -${c * 0.74}, -15 -${c * 0.15}, 0 0 Z`;
}

function foliolo({ x, y, angulo, comprimento, classe, estado, posicao }) {
  const caminho = caminhoDoFoliolo(comprimento);
  return `
    <g class="folha__foliolo ${classe}" data-estado="${estado}" data-posicao="${posicao}"
       transform="translate(${x.toFixed(1)} ${y.toFixed(1)}) rotate(${angulo.toFixed(1)})">
      <path class="folha__contorno" d="${caminho}" />
      <path class="folha__preenchimento" d="${caminho}" />
      <path class="folha__veio" d="M0 -6 L0 -${comprimento - 12}" />
    </g>`;
}

/** Monta o SVG da folha. `aFrente` = pessoas antes de você (até 10 aparecem). */
export function desenharFolha({ aFrente = 0, vez = false, classe = '' } = {}) {
  const foliolos = [];
  const totalDePares = POSICOES_DOS_PARES.length;

  POSICOES_DOS_PARES.forEach((t, indice) => {
    const ponto = pontoNaNervura(t);
    const angulo = anguloDaNervura(t);
    const distanciaDaPonta = totalDePares - indice; // 1 = par mais perto da ponta
    const comprimento = 96 - indice * 4;

    [-1, 1].forEach((lado, ladoIndice) => {
      const posicao = (distanciaDaPonta - 1) * 2 + ladoIndice + 1;
      foliolos.push(
        foliolo({
          x: ponto.x,
          y: ponto.y,
          angulo: angulo + lado * ANGULO_DOS_FOLIOLOS,
          comprimento,
          classe: '',
          estado: posicao <= aFrente ? 'cheio' : 'vazio',
          posicao,
        }),
      );
    });
  });

  const ponta = foliolo({
    x: PONTA.x,
    y: PONTA.y,
    angulo: anguloDaNervura(1),
    comprimento: 84,
    classe: 'folha__voce',
    estado: vez ? 'vez' : 'espera',
    posicao: 0,
  });

  const caminhoNervura = `M${BASE.x} ${BASE.y} Q ${CONTROLE.x} ${CONTROLE.y} ${PONTA.x} ${PONTA.y}`;

  return `
    <svg class="folha ${classe}" viewBox="0 0 ${LARGURA} ${ALTURA}" aria-hidden="true" focusable="false">
      <path class="folha__nervura" d="${caminhoNervura}" />
      ${foliolos.join('')}
      ${ponta}
    </svg>`;
}

/** Atualiza uma folha já desenhada, sem redesenhar (a troca é só de opacidade). */
export function atualizarFolha(svg, { aFrente = 0, vez = false }) {
  svg.querySelectorAll('.folha__foliolo:not(.folha__voce)').forEach((elemento) => {
    const posicao = Number(elemento.dataset.posicao);
    elemento.dataset.estado = posicao <= aFrente ? 'cheio' : 'vazio';
  });
  const voce = svg.querySelector('.folha__voce');
  if (voce) voce.dataset.estado = vez ? 'vez' : 'espera';
}

/** A marca do logo (folha cheia), usada no menu, no ticket e no rodapé. */
export function marcaDaFolha(classe = '') {
  return desenharFolha({ aFrente: 10, classe: `folha--marca ${classe}` });
}
