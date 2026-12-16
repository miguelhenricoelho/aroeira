import { useEffect, useRef, useState } from 'react';
import Icone from '../icones/Icone.jsx';
import { linkWhatsApp } from './whatsapp.js';
import './whatsapp.css';

const DISTANCIA_PERTO = 120;

/**
 * Botão flutuante do celular: aparece depois de rolar 60% da tela e some perto do rodapé,
 * com o teclado aberto ou quando outro botão de WhatsApp está perto dele.
 */
export default function BotaoFlutuante({ mensagem }) {
  const botao = useRef(null);
  const [visivel, setVisivel] = useState(false);

  useEffect(() => {
    let rodapeVisivel = false;
    const rodape = document.querySelector('.rodape');
    const observador = rodape
      ? new IntersectionObserver(([entrada]) => {
          rodapeVisivel = entrada.isIntersecting;
          atualizar();
        })
      : null;
    if (rodape) observador.observe(rodape);

    function outroZapPerto() {
      if (!botao.current) return false;
      const meu = botao.current.getBoundingClientRect();
      return [...document.querySelectorAll('[data-zap]')].some((outro) => {
        const caixa = outro.getBoundingClientRect();
        const naMetadeDeBaixo = caixa.top > window.innerHeight / 2 && caixa.top < window.innerHeight;
        return naMetadeDeBaixo && Math.abs(caixa.top - meu.top) < DISTANCIA_PERTO;
      });
    }

    function tecladoAberto() {
      const ativo = document.activeElement;
      return Boolean(ativo && ['INPUT', 'TEXTAREA', 'SELECT'].includes(ativo.tagName));
    }

    function atualizar() {
      const passouDaPrimeiraTela = window.scrollY > window.innerHeight * 0.6;
      setVisivel(passouDaPrimeiraTela && !rodapeVisivel && !tecladoAberto() && !outroZapPerto());
    }

    window.addEventListener('scroll', atualizar, { passive: true });
    window.addEventListener('resize', atualizar);
    document.addEventListener('focusin', atualizar);
    document.addEventListener('focusout', atualizar);
    atualizar();
    return () => {
      observador?.disconnect();
      window.removeEventListener('scroll', atualizar);
      window.removeEventListener('resize', atualizar);
      document.removeEventListener('focusin', atualizar);
      document.removeEventListener('focusout', atualizar);
    };
  }, []);

  return (
    <a
      ref={botao}
      className={`zap-flutuante ${visivel ? 'zap-flutuante--visivel' : ''}`}
      href={linkWhatsApp(mensagem)}
      target="_blank"
      rel="noopener"
      tabIndex={visivel ? 0 : -1}
      aria-label="Tirar dúvida pelo WhatsApp"
    >
      <Icone nome="conversa" />
      <span>Tirar dúvida</span>
    </a>
  );
}
