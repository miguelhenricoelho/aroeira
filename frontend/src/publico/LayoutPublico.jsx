import { Outlet } from 'react-router';
import Menu from '../menu/Menu.jsx';
import Rodape from '../rodape/Rodape.jsx';
import BotaoFlutuante from '../whatsapp/BotaoFlutuante.jsx';
import { mensagens } from '../whatsapp/whatsapp.js';

/** Moldura das páginas públicas: menu, conteúdo, rodapé e o WhatsApp flutuante do celular. */
export default function LayoutPublico() {
  return (
    <>
      <a className="pular" href="#conteudo">
        Pular para o conteúdo
      </a>
      <Menu />
      <div id="conteudo">
        <Outlet />
      </div>
      <Rodape />
      <BotaoFlutuante mensagem={mensagens.flutuante} />
    </>
  );
}
