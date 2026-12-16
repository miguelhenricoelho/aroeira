import { useEffect, useState } from 'react';
import { Link, NavLink, Navigate, Outlet, useNavigate } from 'react-router';
import { MarcaDaFolha } from '../folha/Folha.jsx';
import { renovarSessao, sair } from '../services/sessao.js';
import { usarSessao } from './usarSessao.js';
import '../guiche/guiche.css';

/** Cabeçalho e proteção das telas da equipe. Sem sessão válida, volta para a entrada. */
export default function LayoutEquipe({ somenteAdmin = false }) {
  const sessao = usarSessao();
  const navegar = useNavigate();
  const [verificado, setVerificado] = useState(Boolean(sessao));

  useEffect(() => {
    if (sessao) {
      setVerificado(true);
      return;
    }
    renovarSessao().then((renovou) => {
      if (!renovou) navegar('/equipe', { replace: true });
      setVerificado(true);
    });
  }, [sessao, navegar]);

  if (!verificado || !sessao) return <p className="equipe__carregando">Carregando…</p>;
  const admin = sessao.usuario.papel === 'ADMIN';
  if (somenteAdmin && !admin) return <Navigate to="/equipe/guiche" replace />;

  async function sairDaConta() {
    await sair();
    navegar('/equipe', { replace: true });
  }

  return (
    <div className="guiche">
      <header className="guiche__topo">
        <div className="guiche__topo-esquerda">
          <Link className="guiche__marca" to="/">
            <span className="guiche__folha">
              <MarcaDaFolha />
            </span>
            <span>Aroeira</span>
          </Link>
          <nav className="guiche__abas" aria-label="Área da equipe">
            <NavLink to="/equipe/guiche">Guichê</NavLink>
            {admin && <NavLink to="/equipe/admin">Administração</NavLink>}
            <NavLink to="/tv" target="_blank">
              Painel da TV
            </NavLink>
          </nav>
        </div>
        <div className="guiche__pessoa">
          <span>{sessao.usuario.nome}</span>
          <button className="botao botao--secundario guiche__sair" type="button" onClick={sairDaConta}>
            Sair
          </button>
        </div>
      </header>
      <Outlet />
    </div>
  );
}
