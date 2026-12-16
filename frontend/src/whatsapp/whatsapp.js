const NUMERO = '5585900003333';

/** Toda mensagem termina com "(pelo site)", para a clínica saber de onde veio a conversa. */
export function linkWhatsApp(mensagem) {
  return `https://wa.me/${NUMERO}?text=${encodeURIComponent(`${mensagem} (pelo site)`)}`;
}

export const mensagens = {
  contatoAberto: 'Olá, Aroeira! Tenho uma dúvida sobre o atendimento.',
  contatoFechado: 'Olá, Aroeira! Vi que vocês estão fechados agora e queria deixar uma dúvida para amanhã.',
  rodape: 'Olá, Aroeira! Vim pelo site e tenho uma dúvida.',
  flutuante: 'Olá, Aroeira! Tenho uma dúvida sobre os exames e a fila.',
  prioridade: 'Olá! Fiz a verificação de prioridade no site da Aroeira e fiquei com uma dúvida antes de ir.',
  senha: (codigo) => `Olá! Estou com a senha ${codigo} de hoje e tenho uma dúvida sobre a minha vez.`,
};
