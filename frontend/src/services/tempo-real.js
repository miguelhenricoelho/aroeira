// Conexão STOMP única para a página. Reconecta sozinha e refaz as assinaturas.
import { Client } from '@stomp/stompjs';

const assinaturas = new Map();
const ouvintesDeConexao = new Set();
let cliente = null;
let conectado = false;

function enderecoDoServidor() {
  const configurado = import.meta.env.VITE_WS_URL;
  if (configurado) return configurado;
  const protocolo = window.location.protocol === 'https:' ? 'wss' : 'ws';
  return `${protocolo}://${window.location.host}/ws`;
}

function avisarConexao() {
  ouvintesDeConexao.forEach((ouvinte) => ouvinte(conectado));
}

function assinarNoServidor(topico, registro) {
  registro.inscricao = cliente.subscribe(topico, (mensagem) => {
    let corpo;
    try {
      corpo = JSON.parse(mensagem.body);
    } catch {
      return;
    }
    registro.ouvintes.forEach((ouvinte) => ouvinte(corpo));
  });
}

function garantirCliente() {
  if (cliente) return;
  cliente = new Client({
    brokerURL: enderecoDoServidor(),
    reconnectDelay: 3000,
    heartbeatIncoming: 20000,
    heartbeatOutgoing: 20000,
    onConnect: () => {
      conectado = true;
      assinaturas.forEach((registro, topico) => assinarNoServidor(topico, registro));
      avisarConexao();
    },
    onWebSocketClose: () => {
      conectado = false;
      avisarConexao();
    },
  });
  cliente.activate();
}

/** Assina um tópico e devolve a função que cancela a assinatura. */
export function assinar(topico, ouvinte) {
  garantirCliente();
  let registro = assinaturas.get(topico);
  if (!registro) {
    registro = { ouvintes: new Set(), inscricao: null };
    assinaturas.set(topico, registro);
    if (conectado) assinarNoServidor(topico, registro);
  }
  registro.ouvintes.add(ouvinte);

  return () => {
    registro.ouvintes.delete(ouvinte);
    if (registro.ouvintes.size === 0) {
      registro.inscricao?.unsubscribe();
      assinaturas.delete(topico);
    }
  };
}

/** Avisa quando a conexão cai ou volta (a tela mostra "reconectando" sem travar). */
export function ouvirConexao(ouvinte) {
  ouvintesDeConexao.add(ouvinte);
  ouvinte(conectado);
  return () => ouvintesDeConexao.delete(ouvinte);
}

export const topicos = {
  fila: (unidade) => `/topic/unidades/${unidade}/fila`,
  chamadas: (unidade) => `/topic/unidades/${unidade}/chamadas`,
  senha: (token) => `/topic/senhas/${token}`,
};
