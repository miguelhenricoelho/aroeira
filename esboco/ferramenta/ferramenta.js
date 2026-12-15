// Ferramenta "Tenho direito à fila preferencial?" — orienta sobre o atendimento, pela lei.
// As respostas não são salvas nem enviadas (LGPD).
import { icone } from '../icones/icones.js';
import { linkWhatsApp, mensagens } from '../whatsapp/whatsapp.js';
import './ferramenta.css';
import { resultadoDaPrioridade, precisaDaProxima } from './regra.js';

export const GRUPOS_DA_LEI = [
  'gestante',
  'lactante',
  'com criança de colo',
  'pessoa com deficiência',
  'pessoa com transtorno do espectro autista',
  'pessoa com mobilidade reduzida',
  'pessoa com obesidade',
];

const PERGUNTAS = [
  {
    chave: 'idade',
    titulo: 'Qual a sua idade?',
    opcoes: [
      { valor: '80+', texto: '80 anos ou mais' },
      { valor: '60-79', texto: 'De 60 a 79 anos' },
      { valor: '<60', texto: 'Menos de 60 anos' },
    ],
  },
  {
    chave: 'situacao',
    titulo: 'Alguma destas situações vale para você hoje?',
    lista: GRUPOS_DA_LEI,
    opcoes: [
      { valor: 'sim', texto: 'Sim, pelo menos uma' },
      { valor: 'nao', texto: 'Não' },
    ],
  },
  {
    chave: 'doador',
    titulo: 'Você doou sangue nos últimos 120 dias e tem o comprovante?',
    opcoes: [
      { valor: 'sim', texto: 'Sim' },
      { valor: 'nao', texto: 'Não' },
    ],
  },
];

export const RESULTADOS = {
  especial: {
    titulo: 'Prioridade especial',
    texto: 'Pela lei, quem tem 80 anos ou mais é atendido antes dos demais idosos.',
    botaoTotem: '80 anos ou mais',
    resumo: 'prioridade especial (80 anos ou mais)',
  },
  preferencial: {
    titulo: 'Atendimento preferencial',
    texto: 'Você tem direito à fila preferencial, que é chamada antes da fila normal.',
    botaoTotem: 'Preferencial',
    resumo: 'atendimento preferencial',
  },
  doador: {
    titulo: 'Preferencial, depois dos demais',
    texto: 'Doadores de sangue têm prioridade depois de todos os outros grupos preferenciais, com o comprovante de doação de até 120 dias.',
    botaoTotem: 'Doador de sangue',
    resumo: 'preferencial como doador de sangue',
  },
  normal: {
    titulo: 'Atendimento normal',
    texto: 'Pelas suas respostas, a sua senha é a normal. A página do celular mostra quanto falta do mesmo jeito.',
    botaoTotem: 'Normal',
    resumo: 'atendimento normal',
  },
};

/**
 * Monta a ferramenta.
 * contexto 'site': resultado com o caminho no totem e o WhatsApp.
 * contexto 'totem': resultado com o botão que tira a senha (aoEscolher).
 */
export function montarFerramenta(alvo, { contexto = 'site', aoEscolher } = {}) {
  let respostas = {};
  let indice = 0;

  alvo.classList.add('ferramenta', `ferramenta--${contexto}`);

  function progresso() {
    const total = PERGUNTAS.length;
    const feito = resultadoAtual() ? total : indice;
    return `<div class="ferramenta__barra" role="progressbar" aria-label="Progresso" aria-valuemin="0" aria-valuemax="${total}" aria-valuenow="${feito}">
      <span style="--progresso:${feito / total}"></span></div>`;
  }

  function resultadoAtual() {
    return indice > 0 && !precisaDaProxima(respostas, indice) ? resultadoDaPrioridade(respostas) : null;
  }

  function telaPergunta() {
    const pergunta = PERGUNTAS[indice];
    const lista = pergunta.lista
      ? `<ul class="ferramenta__grupos">${pergunta.lista.map((item) => `<li>${item}</li>`).join('')}</ul>`
      : '';
    const opcoes = pergunta.opcoes
      .map(
        (opcao) => `<button type="button" class="ferramenta__opcao" data-valor="${opcao.valor}"
          aria-pressed="${respostas[pergunta.chave] === opcao.valor}">${opcao.texto}</button>`,
      )
      .join('');
    return `
      ${progresso()}
      <h3 class="ferramenta__pergunta" tabindex="-1">${pergunta.titulo}</h3>
      ${lista}
      <div class="ferramenta__opcoes">${opcoes}</div>
      ${indice > 0 ? `<button type="button" class="ferramenta__voltar">${icone('voltar')}Voltar</button>` : ''}`;
  }

  function telaResultado(chave) {
    const resultado = RESULTADOS[chave];
    const acoes =
      contexto === 'totem'
        ? `<button type="button" class="botao botao--primario ferramenta__tirar" data-escolha="${chave}">Tirar senha: ${resultado.botaoTotem}</button>`
        : `<p class="ferramenta__caminho">No totem, toque em <strong>${resultado.botaoTotem}</strong>.</p>
           <label class="ferramenta__incluir"><input type="checkbox" data-incluir /> Incluir meu resultado na mensagem</label>
           <a class="botao botao--secundario" data-zap data-link-zap target="_blank" rel="noopener" href="${linkWhatsApp(mensagens.prioridade)}">
             ${icone('conversa')}Tirar dúvida sobre prioridade</a>`;
    return `
      ${progresso()}
      <p class="rotulo">Resultado</p>
      <h3 class="ferramenta__resultado" tabindex="-1">${resultado.titulo}</h3>
      <p>${resultado.texto}</p>
      <p class="ferramenta__nota">Acompanhantes são atendidos junto com a pessoa que tem prioridade.</p>
      <div class="ferramenta__acoes">${acoes}</div>
      <button type="button" class="ferramenta__voltar">${icone('voltar')}Refazer</button>`;
  }

  function desenhar(focar = false) {
    const chave = resultadoAtual();
    alvo.innerHTML = `<div class="ferramenta__tela" aria-live="polite">${chave ? telaResultado(chave) : telaPergunta()}</div>`;
    if (focar) alvo.querySelector('h3')?.focus();
  }

  alvo.addEventListener('click', (evento) => {
    const opcao = evento.target.closest('.ferramenta__opcao');
    const voltar = evento.target.closest('.ferramenta__voltar');
    const tirar = evento.target.closest('.ferramenta__tirar');

    if (opcao) {
      respostas = { ...respostas, [PERGUNTAS[indice].chave]: opcao.dataset.valor };
      indice += 1;
      desenhar(true);
    } else if (voltar) {
      if (resultadoAtual()) {
        respostas = {};
        indice = 0;
      } else {
        indice -= 1;
      }
      desenhar(true);
    } else if (tirar && aoEscolher) {
      aoEscolher(tirar.dataset.escolha);
    }
  });

  alvo.addEventListener('change', (evento) => {
    if (!evento.target.matches('[data-incluir]')) return;
    const link = alvo.querySelector('[data-link-zap]');
    const resumo = RESULTADOS[resultadoDaPrioridade(respostas)].resumo;
    const mensagem = evento.target.checked
      ? `${mensagens.prioridade} O resultado foi: ${resumo}.`
      : mensagens.prioridade;
    link.href = linkWhatsApp(mensagem);
  });

  desenhar();
}
