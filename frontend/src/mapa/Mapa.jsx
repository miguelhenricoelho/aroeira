import { useState } from 'react';
import Icone from '../icones/Icone.jsx';
import './mapa.css';

const DESTINO = encodeURIComponent('Av. Exemplo, 1500, Aldeota, Fortaleza - CE');

/** O mapa do Google só carrega depois do toque, porque ele grava cookies (LGPD). */
export default function Mapa() {
  const [aberto, setAberto] = useState(false);
  return (
    <div className="mapa">
      <div className="mapa__cartao">
        <p className="mapa__nome">Clínica Aroeira Diagnósticos</p>
        <p>Av. Exemplo, 1500, Aldeota, Fortaleza – CE</p>
        <p className="mapa__referencia">É ali, em frente à aroeira da calçada.</p>
        <div className="mapa__acoes">
          <button className="botao botao--primario" type="button" disabled={aberto} onClick={() => setAberto(true)}>
            <Icone nome="mapa" />
            Ver mapa
          </button>
          <a
            className="botao botao--secundario"
            href={`https://www.google.com/maps/dir/?api=1&destination=${DESTINO}`}
            target="_blank"
            rel="noopener"
          >
            <Icone nome="rota" />
            Como chegar
          </a>
          <a
            className="mapa__abrir"
            href={`https://www.google.com/maps/search/?api=1&query=${DESTINO}`}
            target="_blank"
            rel="noopener"
          >
            Abrir no Maps <Icone nome="externo" />
          </a>
        </div>
        <p className="mapa__aviso">Ao abrir o mapa, o Google pode gravar cookies no seu navegador.</p>
      </div>
      <div className={`mapa__quadro ${aberto ? 'mapa__quadro--aberto' : ''}`}>
        {aberto ? (
          <iframe
            title="Mapa da Clínica Aroeira"
            loading="lazy"
            referrerPolicy="no-referrer-when-downgrade"
            src={`https://www.google.com/maps?q=${DESTINO}&output=embed`}
          />
        ) : (
          <p className="mapa__espera">O mapa abre aqui quando você tocar em “Ver mapa”.</p>
        )}
      </div>
    </div>
  );
}
