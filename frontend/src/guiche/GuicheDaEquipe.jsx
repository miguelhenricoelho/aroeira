import { useEffect, useState } from 'react';
import { usarTitulo } from '../publico/usarTitulo.js';
import { api } from '../services/api.js';
import Guiche from './Guiche.jsx';

const GUICHE_ESCOLHIDO = 'aroeira-guiche';

function lerGuiche() {
  try {
    return Number(sessionStorage.getItem(GUICHE_ESCOLHIDO)) || null;
  } catch {
    return null;
  }
}

function guardarGuiche(numero) {
  try {
    if (numero) sessionStorage.setItem(GUICHE_ESCOLHIDO, String(numero));
    else sessionStorage.removeItem(GUICHE_ESCOLHIDO);
  } catch {
    // Sem armazenamento: a escolha vale só enquanto a página estiver aberta.
  }
}

export const fonteDaEquipe = {
  painel: () => api.get('/equipe/painel', { autenticado: true }),
  agir: (guiche, acao) => api.post(`/equipe/guiches/${guiche.id}/${acao}`, undefined, { autenticado: true }),
};

/** Guichê da área da equipe: primeiro a pessoa escolhe em qual guichê está sentada. */
export default function GuicheDaEquipe() {
  const [numero, setNumero] = useState(lerGuiche);
  const [guiches, setGuiches] = useState(null);
  usarTitulo(numero ? `Guichê ${numero} · Aroeira` : 'Escolher guichê · Aroeira');

  useEffect(() => {
    if (numero) return;
    fonteDaEquipe
      .painel()
      .then((painel) => setGuiches(painel.guiches))
      .catch(() => setGuiches([]));
  }, [numero]);

  function escolher(novo) {
    guardarGuiche(novo);
    setNumero(novo);
  }

  if (!numero) {
    return (
      <main className="guiche__escolha">
        <h1>Em qual guichê você está?</h1>
        <div className="guiche__escolha-lista">
          {(guiches ?? []).map((guiche) => (
            <button
              key={guiche.id}
              type="button"
              className="guiche__escolha-botao"
              disabled={!guiche.ativo}
              onClick={() => escolher(guiche.numero)}
            >
              <span className="numero">{guiche.numero}</span>
              {guiche.preferencial ? 'Preferencial' : 'Guichê'}
              {!guiche.ativo && ' · desativado'}
            </button>
          ))}
        </div>
      </main>
    );
  }

  return (
    <div>
      <div className="guiche__troca">
        <strong>Guichê {numero}</strong>
        <button type="button" className="guiche__trocar" onClick={() => escolher(null)}>
          Trocar de guichê
        </button>
      </div>
      <Guiche fonte={fonteDaEquipe} numero={numero} unidade="aroeira" />
    </div>
  );
}
