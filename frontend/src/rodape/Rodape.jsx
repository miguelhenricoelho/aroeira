import { Link } from 'react-router';
import { MarcaDaFolha } from '../folha/Folha.jsx';
import Icone from '../icones/Icone.jsx';
import { linkWhatsApp, mensagens } from '../whatsapp/whatsapp.js';
import './rodape.css';

const TAMANHO = 22;
const PARES = Array.from({ length: Math.ceil((1200 - 40) / 64) }, (_, indice) => 40 + indice * 64);

function Nervura() {
  return (
    <svg className="rodape__nervura" viewBox="0 0 1200 60" preserveAspectRatio="none" aria-hidden="true" focusable="false">
      <path className="rodape__nervura-linha" d="M0 30 Q 600 22 1200 30" />
      <g className="rodape__nervura-folhas">
        {PARES.map((x) => (
          <g key={x}>
            <path d={`M${x} 30 c 6 -4 ${TAMANHO * 0.7} -10 ${TAMANHO} -14 c -4 6 -12 12 -${TAMANHO} 14 Z`} />
            <path d={`M${x + 18} 30 c 6 4 ${TAMANHO * 0.7} 10 ${TAMANHO} 14 c -4 -6 -12 -12 -${TAMANHO} -14 Z`} />
          </g>
        ))}
      </g>
    </svg>
  );
}

export default function Rodape() {
  return (
    <footer className="rodape">
      <Nervura />
      <div className="rodape__grade container">
        <div className="rodape__marca">
          <span className="rodape__folha">
            <MarcaDaFolha classe="folha--clara" />
          </span>
          <p className="rodape__nome">Clínica Aroeira Diagnósticos</p>
          <p>
            Av. Exemplo, 1500, Aldeota
            <br />
            Fortaleza – CE
          </p>
        </div>
        <div>
          <h2 className="rodape__titulo">Horários</h2>
          <p>Segunda a sexta, das 6h às 17h</p>
          <p>Sábado, das 6h às 11h</p>
        </div>
        <div>
          <h2 className="rodape__titulo">Contato</h2>
          <ul className="rodape__lista">
            <li>
              <a data-zap href={linkWhatsApp(mensagens.rodape)} target="_blank" rel="noopener">
                <Icone nome="conversa" />
                WhatsApp (85) 90000-3333
              </a>
            </li>
            <li>
              <a href="mailto:contato@aroeira.fake">
                <Icone nome="email" />
                contato@aroeira.fake
              </a>
            </li>
            <li>
              <a href="https://www.instagram.com/clinicaaroeira.fake" target="_blank" rel="noopener">
                <Icone nome="instagram" />
                @clinicaaroeira.fake
              </a>
            </li>
          </ul>
        </div>
        <div>
          <h2 className="rodape__titulo">Páginas</h2>
          <ul className="rodape__lista">
            <li>
              <Link to="/">Início</Link>
            </li>
            <li>
              <Link to="/nossa-historia">Nossa história</Link>
            </li>
            <li>
              <Link to="/acompanhar">Acompanhar minha senha</Link>
            </li>
            <li>
              <Link to="/privacidade">Política de privacidade</Link>
            </li>
            <li>
              <Link to="/demo">Ver a demonstração do sistema</Link>
            </li>
          </ul>
        </div>
      </div>
      <div className="rodape__base container">
        <p>Em caso de emergência, ligue 192 ou procure um pronto atendimento.</p>
        <p className="rodape__legal">
          <span>© {new Date().getFullYear()} Clínica Aroeira Diagnósticos</span>
          <Link className="rodape__equipe" to="/equipe">
            Área da equipe
          </Link>
        </p>
      </div>
    </footer>
  );
}
