import { marcaDaFolha } from '../folha/folha.js';
import { icone } from '../icones/icones.js';
import { linkWhatsApp, mensagens } from '../whatsapp/whatsapp.js';
import './rodape.css';

function nervura() {
  const pares = [];
  for (let x = 40; x < 1200; x += 64) {
    const tamanho = 22;
    pares.push(
      `<path d="M${x} 30 c 6 -4 ${tamanho * 0.7} -10 ${tamanho} -14 c -4 6 -12 12 -${tamanho} 14 Z" />`,
      `<path d="M${x + 18} 30 c 6 4 ${tamanho * 0.7} 10 ${tamanho} 14 c -4 -6 -12 -12 -${tamanho} -14 Z" />`,
    );
  }
  return `
    <svg class="rodape__nervura" viewBox="0 0 1200 60" preserveAspectRatio="none" aria-hidden="true" focusable="false">
      <path class="rodape__nervura-linha" d="M0 30 Q 600 22 1200 30" />
      <g class="rodape__nervura-folhas">${pares.join('')}</g>
    </svg>`;
}

export function montarRodape() {
  const alvo = document.querySelector('#rodape');
  alvo.className = 'rodape';
  alvo.innerHTML = `
    ${nervura()}
    <div class="rodape__grade container">
      <div class="rodape__marca">
        <span class="rodape__folha">${marcaDaFolha('folha--clara')}</span>
        <p class="rodape__nome">Clínica Aroeira Diagnósticos</p>
        <p>Av. Exemplo, 1500, Aldeota<br />Fortaleza – CE</p>
      </div>
      <div>
        <h2 class="rodape__titulo">Horários</h2>
        <p>Segunda a sexta, das 6h às 17h</p>
        <p>Sábado, das 6h às 11h</p>
      </div>
      <div>
        <h2 class="rodape__titulo">Contato</h2>
        <ul class="rodape__lista">
          <li><a data-zap href="${linkWhatsApp(mensagens.rodape)}" target="_blank" rel="noopener">${icone('conversa')}WhatsApp (85) 90000-3333</a></li>
          <li><a href="mailto:contato@aroeira.fake">${icone('email')}contato@aroeira.fake</a></li>
          <li><a href="https://www.instagram.com/clinicaaroeira.fake" target="_blank" rel="noopener">${icone('instagram')}@clinicaaroeira.fake</a></li>
        </ul>
      </div>
      <div>
        <h2 class="rodape__titulo">Páginas</h2>
        <ul class="rodape__lista">
          <li><a href="/">Início</a></li>
          <li><a href="/nossa-historia/nossa-historia.html">Nossa história</a></li>
          <li><a href="/acompanhar/acompanhar.html">Acompanhar minha senha</a></li>
          <li><a href="/esboco/esboco.html#privacidade">Política de privacidade</a></li>
        </ul>
      </div>
    </div>
    <div class="rodape__base container">
      <p>Em caso de emergência, ligue 192 ou procure um pronto atendimento.</p>
      <p class="rodape__legal">
        <span>© <span data-ano></span> Clínica Aroeira Diagnósticos</span>
        <a class="rodape__equipe" href="/guiche/guiche.html">Área da equipe</a>
      </p>
    </div>`;
  alvo.querySelector('[data-ano]').textContent = String(new Date().getFullYear());
}
