import { useCallback, useEffect, useRef, useState } from 'react';
import Ferramenta from '../ferramenta/Ferramenta.jsx';
import Folha, { MarcaDaFolha } from '../folha/Folha.jsx';
import { textoDaFaixa } from '../horario/horario.js';
import { usarSituacao } from '../horario/usarSituacao.js';
import Icone from '../icones/Icone.jsx';
import { usarTitulo } from '../publico/usarTitulo.js';
import QrCode from '../qr/QrCode.jsx';
import { publico } from '../services/api.js';
import './totem.css';

const SEGUNDOS_PARA_VOLTAR = 20;

export const ATENDIMENTOS = [
  { nivel: 'NORMAL', nome: 'Normal', apoio: 'Para quem não tem prioridade.' },
  {
    nivel: 'PREFERENCIAL',
    nome: 'Preferencial',
    apoio:
      '60 anos ou mais, gestantes, lactantes, pessoas com criança de colo, com deficiência, com TEA, com mobilidade reduzida ou com obesidade.',
  },
  { nivel: 'ESPECIAL', nome: '80 anos ou mais', apoio: 'Prioridade especial, antes dos demais idosos.' },
  { nivel: 'DOADOR', nome: 'Doador de sangue', apoio: 'Com comprovante de doação de até 120 dias.' },
];

function Passos({ atual }) {
  return (
    <ol className="totem__passos" aria-label="Etapas">
      {['Exame', 'Atendimento', 'Senha'].map((nome, indice) => (
        <li key={nome} aria-current={indice === atual ? 'step' : undefined} className={indice < atual ? 'feito' : ''}>
          <span className="numero">{indice + 1}</span>
          {nome}
        </li>
      ))}
    </ol>
  );
}

function Relogio() {
  const [agora, setAgora] = useState(() => new Date());
  useEffect(() => {
    const intervalo = setInterval(() => setAgora(new Date()), 15_000);
    return () => clearInterval(intervalo);
  }, []);
  return (
    <p className="totem__hora numero">
      {new Intl.DateTimeFormat('pt-BR', { timeZone: 'America/Fortaleza', hour: '2-digit', minute: '2-digit' }).format(agora)}
    </p>
  );
}

/** O totem da recepção. Também roda dentro da demonstração, com a unidade "demo". */
export default function Totem({ unidade = 'aroeira', embutido = false }) {
  usarTitulo(embutido ? null : 'Totem · Aroeira');
  const { situacao } = usarSituacao(unidade);
  const [exames, setExames] = useState([]);
  const [etapa, setEtapa] = useState('exames');
  const [escolhidos, setEscolhidos] = useState(() => new Set());
  const [senha, setSenha] = useState(null);
  const [erro, setErro] = useState(null);
  const [emitindo, setEmitindo] = useState(false);
  const dialogo = useRef(null);
  const palco = useRef(null);

  useEffect(() => {
    publico.servicos(unidade).then(setExames).catch(setErro);
  }, [unidade]);

  const reiniciar = useCallback(() => {
    setEscolhidos(new Set());
    setSenha(null);
    setErro(null);
    setEtapa('exames');
  }, []);

  useEffect(() => {
    palco.current?.querySelector('h1')?.focus();
  }, [etapa]);

  function alternar(codigo) {
    setEscolhidos((atuais) => {
      const novos = new Set(atuais);
      if (novos.has(codigo)) novos.delete(codigo);
      else novos.add(codigo);
      return novos;
    });
  }

  async function emitir(nivel) {
    dialogo.current?.close();
    setEmitindo(true);
    setErro(null);
    try {
      const emitida = await publico.emitir(unidade, nivel, [...escolhidos]);
      setSenha(emitida);
      setEtapa('senha');
    } catch (falha) {
      setErro(falha.message);
    } finally {
      setEmitindo(false);
    }
  }

  const fechado = situacao?.estado === 'FECHADO';

  return (
    <div className={`totem ${embutido ? 'totem--embutido' : ''}`}>
      <header className="totem__topo">
        <div className="totem__marca">
          <span className="totem__folha">
            <MarcaDaFolha />
          </span>
          <span className="totem__nome">
            Aroeira<span>Diagnósticos</span>
          </span>
        </div>
        <Relogio />
      </header>

      <main className="totem__palco" ref={palco} aria-live="polite">
        {fechado && etapa !== 'senha' ? (
          <section className="totem__fechado">
            <div className="totem__ticket-folha">
              <Folha aFrente={0} />
            </div>
            <h1 className="totem__titulo" tabIndex={-1}>
              Atendimento encerrado por agora.
            </h1>
            <p className="totem__apoio">
              De segunda a sexta, das 6h às 17h; aos sábados, das 6h às 11h.
            </p>
          </section>
        ) : etapa === 'exames' ? (
          <>
            <Passos atual={0} />
            <h1 className="totem__titulo" tabIndex={-1}>
              Qual exame você vai fazer hoje?
            </h1>
            <p className="totem__apoio">Pode tocar em mais de um.</p>
            <div className="totem__exames">
              {exames.map((exame) => (
                <button
                  key={exame.codigo}
                  type="button"
                  className="totem__exame"
                  aria-pressed={escolhidos.has(exame.codigo)}
                  onClick={() => alternar(exame.codigo)}
                >
                  <span className="totem__exame-nome">{exame.nome}</span>
                  <span className="totem__marcador">
                    <Icone nome="certo" />
                  </span>
                </button>
              ))}
            </div>
            <div className="totem__rodape">
              <button
                type="button"
                className="botao botao--primario totem__continuar"
                disabled={escolhidos.size === 0}
                onClick={() => setEtapa('atendimento')}
              >
                Continuar <Icone nome="seta" />
              </button>
            </div>
          </>
        ) : etapa === 'atendimento' ? (
          <>
            <Passos atual={1} />
            <h1 className="totem__titulo" tabIndex={-1}>
              Como você vai ser atendido?
            </h1>
            <div className="totem__atendimentos">
              {ATENDIMENTOS.map((opcao) => (
                <button
                  key={opcao.nivel}
                  type="button"
                  className="totem__atendimento"
                  disabled={emitindo}
                  onClick={() => emitir(opcao.nivel)}
                >
                  <span className="totem__atendimento-nome">{opcao.nome}</span>
                  <span className="totem__atendimento-apoio">{opcao.apoio}</span>
                </button>
              ))}
            </div>
            <button type="button" className="totem__duvida" onClick={() => dialogo.current?.showModal()}>
              Não sei se tenho prioridade
            </button>
            <p className="totem__erro" role="alert">
              {erro}
            </p>
            <div className="totem__rodape">
              <button type="button" className="botao botao--secundario totem__voltar" onClick={() => setEtapa('exames')}>
                <Icone nome="voltar" /> Voltar
              </button>
            </div>
          </>
        ) : (
          <Ticket senha={senha} aoConcluir={reiniciar} imprimir={!embutido} />
        )}
      </main>

      <dialog className="totem__dialogo" ref={dialogo} aria-labelledby="dialogo-titulo">
        <div className="totem__dialogo-topo">
          <h2 id="dialogo-titulo">Tenho direito à fila preferencial?</h2>
          <button className="botao botao--secundario" type="button" onClick={() => dialogo.current?.close()}>
            Fechar
          </button>
        </div>
        <Ferramenta key={etapa} contexto="totem" aoEscolher={emitir} />
      </dialog>

      {situacao && etapa !== 'senha' && !fechado && (
        <p className="totem__agora">
          {situacao.aguardandoNormal + situacao.aguardandoPreferencial} pessoas na fila agora · espera normal{' '}
          {textoDaFaixa(situacao.esperaNormal)}
        </p>
      )}
    </div>
  );
}

function Ticket({ senha, aoConcluir, imprimir }) {
  const [restante, setRestante] = useState(SEGUNDOS_PARA_VOLTAR);
  const endereco = `${window.location.origin}/s/${senha.token}`;
  const aFrente = senha.pessoasAFrente;

  useEffect(() => {
    // No totem, o Chrome em modo quiosque manda direto para a impressora térmica.
    if (imprimir) window.print();
  }, [imprimir]);

  useEffect(() => {
    if (restante <= 0) {
      aoConcluir();
      return undefined;
    }
    const espera = setTimeout(() => setRestante((atual) => atual - 1), 1000);
    return () => clearTimeout(espera);
  }, [restante, aoConcluir]);

  const falta =
    aFrente === 0
      ? 'Você é a próxima pessoa.'
      : `${aFrente === 1 ? 'Falta 1 pessoa' : `Faltam ${aFrente} pessoas`} antes de você.`;

  return (
    <>
      <Passos atual={2} />
      <section className="totem__ticket" aria-labelledby="senha-titulo">
        <div className="totem__ticket-topo">
          <p className="rotulo">Sua senha</p>
          <h1 id="senha-titulo" className="totem__codigo numero" tabIndex={-1}>
            {senha.codigo}
          </h1>
          <p className="totem__detalhe">
            {senha.nivel} · {senha.servicos.join(', ')}
          </p>
        </div>
        <div className="totem__falta">
          <div className="totem__ticket-folha">
            <Folha aFrente={aFrente} />
          </div>
          <p>
            <strong>{falta}</strong>
            {aFrente > 0 && ` Estimativa: ${textoDaFaixa(senha.estimativa).replace('–', ' a ')}.`}
          </p>
        </div>
        <div className="totem__qr">
          <div className="totem__qr-imagem">
            <QrCode endereco={endereco} />
          </div>
          <div>
            <p className="totem__qr-titulo">Acompanhe pelo celular</p>
            <p>Aponte a câmera para o QR. Sem aplicativo e sem cadastro.</p>
            <p className="totem__qr-codigo">
              Código do ticket: <span className="numero">{senha.codigoCurto}</span>
            </p>
          </div>
        </div>
        {imprimir && (
          <p className="totem__impressao">
            <Icone nome="imprimir" /> Imprimindo o ticket com o QR e o código.
          </p>
        )}
      </section>
      <div className="totem__rodape">
        <button type="button" className="botao botao--primario totem__continuar" onClick={aoConcluir}>
          Concluir
        </button>
        <p className="totem__volta">Esta tela volta ao início em {restante} segundos.</p>
      </div>

      <div className="ticket-impresso" aria-hidden="true">
        <p className="ticket-impresso__marca">Clínica Aroeira Diagnósticos</p>
        <p className="ticket-impresso__codigo">{senha.codigo}</p>
        <p>{senha.nivel}</p>
        <p>{senha.servicos.join(', ')}</p>
        <div className="ticket-impresso__qr">
          <QrCode endereco={endereco} />
        </div>
        <p>Código do ticket: {senha.codigoCurto}</p>
        <p>Acompanhe em {window.location.host}/acompanhar</p>
        <p>Vale só para hoje.</p>
      </div>
    </>
  );
}
