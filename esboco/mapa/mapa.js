import { icone } from '../icones/icones.js';
import './mapa.css';

const ENDERECO = 'Av. Exemplo, 1500, Aldeota, Fortaleza - CE';

export function montarMapa(alvo) {
  const destino = encodeURIComponent(ENDERECO);
  alvo.classList.add('mapa');
  alvo.innerHTML = `
    <div class="mapa__cartao">
      <p class="mapa__nome">Clínica Aroeira Diagnósticos</p>
      <p>Av. Exemplo, 1500, Aldeota, Fortaleza – CE</p>
      <p class="mapa__referencia">É ali, em frente à aroeira da calçada.</p>
      <div class="mapa__acoes">
        <button class="botao botao--primario" type="button" data-ver-mapa>${icone('mapa')}Ver mapa</button>
        <a class="botao botao--secundario" href="https://www.google.com/maps/dir/?api=1&destination=${destino}" target="_blank" rel="noopener">${icone('rota')}Como chegar</a>
        <a class="mapa__abrir" href="https://www.google.com/maps/search/?api=1&query=${destino}" target="_blank" rel="noopener">Abrir no Maps ${icone('externo')}</a>
      </div>
      <p class="mapa__aviso">Ao abrir o mapa, o Google pode gravar cookies no seu navegador.</p>
    </div>
    <div class="mapa__quadro" data-quadro><p class="mapa__espera">O mapa abre aqui quando você tocar em “Ver mapa”.</p></div>`;

  alvo.querySelector('[data-ver-mapa]').addEventListener('click', (evento) => {
    const quadro = alvo.querySelector('[data-quadro]');
    quadro.innerHTML = `<iframe title="Mapa da Clínica Aroeira" loading="lazy" referrerpolicy="no-referrer-when-downgrade"
      src="https://www.google.com/maps?q=${destino}&output=embed"></iframe>`;
    quadro.classList.add('mapa__quadro--aberto');
    evento.currentTarget.disabled = true;
  });
}
