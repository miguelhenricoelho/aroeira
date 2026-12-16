import { useEffect, useRef, useState } from 'react';
import { Link, NavLink } from 'react-router';
import { MarcaDaFolha } from '../folha/Folha.jsx';
import Icone from '../icones/Icone.jsx';
import { linkWhatsApp, mensagens } from '../whatsapp/whatsapp.js';
import './menu.css';

const LINKS = [
  { texto: 'Início', para: '/', fim: true },
  { texto: 'Nossa história', para: '/nossa-historia' },
];

function Marca() {
  return (
    <Link className="marca" to="/" aria-label="Clínica Aroeira Diagnósticos, ir para o início">
      <span className="marca__folha">
        <MarcaDaFolha />
      </span>
      <span className="marca__nome">
        Aroeira<span className="marca__sub">Diagnósticos</span>
      </span>
    </Link>
  );
}

export default function Menu() {
  const [aberto, setAberto] = useState(false);
  const [mexeu, setMexeu] = useState(false);
  const abrir = useRef(null);
  const fechar = useRef(null);

  useEffect(() => {
    document.documentElement.classList.toggle('sem-rolagem', aberto);
    if (mexeu) (aberto ? fechar : abrir).current?.focus();
    return () => document.documentElement.classList.remove('sem-rolagem');
  }, [aberto, mexeu]);

  function definir(valor) {
    setMexeu(true);
    setAberto(valor);
  }

  const links = LINKS.map((link) => (
    <li key={link.para}>
      <NavLink to={link.para} end={link.fim} onClick={() => definir(false)}>
        {link.texto}
      </NavLink>
    </li>
  ));

  return (
    <header className="menu">
      <div className="menu__barra container">
        <Marca />
        <nav className="menu__nav" aria-label="Principal">
          <ul>{links}</ul>
          <Link className="botao botao--primario menu__acao" to="/acompanhar">
            Acompanhar senha
          </Link>
        </nav>
        <button
          ref={abrir}
          className="menu__abrir"
          type="button"
          aria-expanded={aberto}
          aria-controls="menu-celular"
          onClick={() => definir(true)}
        >
          <Icone nome="menu" />
          <span>Menu</span>
        </button>
      </div>
      <div
        className="menu__celular"
        id="menu-celular"
        hidden={!aberto}
        onKeyDown={(evento) => evento.key === 'Escape' && definir(false)}
      >
        <div className="menu__celular-topo container">
          <Marca />
          <button ref={fechar} className="menu__fechar" type="button" onClick={() => definir(false)}>
            <Icone nome="fechar" />
            <span>Fechar</span>
          </button>
        </div>
        <nav className="menu__celular-nav container" aria-label="Principal no celular">
          <ul>
            {links}
            <li>
              <NavLink to="/acompanhar" onClick={() => definir(false)}>
                Acompanhar minha senha
              </NavLink>
            </li>
          </ul>
          <a
            className="botao botao--secundario"
            data-zap
            href={linkWhatsApp(mensagens.contatoAberto)}
            target="_blank"
            rel="noopener"
          >
            <Icone nome="conversa" /> Tirar dúvida pelo WhatsApp
          </a>
        </nav>
      </div>
    </header>
  );
}
