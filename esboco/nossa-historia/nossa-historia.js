import '../global/global.js';
import '../folha/folha.css';
import '../whatsapp/whatsapp.css';
import '../inicio/inicio.css';
import './nossa-historia.css';
import { montarMenu } from '../menu/menu.js';
import { montarRodape } from '../rodape/rodape.js';
import { montarMolduras } from '../moldura/moldura.js';
import { desenharFolha } from '../folha/folha.js';
import { mensagens, criarBotaoFlutuante } from '../whatsapp/whatsapp.js';
import { ativarRolagemPicPay } from '../picpay/picpay.js';

montarMenu('historia');
montarRodape();
montarMolduras();
document.querySelector('[data-folha-final]').innerHTML = desenharFolha({ aFrente: 0, vez: true, classe: 'folha--clara' });
criarBotaoFlutuante(mensagens.flutuante);
ativarRolagemPicPay();
