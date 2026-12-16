import { useCallback, useEffect, useState } from 'react';
import { usarTitulo } from '../publico/usarTitulo.js';
import { api } from '../services/api.js';
import Icone from '../icones/Icone.jsx';
import './admin.css';

const autenticado = { autenticado: true };

function hojeEmFortaleza(diasAtras = 0) {
  const data = new Date(Date.now() - diasAtras * 86_400_000);
  return new Intl.DateTimeFormat('en-CA', { timeZone: 'America/Fortaleza' }).format(data);
}

/** Painel administrativo: regra de prioridade, relatórios, guichês, equipe e senha da área. */
export default function Admin() {
  usarTitulo('Administração · Aroeira');
  return (
    <main className="admin">
      <h1 className="admin__titulo">Administração</h1>
      <div className="admin__grade">
        <Relatorios />
        <Regra />
        <Guiches />
        <Equipe />
        <SenhaDaArea />
        <CancelarSenha />
      </div>
    </main>
  );
}

function Bloco({ titulo, id, children, largo = false }) {
  return (
    <section className={`admin__bloco ${largo ? 'admin__bloco--largo' : ''}`} aria-labelledby={id}>
      <h2 id={id}>{titulo}</h2>
      {children}
    </section>
  );
}

function Mensagem({ texto, erro }) {
  return (
    <p className={`admin__mensagem ${erro ? 'admin__mensagem--erro' : ''}`} role={erro ? 'alert' : 'status'}>
      {texto}
    </p>
  );
}

function Relatorios() {
  const [periodo, setPeriodo] = useState({ de: hojeEmFortaleza(6), ate: hojeEmFortaleza() });
  const [relatorio, setRelatorio] = useState(null);
  const [erro, setErro] = useState('');

  const carregar = useCallback(() => {
    setErro('');
    api
      .get(`/admin/relatorios?de=${periodo.de}&ate=${periodo.ate}`, autenticado)
      .then(setRelatorio)
      .catch((falha) => setErro(falha.message));
  }, [periodo]);

  useEffect(carregar, [carregar]);

  async function baixarCsv() {
    try {
      const texto = await api.get(`/admin/relatorios/csv?de=${periodo.de}&ate=${periodo.ate}`, autenticado);
      const endereco = URL.createObjectURL(new Blob([texto], { type: 'text/csv;charset=utf-8' }));
      const link = document.createElement('a');
      link.href = endereco;
      link.download = `aroeira-senhas-${periodo.de}-a-${periodo.ate}.csv`;
      link.click();
      URL.revokeObjectURL(endereco);
    } catch (falha) {
      setErro(falha.message);
    }
  }

  const maiorHora = Math.max(1, ...(relatorio?.porHora ?? []).map((item) => item.emitidas));

  return (
    <Bloco titulo="Relatórios" id="relatorios" largo>
      <form className="admin__periodo" onSubmit={(evento) => evento.preventDefault()}>
        <label>
          De
          <input
            type="date"
            value={periodo.de}
            max={periodo.ate}
            onChange={(evento) => setPeriodo((atual) => ({ ...atual, de: evento.target.value }))}
          />
        </label>
        <label>
          Até
          <input
            type="date"
            value={periodo.ate}
            min={periodo.de}
            onChange={(evento) => setPeriodo((atual) => ({ ...atual, ate: evento.target.value }))}
          />
        </label>
        <button className="botao botao--secundario" type="button" onClick={baixarCsv}>
          <Icone nome="baixar" /> Baixar CSV
        </button>
      </form>
      <Mensagem texto={erro} erro />
      {relatorio && (
        <>
          <dl className="admin__numeros">
            <div>
              <dt>Senhas emitidas</dt>
              <dd className="numero">{relatorio.emitidas}</dd>
            </div>
            <div>
              <dt>Atendidas</dt>
              <dd className="numero">{relatorio.finalizadas}</dd>
            </div>
            <div>
              <dt>Ausentes</dt>
              <dd className="numero">{relatorio.ausentes}</dd>
            </div>
            <div>
              <dt>Espera média</dt>
              <dd className="numero">
                {relatorio.esperaMediaMinutos.toLocaleString('pt-BR')} <small>min</small>
              </dd>
            </div>
            <div>
              <dt>Atendimento médio</dt>
              <dd className="numero">
                {relatorio.atendimentoMedioMinutos.toLocaleString('pt-BR')} <small>min</small>
              </dd>
            </div>
          </dl>
          <div className="admin__graficos">
            <figure className="admin__grafico">
              <figcaption>Senhas por hora de chegada</figcaption>
              {relatorio.porHora.length === 0 ? (
                <p className="admin__vazio">Nenhuma senha no período.</p>
              ) : (
                <ul className="admin__barras">
                  {relatorio.porHora.map((item) => (
                    <li key={item.hora}>
                      <span className="admin__barra-rotulo numero">{item.hora}h</span>
                      <span className="admin__barra">
                        <span style={{ '--tamanho': item.emitidas / maiorHora }} />
                      </span>
                      <span className="numero">{item.emitidas}</span>
                    </li>
                  ))}
                </ul>
              )}
            </figure>
            <figure className="admin__grafico">
              <figcaption>Espera média por tipo de atendimento</figcaption>
              <table className="admin__tabela">
                <thead>
                  <tr>
                    <th scope="col">Tipo</th>
                    <th scope="col">Senhas</th>
                    <th scope="col">Espera média</th>
                  </tr>
                </thead>
                <tbody>
                  {relatorio.porNivel.map((item) => (
                    <tr key={item.nivel}>
                      <td>{item.nivel}</td>
                      <td className="numero">{item.emitidas}</td>
                      <td className="numero">{item.esperaMediaMinutos.toLocaleString('pt-BR')} min</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </figure>
          </div>
        </>
      )}
    </Bloco>
  );
}

function Regra() {
  const [regra, setRegra] = useState(null);
  const [mensagem, setMensagem] = useState({ texto: '', erro: false });

  useEffect(() => {
    api.get('/admin/regra', autenticado).then(setRegra).catch((falha) => setMensagem({ texto: falha.message, erro: true }));
  }, []);

  async function salvar(evento) {
    evento.preventDefault();
    try {
      setRegra(await api.put('/admin/regra', regra, autenticado));
      setMensagem({ texto: 'Regra salva. Vale a partir da próxima chamada.', erro: false });
    } catch (falha) {
      setMensagem({ texto: falha.message, erro: true });
    }
  }

  if (!regra) return <Bloco titulo="Regra de prioridade" id="regra"><Mensagem {...mensagem} /></Bloco>;
  const mudar = (campo) => (evento) =>
    setRegra((atual) => ({ ...atual, [campo]: evento.target.type === 'number' ? Number(evento.target.value) : evento.target.value }));

  return (
    <Bloco titulo="Regra de prioridade" id="regra">
      <form className="admin__form" onSubmit={salvar}>
        <fieldset>
          <legend>Modo</legend>
          <label className="admin__opcao">
            <input type="radio" name="modo" value="IMEDIATA" checked={regra.modo === 'IMEDIATA'} onChange={mudar('modo')} />
            <span>
              <strong>Imediata.</strong> Qualquer guichê chama a fila preferencial antes da normal.
            </span>
          </label>
          <label className="admin__opcao">
            <input
              type="radio"
              name="modo"
              value="GUICHE_PREFERENCIAL"
              checked={regra.modo === 'GUICHE_PREFERENCIAL'}
              onChange={mudar('modo')}
            />
            <span>
              <strong>Guichê preferencial.</strong> O guichê marcado chama a fila preferencial primeiro; os outros
              intercalam.
            </span>
          </label>
        </fieldset>
        {regra.modo === 'GUICHE_PREFERENCIAL' && (
          <div className="admin__linha">
            <label>
              Guichês comuns chamam 1 preferencial a cada
              <input type="number" min="1" max="20" value={regra.intercalarACada} onChange={mudar('intercalarACada')} />
              normais
            </label>
            <label>
              quando a fila preferencial passa de
              <input
                type="number"
                min="0"
                max="50"
                value={regra.limiteFilaPreferencial}
                onChange={mudar('limiteFilaPreferencial')}
              />
              pessoas
            </label>
          </div>
        )}
        <label>
          Tempo padrão de atendimento (usado até haver dados do dia)
          <input
            type="number"
            min="1"
            max="120"
            value={regra.minutosPadraoAtendimento}
            onChange={mudar('minutosPadraoAtendimento')}
          />
          minutos
        </label>
        <button className="botao botao--primario" type="submit">
          Salvar regra
        </button>
        <Mensagem {...mensagem} />
      </form>
    </Bloco>
  );
}

function Guiches() {
  const [guiches, setGuiches] = useState([]);
  const [numero, setNumero] = useState('');
  const [mensagem, setMensagem] = useState({ texto: '', erro: false });

  const carregar = useCallback(() => {
    api.get('/admin/guiches', autenticado).then(setGuiches).catch((falha) => setMensagem({ texto: falha.message, erro: true }));
  }, []);
  useEffect(carregar, [carregar]);

  async function alterar(guiche, mudanca) {
    try {
      await api.put(`/admin/guiches/${guiche.id}`, { ativo: guiche.ativo, preferencial: guiche.preferencial, ...mudanca }, autenticado);
      carregar();
    } catch (falha) {
      setMensagem({ texto: falha.message, erro: true });
    }
  }

  async function criar(evento) {
    evento.preventDefault();
    try {
      await api.post('/admin/guiches', { numero: Number(numero), preferencial: false }, autenticado);
      setNumero('');
      setMensagem({ texto: 'Guichê criado.', erro: false });
      carregar();
    } catch (falha) {
      setMensagem({ texto: falha.message, erro: true });
    }
  }

  return (
    <Bloco titulo="Guichês" id="guiches">
      <ul className="admin__lista">
        {guiches.map((guiche) => (
          <li key={guiche.id}>
            <span className="admin__lista-nome">Guichê {guiche.numero}</span>
            <label className="admin__chave">
              <input type="checkbox" checked={guiche.ativo} onChange={(evento) => alterar(guiche, { ativo: evento.target.checked })} />
              Ativo
            </label>
            <label className="admin__chave">
              <input
                type="checkbox"
                checked={guiche.preferencial}
                onChange={(evento) => alterar(guiche, { preferencial: evento.target.checked })}
              />
              Preferencial
            </label>
          </li>
        ))}
      </ul>
      <form className="admin__linha" onSubmit={criar}>
        <label>
          Número do novo guichê
          <input type="number" min="1" max="99" value={numero} required onChange={(evento) => setNumero(evento.target.value)} />
        </label>
        <button className="botao botao--secundario" type="submit">
          Criar guichê
        </button>
      </form>
      <Mensagem {...mensagem} />
    </Bloco>
  );
}

function Equipe() {
  const [pessoas, setPessoas] = useState([]);
  const [nova, setNova] = useState({ nome: '', email: '', senha: '', papel: 'ATENDENTE' });
  const [mensagem, setMensagem] = useState({ texto: '', erro: false });

  const carregar = useCallback(() => {
    api.get('/admin/usuarios', autenticado).then(setPessoas).catch((falha) => setMensagem({ texto: falha.message, erro: true }));
  }, []);
  useEffect(carregar, [carregar]);

  async function alterar(pessoa, mudanca) {
    try {
      await api.put(`/admin/usuarios/${pessoa.id}`, { papel: pessoa.papel, ativo: pessoa.ativo, ...mudanca }, autenticado);
      carregar();
    } catch (falha) {
      setMensagem({ texto: falha.message, erro: true });
    }
  }

  async function criar(evento) {
    evento.preventDefault();
    try {
      await api.post('/admin/usuarios', nova, autenticado);
      setNova({ nome: '', email: '', senha: '', papel: 'ATENDENTE' });
      setMensagem({ texto: 'Pessoa adicionada.', erro: false });
      carregar();
    } catch (falha) {
      setMensagem({ texto: falha.campos?.length ? falha.campos.join(' · ') : falha.message, erro: true });
    }
  }

  const mudar = (campo) => (evento) => setNova((atual) => ({ ...atual, [campo]: evento.target.value }));

  return (
    <Bloco titulo="Equipe" id="equipe">
      <ul className="admin__lista">
        {pessoas.map((pessoa) => (
          <li key={pessoa.id}>
            <span className="admin__lista-nome">
              {pessoa.nome}
              <small>{pessoa.email}</small>
            </span>
            <select
              aria-label={`Papel de ${pessoa.nome}`}
              value={pessoa.papel}
              onChange={(evento) => alterar(pessoa, { papel: evento.target.value })}
            >
              <option value="ATENDENTE">Atendente</option>
              <option value="ADMIN">Administração</option>
            </select>
            <label className="admin__chave">
              <input type="checkbox" checked={pessoa.ativo} onChange={(evento) => alterar(pessoa, { ativo: evento.target.checked })} />
              Ativa
            </label>
          </li>
        ))}
      </ul>
      <form className="admin__form" onSubmit={criar}>
        <div className="admin__linha">
          <label>
            Nome
            <input value={nova.nome} required onChange={mudar('nome')} />
          </label>
          <label>
            E-mail
            <input type="email" value={nova.email} required onChange={mudar('email')} />
          </label>
        </div>
        <div className="admin__linha">
          <label>
            Senha inicial (10 caracteres ou mais)
            <input type="password" autoComplete="new-password" value={nova.senha} required minLength={10} onChange={mudar('senha')} />
          </label>
          <label>
            Papel
            <select value={nova.papel} onChange={mudar('papel')}>
              <option value="ATENDENTE">Atendente</option>
              <option value="ADMIN">Administração</option>
            </select>
          </label>
        </div>
        <button className="botao botao--secundario" type="submit">
          Adicionar pessoa
        </button>
        <Mensagem {...mensagem} />
      </form>
    </Bloco>
  );
}

function SenhaDaArea() {
  const [senha, setSenha] = useState('');
  const [mensagem, setMensagem] = useState({ texto: '', erro: false });

  async function salvar(evento) {
    evento.preventDefault();
    try {
      await api.put('/admin/senha-da-area', { senha }, autenticado);
      setSenha('');
      setMensagem({ texto: 'Senha da área trocada. Avise a equipe.', erro: false });
    } catch (falha) {
      setMensagem({ texto: falha.campos?.length ? falha.campos.join(' · ') : falha.message, erro: true });
    }
  }

  return (
    <Bloco titulo="Senha da área da equipe" id="senha-area">
      <form className="admin__form" onSubmit={salvar}>
        <label>
          Nova senha da área (8 caracteres ou mais)
          <input type="password" autoComplete="new-password" value={senha} minLength={8} required onChange={(evento) => setSenha(evento.target.value)} />
        </label>
        <button className="botao botao--secundario" type="submit">
          Trocar senha da área
        </button>
        <Mensagem {...mensagem} />
      </form>
    </Bloco>
  );
}

function CancelarSenha() {
  const [codigo, setCodigo] = useState('');
  const [mensagem, setMensagem] = useState({ texto: '', erro: false });

  async function cancelar(evento) {
    evento.preventDefault();
    try {
      await api.post(`/admin/senhas/${encodeURIComponent(codigo.trim())}/cancelar`, undefined, autenticado);
      setMensagem({ texto: `Senha ${codigo.toUpperCase()} cancelada.`, erro: false });
      setCodigo('');
    } catch (falha) {
      setMensagem({ texto: falha.message, erro: true });
    }
  }

  return (
    <Bloco titulo="Cancelar uma senha de hoje" id="cancelar">
      <form className="admin__linha" onSubmit={cancelar}>
        <label>
          Senha
          <input value={codigo} required maxLength={4} placeholder="N041" onChange={(evento) => setCodigo(evento.target.value.toUpperCase())} />
        </label>
        <button className="botao botao--secundario" type="submit">
          Cancelar senha
        </button>
      </form>
      <Mensagem {...mensagem} />
    </Bloco>
  );
}
