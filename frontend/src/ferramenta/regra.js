// Regra da ferramenta de prioridade, separada da tela para ser testada sozinha.
/** Regra pura, testada com todas as combinações. */
export function resultadoDaPrioridade({ idade, situacao, doador }) {
  if (idade === '80+') return 'especial';
  if (idade === '60-79' || situacao === 'sim') return 'preferencial';
  if (doador === 'sim') return 'doador';
  return 'normal';
}

/** Depois de `indice` respostas, ainda falta perguntar? (80+ e 60–79 já decidem na primeira.) */
export function precisaDaProxima(respostas, indice) {
  if (indice === 0) return true;
  if (indice === 1) return respostas.idade === '<60';
  if (indice === 2) return respostas.situacao === 'nao';
  return false;
}

