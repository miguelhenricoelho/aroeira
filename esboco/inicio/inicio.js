import '../global/global.js';
import '../folha/folha.css';
import '../whatsapp/whatsapp.css';
import './inicio.css';
import { montarMenu } from '../menu/menu.js';
import { montarRodape } from '../rodape/rodape.js';
import { montarMapa } from '../mapa/mapa.js';
import { montarFerramenta } from '../ferramenta/ferramenta.js';
import { desenharFolha } from '../folha/folha.js';
import { estadoDoHorario } from '../horario/horario.js';
import { icone } from '../icones/icones.js';
import { linkWhatsApp, mensagens, criarBotaoFlutuante } from '../whatsapp/whatsapp.js';
import { ativarRolagemPicPay } from '../picpay/picpay.js';

montarMenu('inicio');
montarRodape();

document.querySelector('[data-folha-heroi]').innerHTML = desenharFolha({ aFrente: 6 });

// Como funciona: a mesma folha conta os três passos (cheia, esvaziando, sua vez).
const FOLHAS_DOS_PASSOS = { 1: { aFrente: 10 }, 2: { aFrente: 4 }, 3: { aFrente: 0, vez: true } };
document.querySelectorAll('[data-passo-folha]').forEach((alvo) => {
  alvo.innerHTML = desenharFolha(FOLHAS_DOS_PASSOS[alvo.dataset.passoFolha]);
});
document.querySelector('[data-folha-final]').innerHTML = desenharFolha({ aFrente: 0, vez: true, classe: 'folha--clara' });
montarFerramenta(document.querySelector('[data-ferramenta]'), { contexto: 'site' });
montarMapa(document.querySelector('[data-mapa]'));

// Estado por horário: o texto do botão e a mensagem pronta mudam juntos.
const horario = estadoDoHorario();
document.querySelector('[data-estado-horario]').innerHTML = `${icone('relogio')}<span>${horario.texto}</span>`;
document.body.dataset.horario = horario.estado;

const zapContato = document.querySelector('[data-zap-contato]');
const fechado = horario.estado === 'fechado';
zapContato.href = linkWhatsApp(fechado ? mensagens.contatoFechado : mensagens.contatoAberto);
zapContato.innerHTML = `${icone('conversa')}${fechado ? 'Mandar dúvida para amanhã' : 'Tirar dúvida pelo WhatsApp'}`;
document.querySelector('[data-contato-texto]').textContent = fechado
  ? 'Estamos fechados agora. Deixe a sua dúvida e a recepção responde quando abrir.'
  : 'A recepção responde pelo WhatsApp durante o horário de atendimento.';

document.querySelectorAll('[data-icone]').forEach((link) => {
  link.insertAdjacentHTML('afterbegin', icone(link.dataset.icone));
});

criarBotaoFlutuante(mensagens.flutuante);
ativarRolagemPicPay();
