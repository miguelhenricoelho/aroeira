import { useRef } from 'react';
import { Link } from 'react-router';
import Ferramenta from '../ferramenta/Ferramenta.jsx';
import Folha from '../folha/Folha.jsx';
import { textoDaFaixa, textoDoHorario } from '../horario/horario.js';
import { usarSituacao } from '../horario/usarSituacao.js';
import Icone from '../icones/Icone.jsx';
import Mapa from '../mapa/Mapa.jsx';
import { usarRolagemPicPay } from '../picpay/usarRolagemPicPay.js';
import { usarTitulo } from '../publico/usarTitulo.js';
import { linkWhatsApp, mensagens } from '../whatsapp/whatsapp.js';
import './inicio.css';

const PASSOS = [
  {
    folha: { aFrente: 10 },
    titulo: 'Tire a senha no totem',
    texto: 'Escolha o exame e o tipo de atendimento. A tela é de toque e não precisa digitar nada.',
  },
  {
    folha: { aFrente: 4 },
    titulo: 'Aponte o celular para o QR',
    texto: 'A página mostra quantas pessoas faltam e o tempo estimado. Ela não pede nome nem documento.',
  },
  {
    folha: { aFrente: 0, vez: true },
    titulo: 'Aguarde com calma',
    texto: 'Quando faltarem 3 pessoas, a página avisa. Na sua vez, a senha aparece no painel, com som e voz.',
  },
];

const PERGUNTAS = [
  {
    pergunta: 'Falta muito?',
    resposta:
      'A página do celular mostra quantas pessoas faltam e uma estimativa em minutos, calculada pelo ritmo real dos guichês. Ela atualiza sozinha.',
  },
  {
    pergunta: 'Já passou a minha vez?',
    resposta:
      'A página mostra o estado da sua senha: na fila, chamada, em atendimento ou finalizada. Quando ela é chamada, a tela muda e o celular vibra.',
  },
  {
    pergunta: 'Posso sair e voltar?',
    resposta:
      'Pode, desde que volte antes da sua vez. A senha é chamada até 3 vezes; se você não aparecer, ela fica como ausente e a recepção orienta o que fazer.',
  },
  {
    pergunta: 'Preciso instalar algum aplicativo?',
    resposta:
      'Não. Basta apontar a câmera do celular para o QR do ticket. A página não mostra nenhum dado seu, só a senha.',
  },
  {
    pergunta: 'E se eu não tiver celular?',
    resposta: 'A senha sai impressa no ticket e é chamada no painel da recepção, com som e voz.',
  },
];

export default function Inicio() {
  usarTitulo('Clínica Aroeira Diagnósticos · Aldeota, Fortaleza');
  const heroi = useRef(null);
  usarRolagemPicPay(heroi);
  const { situacao } = usarSituacao('aroeira');
  const fechado = situacao?.estado === 'FECHADO';
  const esperando = situacao ? situacao.aguardandoNormal + situacao.aguardandoPreferencial : null;

  return (
    <main className="pagina-picpay">
      <section className="heroi" ref={heroi} aria-labelledby="heroi-titulo">
        <div className="heroi__grade container">
          <div className="heroi__texto">
            <p className="rotulo">Aldeota, Fortaleza · desde 2012</p>
            <h1 id="heroi-titulo">Na Aroeira, você sabe quanto falta.</h1>
            <p className="heroi__apoio">
              Tire a senha no totem, aponte o celular para o QR e acompanhe de onde estiver quantas pessoas faltam
              até a sua vez. Sem aplicativo e sem cadastro.
            </p>
            <div className="heroi__acoes">
              <Link className="botao botao--primario" to="/acompanhar">
                Acompanhar minha senha
              </Link>
              <a className="heroi__link" href="#como-funciona">
                Ver como funciona
              </a>
            </div>
            <p className={`heroi__estado ${situacao?.estado === 'PICO' ? 'heroi__estado--pico' : ''}`}>
              {situacao && (
                <>
                  <Icone nome="relogio" />
                  <span>{textoDoHorario(situacao)}</span>
                </>
              )}
            </p>
          </div>

          <figure className="heroi__visor" aria-label="Exemplo da tela do celular">
            <div className="heroi__folha">
              <Folha aFrente={6} />
            </div>
            <figcaption className="heroi__cartao">
              <span className="heroi__exemplo">Exemplo</span>
              <span className="heroi__senha numero">N041</span>
              <span className="heroi__falta">Faltam 6 pessoas antes de você</span>
              <span className="heroi__tempo">Estimativa: 15 a 20 minutos</span>
            </figcaption>
          </figure>
        </div>
      </section>

      <div className="folha-pagina">
        <section className="agora" aria-labelledby="agora-titulo">
          <div className="container agora__grade">
            <div>
              <h2 id="agora-titulo" className="agora__titulo">
                Agora na recepção
              </h2>
              <p className="agora__nota">Os números mudam sozinhos ao longo do dia.</p>
            </div>
            <dl className="agora__numeros" aria-live="polite">
              <div>
                <dt>pessoas esperando</dt>
                <dd className="numero">{esperando ?? '—'}</dd>
              </div>
              <div>
                <dt>de espera estimada</dt>
                <dd className="numero">
                  {!situacao ? '—' : situacao.esperaNormal.maximo === 0 ? '0 min' : textoDaFaixa(situacao.esperaNormal)}
                </dd>
              </div>
              <div>
                <dt>guichês atendendo</dt>
                <dd className="numero">{fechado ? 0 : (situacao?.guichesAtivos ?? '—')}</dd>
              </div>
            </dl>
          </div>
        </section>

        <section className="passos" id="como-funciona" aria-labelledby="passos-titulo">
          <div className="container passos__grade">
            <div className="passos__cabeca">
              <h2 id="passos-titulo">Três toques no totem. O resto, no seu celular.</h2>
              <p>Ninguém precisa ficar olhando a TV para não perder a vez.</p>
            </div>
            <ol className="passos__lista">
              {PASSOS.map((passo) => (
                <li key={passo.titulo}>
                  <span className="passos__folha">
                    <Folha {...passo.folha} />
                  </span>
                  <div>
                    <h3>{passo.titulo}</h3>
                    <p>{passo.texto}</p>
                  </div>
                </li>
              ))}
            </ol>
          </div>
        </section>

        <section className="prioridade" id="prioridade" aria-labelledby="prioridade-titulo">
          <div className="container prioridade__grade">
            <div className="prioridade__texto">
              <h2 id="prioridade-titulo">Quem tem prioridade, pela lei</h2>
              <p>
                A fila preferencial é chamada antes da normal. Por isso, quem está na fila normal pode ver a posição
                subir um pouco: é a lei sendo cumprida, e a página explica isso.
              </p>
              <details className="prioridade__lista">
                <summary>Ver a lista completa de quem tem prioridade</summary>
                <ul>
                  <li>Pessoas com 60 anos ou mais. Quem tem 80 anos ou mais vem antes dos demais idosos.</li>
                  <li>Gestantes, lactantes e pessoas com criança de colo.</li>
                  <li>Pessoas com deficiência, com transtorno do espectro autista ou com mobilidade reduzida.</li>
                  <li>Pessoas com obesidade.</li>
                  <li>Doadores de sangue, depois de todos os outros grupos, com comprovante de até 120 dias.</li>
                </ul>
              </details>
            </div>
            <div className="prioridade__ferramenta">
              <Ferramenta contexto="site" />
            </div>
          </div>
        </section>

        <section className="perguntas" aria-labelledby="perguntas-titulo">
          <div className="container perguntas__grade">
            <h2 id="perguntas-titulo">O que mais perguntam na recepção</h2>
            <div className="perguntas__lista">
              {PERGUNTAS.map((item, indice) => (
                <details key={item.pergunta} open={indice === 0}>
                  <summary>{item.pergunta}</summary>
                  <p>{item.resposta}</p>
                </details>
              ))}
            </div>
          </div>
        </section>

        <section className="onde" aria-labelledby="onde-titulo">
          <div className="container onde__grade">
            <div className="onde__cabeca">
              <h2 id="onde-titulo">É ali, na aroeira</h2>
              <dl className="onde__horarios">
                <div>
                  <dt>Segunda a sexta</dt>
                  <dd className="numero">6h às 17h</dd>
                </div>
                <div>
                  <dt>Sábado</dt>
                  <dd className="numero">6h às 11h</dd>
                </div>
                <div>
                  <dt>Maior movimento</dt>
                  <dd className="numero">6h às 9h</dd>
                </div>
              </dl>
            </div>
            <Mapa />
          </div>
        </section>

        <section className="contato" aria-labelledby="contato-titulo">
          <div className="container contato__grade">
            <div>
              <h2 id="contato-titulo">Ficou alguma dúvida?</h2>
              <p>
                {fechado
                  ? 'Estamos fechados agora. Deixe a sua dúvida e a recepção responde quando abrir.'
                  : 'A recepção responde pelo WhatsApp durante o horário de atendimento.'}
              </p>
            </div>
            <div className="contato__acoes">
              <a
                className="botao botao--primario"
                data-zap
                href={linkWhatsApp(fechado ? mensagens.contatoFechado : mensagens.contatoAberto)}
                target="_blank"
                rel="noopener"
              >
                <Icone nome="conversa" />
                {fechado ? 'Mandar dúvida para amanhã' : 'Tirar dúvida pelo WhatsApp'}
              </a>
              <a className="contato__link" href="mailto:contato@aroeira.fake">
                <Icone nome="email" />
                contato@aroeira.fake
              </a>
              <a
                className="contato__link"
                href="https://www.instagram.com/clinicaaroeira.fake"
                target="_blank"
                rel="noopener"
              >
                <Icone nome="instagram" />
                @clinicaaroeira.fake
              </a>
            </div>
            <p className="contato__urgencia">Em caso de emergência, ligue 192 ou procure um pronto atendimento.</p>
          </div>
        </section>

        <section className="final" aria-labelledby="final-titulo">
          <div className="container final__grade">
            <div className="final__folha">
              <Folha aFrente={0} vez classe="folha--clara" />
            </div>
            <h2 id="final-titulo">Já tirou a sua senha?</h2>
            <Link className="botao botao--claro final__botao" to="/acompanhar">
              Acompanhar minha senha
            </Link>
            <p>Aponte a câmera para o QR do ticket ou digite o código impresso.</p>
          </div>
        </section>
      </div>
    </main>
  );
}
