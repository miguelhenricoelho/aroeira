import { useEffect, useRef, useState } from 'react';
import { Navigate } from 'react-router';
import { MarcaDaFolha } from '../folha/Folha.jsx';
import Icone from '../icones/Icone.jsx';
import { usarTitulo } from '../publico/usarTitulo.js';
import { api } from '../services/api.js';
import { guardarSessao, renovarSessao } from '../services/sessao.js';
import { usarSessao } from './usarSessao.js';
import './entrada.css';

/**
 * Entrada da equipe em duas etapas: a senha da área (abre o formulário neste aparelho por 12 horas)
 * e o login pessoal. Os tokens ficam em cookie HttpOnly e na memória, nunca no localStorage.
 */
export default function Entrada() {
  usarTitulo('Área da equipe · Aroeira');
  const sessao = usarSessao();
  const [etapa, setEtapa] = useState('verificando');

  useEffect(() => {
    let ativo = true;
    renovarSessao().then(async (renovou) => {
      if (!ativo || renovou) return;
      const { liberada } = await api.get('/auth/area').catch(() => ({ liberada: false }));
      if (ativo) setEtapa(liberada ? 'login' : 'area');
    });
    return () => {
      ativo = false;
    };
  }, []);

  if (sessao) return <Navigate to="/equipe/guiche" replace />;

  return (
    <div className="entrada-equipe">
      <main className="entrada-equipe__cartao">
        <div className="entrada-equipe__marca">
          <span className="entrada-equipe__folha">
            <MarcaDaFolha />
          </span>
          <span>Aroeira · Área da equipe</span>
        </div>
        {etapa === 'verificando' && <p aria-busy="true">Verificando…</p>}
        {etapa === 'area' && <EtapaArea aoLiberar={() => setEtapa('login')} />}
        {etapa === 'login' && <EtapaLogin />}
      </main>
    </div>
  );
}

function EtapaArea({ aoLiberar }) {
  const [senha, setSenha] = useState('');
  const [erro, setErro] = useState('');
  const [enviando, setEnviando] = useState(false);
  const campo = useRef(null);

  useEffect(() => campo.current?.focus(), []);

  async function enviar(evento) {
    evento.preventDefault();
    if (!senha) {
      setErro('Digite a senha da área.');
      return;
    }
    setEnviando(true);
    setErro('');
    try {
      await api.post('/auth/area', { unidade: 'aroeira', senha });
      aoLiberar();
    } catch (falha) {
      setErro(falha.message);
      setSenha('');
      campo.current?.focus();
    } finally {
      setEnviando(false);
    }
  }

  return (
    <form className="entrada-equipe__form" onSubmit={enviar} noValidate>
      <p className="rotulo">Etapa 1 de 2</p>
      <h1>
        <Icone nome="cadeado" /> Senha da área
      </h1>
      <p>A senha da recepção, combinada com a administração. Ela vale neste aparelho por 12 horas.</p>
      <label htmlFor="senha-area">Senha da área</label>
      <input
        ref={campo}
        id="senha-area"
        type="password"
        autoComplete="off"
        value={senha}
        onChange={(evento) => setSenha(evento.target.value)}
        aria-describedby="erro-area"
        aria-invalid={Boolean(erro)}
      />
      <p className="entrada-equipe__erro" id="erro-area" role="alert">
        {erro}
      </p>
      <button className="botao botao--primario" type="submit" disabled={enviando}>
        {enviando ? 'Conferindo…' : 'Continuar'}
      </button>
    </form>
  );
}

function EtapaLogin() {
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [erro, setErro] = useState('');
  const [enviando, setEnviando] = useState(false);
  const campo = useRef(null);

  useEffect(() => campo.current?.focus(), []);

  async function enviar(evento) {
    evento.preventDefault();
    if (!email || !senha) {
      setErro('Preencha o e-mail e a senha.');
      return;
    }
    setEnviando(true);
    setErro('');
    try {
      guardarSessao(await api.post('/auth/entrar', { email, senha }));
    } catch (falha) {
      setErro(falha.message);
      setSenha('');
    } finally {
      setEnviando(false);
    }
  }

  return (
    <form className="entrada-equipe__form" onSubmit={enviar} noValidate>
      <p className="rotulo">Etapa 2 de 2</p>
      <h1>Entrar</h1>
      <label htmlFor="email">E-mail</label>
      <input
        ref={campo}
        id="email"
        type="email"
        autoComplete="username"
        value={email}
        onChange={(evento) => setEmail(evento.target.value)}
      />
      <label htmlFor="senha">Senha</label>
      <input
        id="senha"
        type="password"
        autoComplete="current-password"
        value={senha}
        onChange={(evento) => setSenha(evento.target.value)}
        aria-describedby="erro-login"
        aria-invalid={Boolean(erro)}
      />
      <p className="entrada-equipe__erro" id="erro-login" role="alert">
        {erro}
      </p>
      <button className="botao botao--primario" type="submit" disabled={enviando}>
        {enviando ? 'Entrando…' : 'Entrar'}
      </button>
    </form>
  );
}
