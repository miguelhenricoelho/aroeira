// Sessão da equipe. O token de acesso fica só na memória (some ao fechar a aba);
// a renovação usa o cookie HttpOnly, que o JavaScript nunca lê.

let sessao = null;
const ouvintes = new Set();
let renovacaoEmAndamento = null;

function avisar() {
  ouvintes.forEach((ouvinte) => ouvinte(sessao));
}

export function tokenAtual() {
  return sessao?.tokenDeAcesso ?? null;
}

export function sessaoAtual() {
  return sessao;
}

export function ouvirSessao(ouvinte) {
  ouvintes.add(ouvinte);
  return () => ouvintes.delete(ouvinte);
}

export function guardarSessao(resposta) {
  sessao = resposta;
  avisar();
}

export function encerrarSessaoLocal() {
  sessao = null;
  avisar();
}

async function postar(caminho, corpo) {
  return fetch(`/api/auth${caminho}`, {
    method: 'POST',
    headers: corpo ? { 'Content-Type': 'application/json' } : {},
    body: corpo ? JSON.stringify(corpo) : undefined,
    credentials: 'same-origin',
  });
}

/** Tenta renovar uma vez; pedidos simultâneos esperam a mesma renovação. */
export function renovarSessao() {
  if (!renovacaoEmAndamento) {
    renovacaoEmAndamento = postar('/renovar')
      .then(async (resposta) => {
        if (!resposta.ok) return false;
        guardarSessao(await resposta.json());
        return true;
      })
      .catch(() => false)
      .finally(() => {
        renovacaoEmAndamento = null;
      });
  }
  return renovacaoEmAndamento;
}

export async function sair() {
  await postar('/sair').catch(() => null);
  encerrarSessaoLocal();
}
