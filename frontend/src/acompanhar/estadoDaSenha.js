// Textos da página de acompanhamento para cada estado da senha. Funções puras, testadas sozinhas.
import { textoDaFaixa } from '../horario/horario.js';

export const PERTO = 2;

function estimativa(faixa) {
  const texto = textoDaFaixa(faixa);
  return texto === 'agora' ? 'Estimativa: é a próxima.' : `Estimativa: ${texto.replace('–', ' a ')}.`;
}

function horaCurta(instante) {
  if (!instante) return '';
  return new Intl.DateTimeFormat('pt-BR', {
    timeZone: 'America/Fortaleza',
    hour: '2-digit',
    minute: '2-digit',
  }).format(new Date(instante));
}

export function telaDaSenha(senha) {
  const aFrente = senha.pessoasAFrente;
  switch (senha.estado) {
    case 'EMITIDA':
      if (aFrente === 0) {
        return {
          variante: 'perto',
          aFrente: 0,
          titulo: 'Você é a próxima pessoa. Fique perto da recepção.',
          estimativa: estimativa(senha.estimativa),
          apoio: 'A sua senha vai aparecer no painel da TV, com som e voz.',
        };
      }
      if (aFrente <= PERTO) {
        return {
          variante: 'perto',
          aFrente,
          titulo: `${aFrente === 1 ? 'Falta 1 pessoa' : `Faltam ${aFrente} pessoas`}. Fique perto da recepção.`,
          estimativa: estimativa(senha.estimativa),
          apoio: 'A sua senha vai aparecer no painel da TV, com som e voz.',
        };
      }
      return {
        variante: 'fila',
        aFrente,
        titulo: `Faltam ${aFrente} pessoas antes de você.`,
        estimativa: estimativa(senha.estimativa),
        apoio: 'Pode aguardar sentado. Esta página muda sozinha quando chegar a sua vez.',
      };
    case 'CHAMADA':
      return {
        variante: 'chamada',
        aFrente: 0,
        vez: true,
        titulo: `Sua vez. Dirija‑se ao guichê ${senha.guiche}.`,
        estimativa: senha.chamadas > 1 ? `Chamada ${senha.chamadas} vezes.` : 'Sua senha acabou de ser chamada.',
        apoio: 'Se você não estiver perto, a senha é chamada de novo, até 3 vezes.',
      };
    case 'EM_ATENDIMENTO':
      return {
        variante: 'atendimento',
        aFrente: 0,
        vez: true,
        titulo: `Você está em atendimento no guichê ${senha.guiche}.`,
        estimativa: '',
        apoio: 'Quando terminar, esta página mostra que o atendimento foi concluído.',
      };
    case 'FINALIZADA':
      return {
        variante: 'finalizada',
        aFrente: 0,
        vez: true,
        titulo: 'Atendimento concluído.',
        estimativa: '',
        apoio: 'Obrigado pela paciência. Se tiver alguma dúvida, a recepção responde pelo WhatsApp.',
      };
    case 'AUSENTE':
      return {
        variante: 'ausente',
        aFrente: 0,
        titulo: 'Sua senha foi chamada 3 vezes.',
        estimativa: 'Procure a recepção para saber como seguir.',
        apoio: 'A recepção vê o histórico da sua senha, com a hora de cada chamada.',
      };
    default:
      return {
        variante: 'cancelada',
        aFrente: 0,
        titulo: 'Esta senha foi cancelada.',
        estimativa: '',
        apoio: 'Se ainda precisar do atendimento, tire uma nova senha no totem.',
      };
  }
}

export { horaCurta };
