// Textos do horário a partir da situação que a API calcula (fuso de Fortaleza, feriados incluídos).
const DIAS = ['domingo', 'segunda', 'terça', 'quarta', 'quinta', 'sexta', 'sábado'];

function hora(textoData) {
  const [, horario] = textoData.split('T');
  const [h, m] = horario.split(':').map(Number);
  return m ? `${h}h${String(m).padStart(2, '0')}` : `${h}h`;
}

function diasEntre(hoje, textoData) {
  const [ano, mes, dia] = textoData.split('T')[0].split('-').map(Number);
  const alvo = Date.UTC(ano, mes - 1, dia);
  const base = Date.UTC(hoje.getFullYear(), hoje.getMonth(), hoje.getDate());
  return Math.round((alvo - base) / 86_400_000);
}

/** Frase curta do horário, como no esboço: "Aberto agora · fecha às 17h". */
export function textoDoHorario(situacao, hoje = new Date()) {
  if (!situacao) return '';
  if (situacao.estado === 'PICO') return 'Aberto agora · horário de maior movimento, até as 9h';
  if (situacao.estado === 'ABERTO') {
    return situacao.fechaAs ? `Aberto agora · fecha às ${hora(situacao.fechaAs)}` : 'Aberto agora';
  }
  if (!situacao.proximaAbertura) return 'Fechado agora';
  const dias = diasEntre(hoje, situacao.proximaAbertura);
  const quando =
    dias <= 0
      ? 'hoje'
      : dias === 1
        ? 'amanhã'
        : DIAS[new Date(`${situacao.proximaAbertura.split('T')[0]}T12:00:00`).getDay()];
  return `Fechado agora · Abre ${quando} às ${hora(situacao.proximaAbertura)}`;
}

/** "15–20 min", "até 5 min" ou "agora". */
export function textoDaFaixa(faixa) {
  if (!faixa || faixa.maximo === 0) return 'agora';
  if (faixa.minimo === 0) return `até ${faixa.maximo} min`;
  return `${faixa.minimo}–${faixa.maximo} min`;
}
