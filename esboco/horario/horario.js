// Horário da Aroeira (respostas 1.8), sempre no fuso de Brasília.
const FUSO = 'America/Sao_Paulo';
const HORARIOS = {
  1: [6, 17], 2: [6, 17], 3: [6, 17], 4: [6, 17], 5: [6, 17],
  6: [6, 11],
};
const PICO = [6, 9];

function agoraEmBrasilia(data) {
  const partes = new Intl.DateTimeFormat('pt-BR', {
    timeZone: FUSO, weekday: 'short', hour: 'numeric', minute: 'numeric', hourCycle: 'h23',
  }).formatToParts(data);
  const dias = { 'dom.': 0, 'seg.': 1, 'ter.': 2, 'qua.': 3, 'qui.': 4, 'sex.': 5, 'sáb.': 6 };
  const pegar = (tipo) => partes.find((p) => p.type === tipo)?.value;
  return { dia: dias[pegar('weekday')] ?? 0, hora: Number(pegar('hour')) + Number(pegar('minute')) / 60 };
}

function proximaAbertura(dia) {
  for (let soma = 1; soma <= 7; soma += 1) {
    const proximo = (dia + soma) % 7;
    if (HORARIOS[proximo]) return soma === 1 ? 'Abre amanhã às 6h' : `Abre ${['domingo', 'segunda', 'terça', 'quarta', 'quinta', 'sexta', 'sábado'][proximo]} às 6h`;
  }
  return 'Abre às 6h';
}

/** Devolve o estado do momento. No esboço, `?estado=pico|aberto|fechado` força um estado (no sistema, só em desenvolvimento). */
export function estadoDoHorario(data = new Date()) {
  const pedido = new URLSearchParams(location.search).get('estado');
  const forcado = ['aberto', 'pico', 'fechado'].includes(pedido) ? pedido : null;
  const { dia, hora } = agoraEmBrasilia(data);
  const faixa = HORARIOS[dia];
  const aberto = faixa && hora >= faixa[0] && hora < faixa[1];
  const estado = forcado ?? (!aberto ? 'fechado' : hora >= PICO[0] && hora < PICO[1] ? 'pico' : 'aberto');

  if (estado === 'fechado') return { estado, texto: `Fechado agora · ${proximaAbertura(dia)}` };
  const fecha = faixa ? `${faixa[1]}h` : '17h';
  if (estado === 'pico') return { estado, texto: `Aberto agora · horário de maior movimento, até as 9h` };
  return { estado, texto: `Aberto agora · fecha às ${fecha}` };
}
