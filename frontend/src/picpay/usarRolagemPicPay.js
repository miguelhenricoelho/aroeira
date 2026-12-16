import { useEffect } from 'react';
import './picpay.css';

/**
 * Rolagem estilo PicPay: o herói fica parado e a página sobe por cima como uma folha só.
 * Se o herói for mais alto que a tela, ele rola até o fim antes de parar.
 */
export function usarRolagemPicPay(heroi) {
  useEffect(() => {
    const elemento = heroi.current;
    if (!elemento) return undefined;
    const menu = document.querySelector('.menu');

    function ajustar() {
      const alturaMenu = menu ? menu.offsetHeight : 0;
      const topo = Math.min(alturaMenu, window.innerHeight - elemento.offsetHeight);
      elemento.style.setProperty('--topo-heroi', `${topo}px`);
    }

    ajustar();
    window.addEventListener('resize', ajustar);
    document.fonts?.ready.then(ajustar);
    return () => window.removeEventListener('resize', ajustar);
  }, [heroi]);
}
