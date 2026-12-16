import { useEffect, useState } from 'react';
import { flushSync } from 'react-dom';
import { MarcaDaFolha } from '../folha/Folha.jsx';
import Icone from '../icones/Icone.jsx';
import { usarTitulo } from '../publico/usarTitulo.js';
import { publico } from '../services/api.js';
import { assinar, ouvirConexao, topicos } from '../services/tempo-real.js';
import { falarChamada, prepararSom, somAtivo, tocarChamada } from './som.js';
import './tv.css';

const PREFERENCIA_SOM = 'aroeira-tv-som';
const ITENS_NA_LISTA = 5;

function lerPreferencia() {
  try {
    return localStorage.getItem(PREFERENCIA_SOM);
  } catch {
    return null;
  }
}

function guardarPreferencia() {
  try {
    localStorage.setItem(PREFERENCIA_SOM, 'sim');
  } catch {
    // Sem armazenamento: a TV pergunta de novo da próxima vez.
  }
}

function FolioloDaLista() {
  return (
    <svg className="tv__item-folha" viewBox="0 0 24 12" aria-hidden="true">
      <path d="M0 6 C 6 0, 18 0, 24 6 C 18 12, 6 12, 0 6 Z" />
    </svg>
  );
}

/** Junta a chamada nova na frente e tira a mesma senha da lista (quando é chamada de novo). */
export function juntarChamada(chamadas, nova) {
  return [nova, ...chamadas.filter((item) => item.codigo !== nova.codigo)].slice(0, ITENS_NA_LISTA + 1);
}

/** Painel da TV da recepção (8 m, TV de 50"). Também roda na demonstração com a unidade "demo". */
export default function Tv({ unidade = 'aroeira', embutido = false }) {
  usarTitulo(embutido ? null : 'Painel · Aroeira');
  const [chamadas, setChamadas] = useState([]);
  const [som, setSom] = useState(false);
  const [conectado, setConectado] = useState(true);
  const [agora, setAgora] = useState(() => new Date());

  useEffect(() => {
    const intervalo = setInterval(() => setAgora(new Date()), 15_000);
    return () => clearInterval(intervalo);
  }, []);

  useEffect(() => {
    let ativo = true;
    publico
      .painel(unidade)
      .then((painel) => ativo && setChamadas(painel.ultimas))
      .catch(() => null);

    const cancelar = assinar(topicos.chamadas(unidade), (nova) => {
      const trocar = () => setChamadas((atuais) => juntarChamada(atuais, nova));
      const reduzido = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
      if (document.startViewTransition && !reduzido && !embutido) {
        document.startViewTransition(() => flushSync(trocar));
      } else {
        trocar();
      }
      tocarChamada();
      falarChamada(nova.codigo, nova.guiche);
    });
    const cancelarConexao = ouvirConexao(setConectado);
    return () => {
      ativo = false;
      cancelar();
      cancelarConexao();
    };
  }, [unidade, embutido]);

  useEffect(() => {
    if (lerPreferencia() === 'sim') {
      prepararSom()
        .then(() => setSom(somAtivo()))
        .catch(() => setSom(false));
    }
  }, []);

  async function ativarSom() {
    await prepararSom();
    guardarPreferencia();
    setSom(somAtivo());
    tocarChamada();
  }

  const [atual, ...ultimas] = chamadas;

  return (
    <div className={`tv ${embutido ? 'tv--embutida' : ''}`}>
      <header className="tv__topo">
        <div className="tv__marca">
          <span className="tv__folha">
            <MarcaDaFolha classe="folha--clara" />
          </span>
          <span className="tv__nome">
            Aroeira<span>Recepção</span>
          </span>
        </div>
        <div className="tv__topo-direita">
          {!som && (
            <button className="tv__som" type="button" onClick={ativarSom}>
              <Icone nome="som" />
              <span>Ativar som da chamada</span>
            </button>
          )}
          <p className="tv__hora numero">
            {new Intl.DateTimeFormat('pt-BR', { timeZone: 'America/Fortaleza', hour: '2-digit', minute: '2-digit' }).format(
              agora,
            )}
          </p>
        </div>
      </header>

      <main className="tv__principal">
        <section className="tv__agora" aria-labelledby="tv-agora">
          <h1 id="tv-agora" className="tv__rotulo">
            Chamando agora
          </h1>
          <div className="tv__cartao" aria-live="assertive">
            {atual ? (
              <>
                <p className="tv__senha numero">
                  <span className="oculto">Senha </span>
                  {atual.codigo}
                </p>
                <p className="tv__guiche">
                  <span className="tv__guiche-rotulo">Guichê</span>
                  <span className="tv__guiche-numero numero">{atual.guiche}</span>
                </p>
              </>
            ) : (
              <p className="tv__espera">Aguardando a primeira chamada do dia.</p>
            )}
          </div>
        </section>

        <section className="tv__ultimas" aria-labelledby="tv-ultimas">
          <h2 id="tv-ultimas" className="tv__rotulo">
            Últimas chamadas
          </h2>
          <ol className="tv__lista">
            {ultimas.map((item) => (
              <li key={`${item.codigo}-${item.momento}`}>
                <FolioloDaLista />
                <span className="tv__item-senha numero">{item.codigo}</span>
                <span className="tv__item-guiche">
                  Guichê <span className="numero">{item.guiche}</span>
                </span>
              </li>
            ))}
          </ol>
        </section>
      </main>

      <footer className="tv__base">
        <p>{conectado ? 'Acompanhe pelo celular: aponte a câmera para o QR do seu ticket.' : 'Reconectando ao sistema…'}</p>
        <p className="tv__lei">A fila preferencial é chamada antes, por lei.</p>
      </footer>
    </div>
  );
}
