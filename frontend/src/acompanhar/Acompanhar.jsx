import { useCallback, useEffect, useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router';
import Folha from '../folha/Folha.jsx';
import Icone from '../icones/Icone.jsx';
import { usarTitulo } from '../publico/usarTitulo.js';
import { publico } from '../services/api.js';
import { assinar, ouvirConexao, topicos } from '../services/tempo-real.js';
import { linkWhatsApp, mensagens } from '../whatsapp/whatsapp.js';
import { PERTO, horaCurta, telaDaSenha } from './estadoDaSenha.js';
import './acompanhar.css';

const RECARGA_MS = 30_000;

/** /s/:token — a página que o QR abre. Atualiza pelo WebSocket e, por garantia, a cada 30 segundos. */
export default function Acompanhar() {
  const { token } = useParams();
  const [senha, setSenha] = useState(null);
  const [erro, setErro] = useState(null);
  const [conectado, setConectado] = useState(true);
  const estadoAnterior = useRef(null);

  const carregar = useCallback(() => {
    publico
      .senha(token)
      .then((dados) => {
        setSenha(dados);
        setErro(null);
      })
      .catch(setErro);
  }, [token]);

  useEffect(() => {
    carregar();
    const intervalo = setInterval(carregar, RECARGA_MS);
    const cancelarSenha = assinar(topicos.senha(token), carregar);
    const cancelarConexao = ouvirConexao(setConectado);
    return () => {
      clearInterval(intervalo);
      cancelarSenha();
      cancelarConexao();
    };
  }, [token, carregar]);

  // Quando a unidade é conhecida, escuta a fila dela para a posição andar em tempo real.
  const unidade = senha?.unidade;
  useEffect(() => {
    if (!unidade) return undefined;
    return assinar(topicos.fila(unidade), carregar);
  }, [unidade, carregar]);

  // Vibra quando faltar pouco e quando chamar (o navegador ignora se não houver suporte).
  useEffect(() => {
    if (!senha) return;
    const marco = senha.estado === 'CHAMADA' ? `chamada-${senha.chamadas}` : senha.pessoasAFrente <= PERTO ? 'perto' : 'fila';
    if (estadoAnterior.current && estadoAnterior.current !== marco && marco !== 'fila') {
      navigator.vibrate?.(marco === 'perto' ? [200] : [300, 120, 300]);
    }
    estadoAnterior.current = marco;
  }, [senha]);

  usarTitulo(senha ? `${senha.codigo} · Acompanhar senha · Aroeira` : 'Acompanhar senha · Aroeira');

  if (erro && !senha) {
    return (
      <main className="acompanhar__principal container">
        <section className="entrada" aria-labelledby="erro-titulo">
          <h1 id="erro-titulo">Não encontramos esta senha.</h1>
          <p>{erro.message}</p>
          <Link className="botao botao--primario" to="/acompanhar">
            Digitar o código do ticket
          </Link>
        </section>
      </main>
    );
  }

  if (!senha) {
    return (
      <main className="acompanhar__principal container" aria-busy="true">
        <p className="acompanhar__carregando">Carregando a sua senha…</p>
      </main>
    );
  }

  return <TelaDaSenha senha={senha} conectado={conectado} aoMudar={carregar} />;
}

function TelaDaSenha({ senha, conectado, aoMudar }) {
  const tela = telaDaSenha(senha);
  const [confirmando, setConfirmando] = useState(false);
  const [cancelando, setCancelando] = useState(false);
  const [falha, setFalha] = useState(null);
  const ehNormal = senha.codigo.startsWith('N');

  async function cancelar() {
    setCancelando(true);
    setFalha(null);
    try {
      await publico.cancelar(senha.token);
      aoMudar();
    } catch (erro) {
      setFalha(erro.message);
    } finally {
      setCancelando(false);
      setConfirmando(false);
    }
  }

  return (
    <main className="acompanhar__principal container">
      <article className={`senha senha--${tela.variante}`}>
        <header className="senha__cabeca">
          <p className="rotulo">Sua senha de hoje</p>
          <p className="senha__codigo numero">{senha.codigo}</p>
          <p className="senha__detalhe">
            {senha.servicos.join(', ')} · emitida às <span className="numero">{horaCurta(senha.emitidaEm)}</span>
          </p>
        </header>
        <div className="senha__estado" aria-live="polite">
          <h1 className="senha__titulo">{tela.titulo}</h1>
          <div className="senha__folha">
            <Folha aFrente={tela.aFrente} vez={Boolean(tela.vez)} />
          </div>
          <div className="senha__texto">
            {tela.estimativa && <p className="senha__estimativa">{tela.estimativa}</p>}
            <p>{tela.apoio}</p>
          </div>
        </div>
        {ehNormal && tela.variante === 'fila' && (
          <p className="senha__lei">
            A fila preferencial é chamada antes, por lei. Por isso a sua posição pode subir um pouco.
          </p>
        )}
        {!conectado && (
          <p className="senha__conexao" role="status">
            Reconectando… os números podem demorar alguns segundos para atualizar.
          </p>
        )}
      </article>

      <section className="ajuda" aria-labelledby="ajuda-titulo">
        <h2 id="ajuda-titulo">Dúvidas sobre a sua vez</h2>
        <details>
          <summary>Posso sair e voltar?</summary>
          <p>Pode, desde que volte antes da sua vez. A senha é chamada até 3 vezes antes de ficar ausente.</p>
        </details>
        <details>
          <summary>Por que a minha posição subiu?</summary>
          <p>
            A fila preferencial é chamada antes da normal, por lei. Quando chega alguém com prioridade, a sua posição
            pode subir um pouco.
          </p>
        </details>
        <a
          className="botao botao--secundario"
          data-zap
          target="_blank"
          rel="noopener"
          href={linkWhatsApp(mensagens.senha(senha.codigo))}
        >
          <Icone nome="conversa" />
          Tirar dúvida sobre minha senha
        </a>
        {senha.estado === 'EMITIDA' && (
          <div className="ajuda__cancelar">
            {confirmando ? (
              <>
                <p>Cancelar libera o seu lugar na fila. Para voltar, será preciso tirar outra senha.</p>
                <div className="ajuda__cancelar-acoes">
                  <button className="botao botao--primario" type="button" disabled={cancelando} onClick={cancelar}>
                    {cancelando ? 'Cancelando…' : 'Sim, cancelar a senha'}
                  </button>
                  <button className="botao botao--secundario" type="button" onClick={() => setConfirmando(false)}>
                    Continuar na fila
                  </button>
                </div>
              </>
            ) : (
              <button className="ajuda__link" type="button" onClick={() => setConfirmando(true)}>
                Não vou mais esperar
              </button>
            )}
            {falha && <p role="alert">{falha}</p>}
          </div>
        )}
      </section>
    </main>
  );
}

/** /acompanhar — para quem não tem o QR: digita a senha e o código impressos no ticket. */
export function EntradaDoAcompanhamento() {
  usarTitulo('Acompanhar minha senha · Aroeira');
  const navegar = useNavigate();
  const [valores, setValores] = useState({ senha: '', codigo: '' });
  const [invalidos, setInvalidos] = useState({});
  const [erro, setErro] = useState(null);
  const [enviando, setEnviando] = useState(false);
  const campos = { senha: useRef(null), codigo: useRef(null) };

  const regras = { senha: /^[NP]\d{3}$/, codigo: /^[A-Z0-9]{4}$/ };

  function validar(nome, valor = valores[nome]) {
    const valido = regras[nome].test(valor.trim());
    setInvalidos((atuais) => ({ ...atuais, [nome]: !valido }));
    return valido;
  }

  async function enviar(evento) {
    evento.preventDefault();
    const resultado = { senha: validar('senha'), codigo: validar('codigo') };
    const primeiroErrado = Object.keys(resultado).find((nome) => !resultado[nome]);
    if (primeiroErrado) {
      campos[primeiroErrado].current?.focus();
      return;
    }
    setEnviando(true);
    setErro(null);
    try {
      const { token } = await publico.porCodigo('aroeira', valores.codigo.trim());
      const encontrada = await publico.senha(token);
      if (encontrada.codigo !== valores.senha.trim()) {
        setErro('A senha e o código não combinam. Confira o que está impresso no ticket.');
        return;
      }
      navegar(`/s/${token}`);
    } catch (falha) {
      setErro(falha.message);
    } finally {
      setEnviando(false);
    }
  }

  function campo(nome, rotulo, exemplo, mensagem) {
    return (
      <div className="campo">
        <label htmlFor={`campo-${nome}`}>{rotulo}</label>
        <input
          ref={campos[nome]}
          id={`campo-${nome}`}
          name={nome}
          autoComplete="off"
          autoCapitalize="characters"
          spellCheck="false"
          maxLength={4}
          placeholder={exemplo}
          value={valores[nome]}
          aria-invalid={Boolean(invalidos[nome])}
          aria-describedby={`erro-${nome}`}
          onChange={(evento) => setValores((atuais) => ({ ...atuais, [nome]: evento.target.value.toUpperCase() }))}
          onBlur={() => valores[nome] && validar(nome)}
        />
        <p className={`campo__erro ${invalidos[nome] ? 'campo__erro--visivel' : ''}`} id={`erro-${nome}`}>
          {mensagem}
        </p>
      </div>
    );
  }

  return (
    <main className="acompanhar__principal container">
      <section className="entrada" aria-labelledby="entrada-titulo">
        <h1 id="entrada-titulo">Acompanhar minha senha</h1>
        <p>Aponte a câmera do celular para o QR do ticket. Se preferir, digite a senha e o código impressos nele.</p>
        <form className="entrada__form" noValidate onSubmit={enviar}>
          {campo('senha', 'Senha', 'N041', 'A senha tem uma letra e três números, como N041.')}
          {campo('codigo', 'Código do ticket', 'K7MP', 'O código tem 4 letras ou números, como K7MP.')}
          <button className="botao botao--primario" type="submit" disabled={enviando}>
            {enviando ? 'Procurando…' : 'Acompanhar'}
          </button>
          <p className="entrada__erro" role="alert">
            {erro}
          </p>
        </form>
        <p className="entrada__nota">A página não pede nome nem documento. A senha vale só para hoje.</p>
      </section>
    </main>
  );
}
