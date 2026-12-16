// Ferramenta "Tenho direito à fila preferencial?" — orienta sobre o atendimento, pela lei.
// As respostas ficam só na tela: não são salvas nem enviadas (LGPD).
import { useEffect, useRef, useState } from 'react';
import Icone from '../icones/Icone.jsx';
import { linkWhatsApp, mensagens } from '../whatsapp/whatsapp.js';
import { resultadoDaPrioridade, precisaDaProxima } from './regra.js';
import './ferramenta.css';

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

/** Resultado da ferramenta → nível que o totem envia para a API. */
export const RESULTADOS = {
  especial: {
    nivel: 'ESPECIAL',
    titulo: 'Prioridade especial',
    texto: 'Pela lei, quem tem 80 anos ou mais é atendido antes dos demais idosos.',
    botaoTotem: '80 anos ou mais',
    resumo: 'prioridade especial (80 anos ou mais)',
  },
  preferencial: {
    nivel: 'PREFERENCIAL',
    titulo: 'Atendimento preferencial',
    texto: 'Você tem direito à fila preferencial, que é chamada antes da fila normal.',
    botaoTotem: 'Preferencial',
    resumo: 'atendimento preferencial',
  },
  doador: {
    nivel: 'DOADOR',
    titulo: 'Preferencial, depois dos demais',
    texto:
      'Doadores de sangue têm prioridade depois de todos os outros grupos preferenciais, com o comprovante de doação de até 120 dias.',
    botaoTotem: 'Doador de sangue',
    resumo: 'preferencial como doador de sangue',
  },
  normal: {
    nivel: 'NORMAL',
    titulo: 'Atendimento normal',
    texto: 'Pelas suas respostas, a sua senha é a normal. A página do celular mostra quanto falta do mesmo jeito.',
    botaoTotem: 'Normal',
    resumo: 'atendimento normal',
  },
};

/**
 * contexto "site": o resultado mostra o caminho no totem e o WhatsApp.
 * contexto "totem": o resultado tem o botão que tira a senha (aoEscolher recebe o nível).
 */
export default function Ferramenta({ contexto = 'site', aoEscolher }) {
  const [respostas, setRespostas] = useState({});
  const [indice, setIndice] = useState(0);
  const [incluirResultado, setIncluirResultado] = useState(false);
  const [mudou, setMudou] = useState(false);
  const titulo = useRef(null);

  const chave = indice > 0 && !precisaDaProxima(respostas, indice) ? resultadoDaPrioridade(respostas) : null;
  const total = PERGUNTAS.length;
  const feito = chave ? total : indice;

  useEffect(() => {
    if (mudou) titulo.current?.focus();
  }, [indice, chave, mudou]);

  function responder(valor) {
    setRespostas((atuais) => ({ ...atuais, [PERGUNTAS[indice].chave]: valor }));
    setIndice((atual) => atual + 1);
    setMudou(true);
  }

  function voltar() {
    if (chave) {
      setRespostas({});
      setIndice(0);
      setIncluirResultado(false);
    } else {
      setIndice((atual) => atual - 1);
    }
    setMudou(true);
  }

  const barra = (
    <div
      className="ferramenta__barra"
      role="progressbar"
      aria-label="Progresso"
      aria-valuemin="0"
      aria-valuemax={total}
      aria-valuenow={feito}
    >
      <span style={{ '--progresso': feito / total }} />
    </div>
  );

  return (
    <div className={`ferramenta ferramenta--${contexto}`}>
      <div className="ferramenta__tela" aria-live="polite">
        {chave ? (
          <Resultado
            chave={chave}
            contexto={contexto}
            barra={barra}
            titulo={titulo}
            incluir={incluirResultado}
            aoIncluir={setIncluirResultado}
            aoEscolher={aoEscolher}
            aoRefazer={voltar}
          />
        ) : (
          <>
            {barra}
            <h3 className="ferramenta__pergunta" tabIndex={-1} ref={titulo}>
              {PERGUNTAS[indice].titulo}
            </h3>
            {PERGUNTAS[indice].lista && (
              <ul className="ferramenta__grupos">
                {PERGUNTAS[indice].lista.map((item) => (
                  <li key={item}>{item}</li>
                ))}
              </ul>
            )}
            <div className="ferramenta__opcoes">
              {PERGUNTAS[indice].opcoes.map((opcao) => (
                <button
                  key={opcao.valor}
                  type="button"
                  className="ferramenta__opcao"
                  aria-pressed={respostas[PERGUNTAS[indice].chave] === opcao.valor}
                  onClick={() => responder(opcao.valor)}
                >
                  {opcao.texto}
                </button>
              ))}
            </div>
            {indice > 0 && (
              <button type="button" className="ferramenta__voltar" onClick={voltar}>
                <Icone nome="voltar" />
                Voltar
              </button>
            )}
          </>
        )}
      </div>
    </div>
  );
}

function Resultado({ chave, contexto, barra, titulo, incluir, aoIncluir, aoEscolher, aoRefazer }) {
  const resultado = RESULTADOS[chave];
  const mensagem = incluir ? `${mensagens.prioridade} O resultado foi: ${resultado.resumo}.` : mensagens.prioridade;
  return (
    <>
      {barra}
      <p className="rotulo">Resultado</p>
      <h3 className="ferramenta__resultado" tabIndex={-1} ref={titulo}>
        {resultado.titulo}
      </h3>
      <p>{resultado.texto}</p>
      <p className="ferramenta__nota">Acompanhantes são atendidos junto com a pessoa que tem prioridade.</p>
      <div className="ferramenta__acoes">
        {contexto === 'totem' ? (
          <button
            type="button"
            className="botao botao--primario ferramenta__tirar"
            onClick={() => aoEscolher?.(resultado.nivel)}
          >
            Tirar senha: {resultado.botaoTotem}
          </button>
        ) : (
          <>
            <p className="ferramenta__caminho">
              No totem, toque em <strong>{resultado.botaoTotem}</strong>.
            </p>
            <label className="ferramenta__incluir">
              <input type="checkbox" checked={incluir} onChange={(evento) => aoIncluir(evento.target.checked)} />{' '}
              Incluir meu resultado na mensagem
            </label>
            <a className="botao botao--secundario" data-zap href={linkWhatsApp(mensagem)} target="_blank" rel="noopener">
              <Icone nome="conversa" />
              Tirar dúvida sobre prioridade
            </a>
          </>
        )}
      </div>
      <button type="button" className="ferramenta__voltar" onClick={aoRefazer}>
        <Icone nome="voltar" />
        Refazer
      </button>
    </>
  );
}
