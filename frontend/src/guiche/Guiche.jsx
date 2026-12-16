import { useCallback, useEffect, useRef, useState } from 'react';
import { assinar, topicos } from '../services/tempo-real.js';
import './guiche.css';

const RECARGA_MS = 15_000;
const ATALHOS = { c: 'chamar', r: 'chamar-de-novo', i: 'iniciar', f: 'finalizar', a: 'ausente' };
const ESTADOS = { CHAMADA: 'Chamada no painel', EM_ATENDIMENTO: 'Em atendimento' };

const AVISOS = {
  chamar: (senha, guiche) => `${senha.codigo} chamada no guichê ${guiche}. O painel e o celular já foram avisados.`,
  'chamar-de-novo': (senha) => `${senha.codigo} chamada de novo (${senha.chamadas}ª vez).`,
  iniciar: (senha) => `Atendimento de ${senha.codigo} iniciado.`,
  finalizar: (senha) => `Atendimento de ${senha.codigo} finalizado.`,
  ausente: (senha) => `${senha.codigo} marcada como ausente.`,
};

function minutosDesde(inicio, fim = Date.now()) {
  return Math.max(0, Math.round((new Date(fim).getTime() - new Date(inicio).getTime()) / 60_000));
}

/**
 * Tela do guichê. Quem decide a próxima senha é o servidor; aqui só se pede "chamar próxima".
 * `fonte` liga a tela à área da equipe (com login) ou à demonstração (sem login).
 */
export default function Guiche({ fonte, numero, unidade, compacto = false }) {
  const [painel, setPainel] = useState(null);
  const [aviso, setAviso] = useState('');
  const [ocupado, setOcupado] = useState(false);
  const [agora, setAgora] = useState(() => Date.now());
  const executarRef = useRef(null);

  const carregar = useCallback(() => {
    fonte
      .painel()
      .then(setPainel)
      .catch((erro) => setAviso(erro.message));
  }, [fonte]);

  useEffect(() => {
    carregar();
    const intervalo = setInterval(() => {
      carregar();
      setAgora(Date.now());
    }, RECARGA_MS);
    const cancelarFila = assinar(topicos.fila(unidade), carregar);
    const cancelarChamadas = assinar(topicos.chamadas(unidade), carregar);
    return () => {
      clearInterval(intervalo);
      cancelarFila();
      cancelarChamadas();
    };
  }, [carregar, unidade]);

  const guiche = painel?.guiches.find((item) => item.numero === numero);
  const atual = guiche?.senha ?? null;
  const fila = painel?.proximas ?? [];
  const aguardando = painel ? painel.aguardandoNormal + painel.aguardandoPreferencial : 0;

  const permitido = {
    chamar: Boolean(guiche?.ativo) && !atual && aguardando > 0,
    'chamar-de-novo': atual?.estado === 'CHAMADA' && atual.chamadas < atual.maximoDeChamadas,
    iniciar: atual?.estado === 'CHAMADA',
    finalizar: atual?.estado === 'EM_ATENDIMENTO',
    ausente: atual?.estado === 'CHAMADA' && atual.chamadas >= atual.maximoDeChamadas,
  };

  async function executar(acao) {
    if (!guiche || !permitido[acao] || ocupado) return;
    setOcupado(true);
    try {
      const senha = await fonte.agir(guiche, acao);
      setAviso(AVISOS[acao](senha, guiche.numero));
      carregar();
    } catch (erro) {
      setAviso(erro.message);
      carregar();
    } finally {
      setOcupado(false);
    }
  }
  executarRef.current = executar;

  useEffect(() => {
    if (compacto) return undefined;
    function aoTeclar(evento) {
      if (evento.ctrlKey || evento.metaKey || evento.altKey || evento.repeat) return;
      if (['INPUT', 'TEXTAREA', 'SELECT'].includes(document.activeElement?.tagName)) return;
      const acao = ATALHOS[evento.key.toLowerCase()];
      if (acao) {
        evento.preventDefault();
        executarRef.current?.(acao);
      }
    }
    document.addEventListener('keydown', aoTeclar);
    return () => document.removeEventListener('keydown', aoTeclar);
  }, [compacto]);

  const proxima = fila[0];
  const maiorEspera = fila.length ? Math.max(...fila.map((item) => minutosDesde(item.emitidaEm, agora))) : 0;

  return (
    <div className={`guiche__grade ${compacto ? 'guiche__grade--compacta' : ''}`}>
      <section className="guiche__atual" aria-labelledby={`atual-titulo-${numero}`}>
        <h1 id={`atual-titulo-${numero}`} className={compacto ? 'guiche__titulo-compacto' : 'oculto'}>
          Guichê {numero}
        </h1>
        <div className="guiche__cartao">
          {!guiche?.ativo && painel ? (
            <div className="guiche__vazio">
              <p className="guiche__vazio-titulo">Este guichê está desativado.</p>
              <p>Peça para a administração ativá-lo.</p>
            </div>
          ) : atual ? (
            <>
              <p className="guiche__estado">
                {ESTADOS[atual.estado]}
                {atual.estado === 'CHAMADA' && ` · ${atual.chamadas}ª chamada de ${atual.maximoDeChamadas}`}
              </p>
              <p className="guiche__senha numero">{atual.codigo}</p>
              <dl className="guiche__detalhes">
                <div>
                  <dt>Atendimento</dt>
                  <dd>{atual.nivel}</dd>
                </div>
                <div>
                  <dt>Exames</dt>
                  <dd>{atual.servicos.join(', ')}</dd>
                </div>
                <div>
                  <dt>Esperou</dt>
                  <dd>
                    <span className="numero">{minutosDesde(atual.emitidaEm, atual.chamadaEm)}</span> min
                  </dd>
                </div>
              </dl>
            </>
          ) : (
            <div className="guiche__vazio">
              <p className="guiche__vazio-titulo">Nenhuma senha neste guichê.</p>
              <p>Quando estiver pronta, chame a próxima: o sistema escolhe pela regra de prioridade.</p>
            </div>
          )}
        </div>
        <div className="guiche__acoes">
          <button
            className="botao botao--primario guiche__chamar"
            type="button"
            disabled={!permitido.chamar || ocupado}
            onClick={() => executar('chamar')}
          >
            Chamar próxima {!compacto && <kbd>C</kbd>}
          </button>
          <div className="guiche__secundarias">
            <BotaoDeAcao acao="chamar-de-novo" texto="Rechamar" tecla="R" {...{ permitido, ocupado, executar, compacto }} />
            <BotaoDeAcao acao="iniciar" texto="Iniciar atendimento" tecla="I" {...{ permitido, ocupado, executar, compacto }} />
            <BotaoDeAcao acao="finalizar" texto="Finalizar" tecla="F" {...{ permitido, ocupado, executar, compacto }} />
            <BotaoDeAcao acao="ausente" texto="Marcar ausente" tecla="A" {...{ permitido, ocupado, executar, compacto }} />
          </div>
        </div>
        <p className="guiche__aviso" role="status">
          {aviso}
        </p>
      </section>

      {!compacto && (
        <aside className="guiche__fila" aria-labelledby="fila-titulo">
          <h2 id="fila-titulo">Fila agora</h2>
          <dl className="guiche__numeros">
            <div>
              <dt>Normal</dt>
              <dd className="numero">{painel?.aguardandoNormal ?? '—'}</dd>
            </div>
            <div>
              <dt>Preferencial</dt>
              <dd className="numero">{painel?.aguardandoPreferencial ?? '—'}</dd>
            </div>
            <div>
              <dt>Maior espera</dt>
              <dd className="numero">
                {maiorEspera}
                <small> min</small>
              </dd>
            </div>
          </dl>
          <div className="guiche__regra">
            {proxima ? (
              <>
                <p className="rotulo">Próxima na fila</p>
                <p className="guiche__proxima">
                  <span className="numero">{proxima.codigo}</span> · {proxima.nivel}
                </p>
                <p>
                  {painel.modo === 'IMEDIATA'
                    ? proxima.preferencial
                      ? 'Modo imediato: havendo preferencial esperando, ela é a próxima, por lei.'
                      : 'Sem preferencial esperando: segue a fila normal.'
                    : 'Modo guichê preferencial: o guichê preferencial chama a fila P; os comuns intercalam pela regra.'}
                </p>
              </>
            ) : (
              <p>A fila está vazia.</p>
            )}
          </div>
          <h3 className="guiche__subtitulo">Próximas na fila</h3>
          <ol className="guiche__lista">
            {fila.map((item) => (
              <li key={item.codigo}>
                <span className="guiche__item-senha numero">{item.codigo}</span>
                {item.preferencial ? (
                  <span className="guiche__etiqueta">{item.nivel}</span>
                ) : (
                  <span className="guiche__normal">Normal</span>
                )}
                <span className="guiche__item-exames">{item.servicos.join(', ')}</span>
                <span className="guiche__item-espera">
                  <span className="numero">{minutosDesde(item.emitidaEm, agora)}</span> min
                </span>
              </li>
            ))}
          </ol>
          <p className="guiche__nota">A ordem vem do servidor. O guichê só pede “chamar próxima”.</p>
        </aside>
      )}
    </div>
  );
}

function BotaoDeAcao({ acao, texto, tecla, permitido, ocupado, executar, compacto }) {
  return (
    <button
      className="botao botao--secundario"
      type="button"
      disabled={!permitido[acao] || ocupado}
      onClick={() => executar(acao)}
    >
      {texto} {!compacto && <kbd>{tecla}</kbd>}
    </button>
  );
}
