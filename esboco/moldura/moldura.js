import { desenharFolha } from '../folha/folha.js';
import './moldura.css';

/**
 * Molduras de foto.
 * Com `data-foto`, mostra a foto (com largura e altura reservadas, sem salto de layout).
 * Sem foto, mostra a moldura desenhada com a legenda do que vai ali (Base, 6.1).
 */
export function montarMolduras() {
  document.querySelectorAll('[data-moldura]').forEach((alvo) => {
    alvo.classList.add('moldura');
    const { foto, alt, largura, altura, posicao, prioridade } = alvo.dataset;

    if (foto) {
      alvo.classList.add('moldura--foto');
      alvo.innerHTML = `<img src="${foto}" alt="${alt ?? ''}" width="${largura}" height="${altura}"
        ${prioridade === 'alta' ? 'fetchpriority="high"' : 'loading="lazy"'} decoding="async"
        style="object-position:${posicao ?? '50% 50%'}" />`;
      return;
    }

    alvo.innerHTML = `
      <div class="moldura__desenho">${desenharFolha({ aFrente: 10, classe: 'folha--marca' })}</div>
      <figcaption class="moldura__legenda">Foto: ${alvo.dataset.moldura}</figcaption>`;
  });
}
