import { icone } from '../icones/icones.js';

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

const DISTANCIA_PERTO = 120;

/** Botão flutuante do celular: aparece depois de rolar 60% da tela e some nos casos do Módulo D. */
export function criarBotaoFlutuante(mensagem) {
  const botao = document.createElement('a');
  botao.className = 'zap-flutuante';
  botao.href = linkWhatsApp(mensagem);
  botao.target = '_blank';
  botao.rel = 'noopener';
  botao.innerHTML = `${icone('conversa')}<span>Tirar dúvida</span>`;
  botao.setAttribute('aria-label', 'Tirar dúvida pelo WhatsApp');
  document.body.append(botao);

  const rodape = document.querySelector('.rodape');
  let rodapeVisivel = false;
  if (rodape) {
    new IntersectionObserver(([entrada]) => {
      rodapeVisivel = entrada.isIntersecting;
      atualizar();
    }).observe(rodape);
  }

  function outroZapPerto() {
    const meu = botao.getBoundingClientRect();
    return [...document.querySelectorAll('[data-zap]')].some((outro) => {
      const caixa = outro.getBoundingClientRect();
      const naMetadeDeBaixo = caixa.top > window.innerHeight / 2 && caixa.top < window.innerHeight;
      return naMetadeDeBaixo && Math.abs(caixa.top - meu.top) < DISTANCIA_PERTO;
    });
  }

  function tecladoAberto() {
    const ativo = document.activeElement;
    return ativo && ['INPUT', 'TEXTAREA', 'SELECT'].includes(ativo.tagName);
  }

  function atualizar() {
    const passouDaPrimeiraTela = window.scrollY > window.innerHeight * 0.6;
    const visivel = passouDaPrimeiraTela && !rodapeVisivel && !tecladoAberto() && !outroZapPerto();
    botao.classList.toggle('zap-flutuante--visivel', visivel);
    botao.tabIndex = visivel ? 0 : -1;
  }

  window.addEventListener('scroll', atualizar, { passive: true });
  window.addEventListener('resize', atualizar);
  document.addEventListener('focusin', atualizar);
  document.addEventListener('focusout', atualizar);
  atualizar();
}
