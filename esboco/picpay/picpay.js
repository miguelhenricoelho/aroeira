import './picpay.css';

// Rolagem estilo PicPay: o hero fica parado e a página sobe por cima como uma folha só.
// Se o hero for mais alto que a tela, ele rola até o fim antes de parar.
export function ativarRolagemPicPay() {
  const heroi = document.querySelector('.heroi');
  if (!heroi) return;
  const menu = document.querySelector('.menu');

  function ajustar() {
    const alturaMenu = menu ? menu.offsetHeight : 0;
    const topo = Math.min(alturaMenu, window.innerHeight - heroi.offsetHeight);
    heroi.style.setProperty('--topo-heroi', `${topo}px`);
  }

  ajustar();
  window.addEventListener('resize', ajustar);
  if (document.fonts) document.fonts.ready.then(ajustar);
}
