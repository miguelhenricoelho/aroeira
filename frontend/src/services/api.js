// Cliente da API. Os erros chegam em Problem Details (RFC 9457) e viram ErroDaApi com o texto do servidor.
import { tokenAtual, renovarSessao, encerrarSessaoLocal } from './sessao.js';

export class ErroDaApi extends Error {
  constructor(status, titulo, detalhe, campos = []) {
    super(detalhe || titulo || 'Algo deu errado.');
    this.status = status;
    this.titulo = titulo;
    this.campos = campos;
  }
}

const SEM_CONEXAO = 'Sem conexão com o servidor. Confira a internet e tente de novo.';

async function lerErro(resposta) {
  try {
    const problema = await resposta.json();
    return new ErroDaApi(resposta.status, problema.title, problema.detail, problema.campos ?? []);
  } catch {
    return new ErroDaApi(resposta.status, 'Erro', resposta.status === 401 ? 'Entre de novo.' : 'Algo deu errado.');
  }
}

async function enviar(metodo, caminho, { corpo, autenticado = false, tentouRenovar = false } = {}) {
  const cabecalhos = { Accept: 'application/json, application/problem+json' };
  if (corpo !== undefined) cabecalhos['Content-Type'] = 'application/json';
  const token = autenticado ? tokenAtual() : null;
  if (token) cabecalhos.Authorization = `Bearer ${token}`;

  let resposta;
  try {
    resposta = await fetch(`/api${caminho}`, {
      method: metodo,
      headers: cabecalhos,
      body: corpo === undefined ? undefined : JSON.stringify(corpo),
      credentials: 'same-origin',
    });
  } catch {
    throw new ErroDaApi(0, 'Sem conexão', SEM_CONEXAO);
  }

  if (resposta.status === 401 && autenticado && !tentouRenovar) {
    const renovou = await renovarSessao();
    if (renovou) return enviar(metodo, caminho, { corpo, autenticado, tentouRenovar: true });
    encerrarSessaoLocal();
  }
  if (!resposta.ok) throw await lerErro(resposta);
  if (resposta.status === 204) return null;
  const tipo = resposta.headers.get('Content-Type') ?? '';
  return tipo.includes('json') ? resposta.json() : resposta.text();
}

export const api = {
  get: (caminho, opcoes) => enviar('GET', caminho, opcoes),
  post: (caminho, corpo, opcoes) => enviar('POST', caminho, { ...opcoes, corpo }),
  put: (caminho, corpo, opcoes) => enviar('PUT', caminho, { ...opcoes, corpo }),
};

/** Rotas públicas, com a unidade como parâmetro (a demonstração usa "demo"). */
export const publico = {
  servicos: (unidade) => api.get(`/publico/${unidade}/servicos`),
  situacao: (unidade) => api.get(`/publico/${unidade}/situacao`),
  painel: (unidade) => api.get(`/publico/${unidade}/painel`),
  emitir: (unidade, nivel, servicos) => api.post(`/publico/${unidade}/senhas`, { nivel, servicos }),
  senha: (token) => api.get(`/publico/senhas/${encodeURIComponent(token)}`),
  cancelar: (token) => api.post(`/publico/senhas/${encodeURIComponent(token)}/cancelar`),
  porCodigo: (unidade, codigo) => api.get(`/publico/${unidade}/senhas/codigo/${encodeURIComponent(codigo)}`),
};
