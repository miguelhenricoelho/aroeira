// "A folha da vez": a folha composta do logo da Aroeira vira o indicador da fila.
// Cada folíolo é uma pessoa antes de você (até 10 aparecem); o folíolo da ponta é você.
import './folha.css';

const LARGURA = 220;
const ALTURA = 380;
const BASE = { x: 112, y: 368 };
const CONTROLE = { x: 136, y: 196 };
const PONTA = { x: 104, y: 92 };
const POSICOES_DOS_PARES = [0.16, 0.33, 0.5, 0.66, 0.8];
const ANGULO_DOS_FOLIOLOS = 56;
export const FOLIOLOS_NA_FOLHA = POSICOES_DOS_PARES.length * 2;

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

function caminhoDoFoliolo(c) {
  return `M0 0 C 15 -${c * 0.16}, 19 -${c * 0.72}, 0 -${c} C -17 -${c * 0.74}, -15 -${c * 0.15}, 0 0 Z`;
}

/** Geometria pura dos folíolos (exportada para os testes). */
export function foliolosDaFolha(aFrente) {
  const lista = [];
  POSICOES_DOS_PARES.forEach((t, indice) => {
    const ponto = pontoNaNervura(t);
    const angulo = anguloDaNervura(t);
    const distanciaDaPonta = POSICOES_DOS_PARES.length - indice;
    const comprimento = 96 - indice * 4;
    [-1, 1].forEach((lado, ladoIndice) => {
      const posicao = (distanciaDaPonta - 1) * 2 + ladoIndice + 1;
      lista.push({
        posicao,
        x: ponto.x,
        y: ponto.y,
        angulo: angulo + lado * ANGULO_DOS_FOLIOLOS,
        comprimento,
        estado: posicao <= aFrente ? 'cheio' : 'vazio',
      });
    });
  });
  return lista;
}

function Foliolo({ x, y, angulo, comprimento, estado, posicao, classe = '' }) {
  const caminho = caminhoDoFoliolo(comprimento);
  return (
    <g
      className={`folha__foliolo ${classe}`}
      data-estado={estado}
      data-posicao={posicao}
      transform={`translate(${x.toFixed(1)} ${y.toFixed(1)}) rotate(${angulo.toFixed(1)})`}
    >
      <path className="folha__contorno" d={caminho} />
      <path className="folha__preenchimento" d={caminho} />
      <path className="folha__veio" d={`M0 -6 L0 -${comprimento - 12}`} />
    </g>
  );
}

export default function Folha({ aFrente = 0, vez = false, classe = '' }) {
  return (
    <svg className={`folha ${classe}`} viewBox={`0 0 ${LARGURA} ${ALTURA}`} aria-hidden="true" focusable="false">
      <path
        className="folha__nervura"
        d={`M${BASE.x} ${BASE.y} Q ${CONTROLE.x} ${CONTROLE.y} ${PONTA.x} ${PONTA.y}`}
      />
      {foliolosDaFolha(aFrente).map((foliolo) => (
        <Foliolo key={foliolo.posicao} {...foliolo} />
      ))}
      <Foliolo
        classe="folha__voce"
        x={PONTA.x}
        y={PONTA.y}
        angulo={anguloDaNervura(1)}
        comprimento={84}
        estado={vez ? 'vez' : 'espera'}
        posicao={0}
      />
    </svg>
  );
}

/** A marca do logo (folha cheia), usada no menu, no ticket e no rodapé. */
export function MarcaDaFolha({ classe = '' }) {
  return <Folha aFrente={FOLIOLOS_NA_FOLHA} classe={`folha--marca ${classe}`} />;
}
