import '../global/global.js';
import '../folha/folha.css';
import './totem.css';
import { marcaDaFolha, desenharFolha } from '../folha/folha.js';
import { icone } from '../icones/icones.js';
import { desenharQr } from '../qr/qr.js';
import { montarFerramenta } from '../ferramenta/ferramenta.js';
import { EXAMES, ATENDIMENTOS, RESULTADO_PARA_ATENDIMENTO } from './conteudo.js';

const palco = document.querySelector('[data-palco]');
const dialogo = document.querySelector('[data-dialogo]');
const SEGUNDOS_PARA_VOLTAR = 20;

document.querySelector('[data-marca]').innerHTML = `
  <span class="totem__folha">${marcaDaFolha()}</span>
  <span class="totem__nome">Aroeira<span>Diagnósticos</span></span>`;

function mostrarHora() {
  document.querySelector('[data-hora]').textContent = new Intl.DateTimeFormat('pt-BR', {
    timeZone: 'America/Sao_Paulo', hour: '2-digit', minute: '2-digit',
  }).format(new Date());
}
mostrarHora();
setInterval(mostrarHora, 15000);

let escolhidos = new Set();
let contagem;

function passos(atual) {
  const nomes = ['Exame', 'Atendimento', 'Senha'];
  return `<ol class="totem__passos" aria-label="Etapas">${nomes
    .map((nome, i) => `<li ${i === atual ? 'aria-current="step"' : ''} class="${i < atual ? 'feito' : ''}"><span class="numero">${i + 1}</span>${nome}</li>`)
    .join('')}</ol>`;
}

function telaExames() {
  const cartoes = EXAMES.map(
    (exame) => `
      <button type="button" class="totem__exame" data-exame="${exame.id}" aria-pressed="${escolhidos.has(exame.id)}">
        <span class="totem__exame-nome">${exame.nome}</span>
        <span class="totem__marcador">${icone('certo')}</span>
      </button>`,
  ).join('');
  palco.innerHTML = `
    ${passos(0)}
    <h1 class="totem__titulo" tabindex="-1">Qual exame você vai fazer hoje?</h1>
    <p class="totem__apoio">Pode tocar em mais de um.</p>
    <div class="totem__exames">${cartoes}</div>
    <div class="totem__rodape">
      <button type="button" class="botao botao--primario totem__continuar" data-continuar ${escolhidos.size ? '' : 'disabled'}>
        Continuar ${icone('seta')}
      </button>
    </div>`;
}

function telaAtendimento() {
  const opcoes = ATENDIMENTOS.map(
    (opcao) => `
      <button type="button" class="totem__atendimento" data-atendimento="${opcao.id}">
        <span class="totem__atendimento-nome">${opcao.nome}</span>
        <span class="totem__atendimento-apoio">${opcao.apoio}</span>
      </button>`,
  ).join('');
  palco.innerHTML = `
    ${passos(1)}
    <h1 class="totem__titulo" tabindex="-1">Como você vai ser atendido?</h1>
    <div class="totem__atendimentos">${opcoes}</div>
    <button type="button" class="totem__duvida" data-abrir-ferramenta>Não sei se tenho prioridade</button>
    <div class="totem__rodape">
      <button type="button" class="botao botao--secundario totem__voltar" data-voltar>${icone('voltar')} Voltar</button>
    </div>`;
}

async function telaSenha(idAtendimento) {
  const atendimento = ATENDIMENTOS.find((opcao) => opcao.id === idAtendimento);
  const codigo = atendimento.serie === 'N' ? 'N042' : 'P013';
  const aFrente = atendimento.serie === 'N' ? 7 : 2;
  const exames = EXAMES.filter((exame) => escolhidos.has(exame.id)).map((exame) => exame.nome).join(', ');
  const qr = await desenharQr(`${location.origin}/acompanhar/acompanhar.html?estado=fila`);

  palco.innerHTML = `
    ${passos(2)}
    <section class="totem__ticket" aria-labelledby="senha-titulo">
      <div class="totem__ticket-topo">
        <p class="rotulo">Sua senha</p>
        <h1 id="senha-titulo" class="totem__codigo numero" tabindex="-1">${codigo}</h1>
        <p class="totem__detalhe">${atendimento.nome} · ${exames}</p>
      </div>
      <div class="totem__falta">
        <div class="totem__ticket-folha">${desenharFolha({ aFrente })}</div>
        <p><strong>Faltam ${aFrente} pessoas antes de você.</strong> Estimativa: ${aFrente > 4 ? '15 a 20' : '5 a 10'} minutos.</p>
      </div>
      <div class="totem__qr">
        <div class="totem__qr-imagem">${qr}</div>
        <div>
          <p class="totem__qr-titulo">Acompanhe pelo celular</p>
          <p>Aponte a câmera para o QR. Sem aplicativo e sem cadastro.</p>
          <p class="totem__qr-codigo">Código do ticket: <span class="numero">7K3Q</span></p>
        </div>
      </div>
      <p class="totem__impressao">${icone('certo')} Seu ticket está saindo da impressora, com o QR e o código.</p>
    </section>
    <div class="totem__rodape">
      <button type="button" class="botao botao--primario totem__continuar" data-concluir>Concluir</button>
      <p class="totem__volta" data-volta>Esta tela volta ao início em ${SEGUNDOS_PARA_VOLTAR} segundos.</p>
    </div>`;

  let restante = SEGUNDOS_PARA_VOLTAR;
  clearInterval(contagem);
  contagem = setInterval(() => {
    restante -= 1;
    const aviso = palco.querySelector('[data-volta]');
    if (aviso) aviso.textContent = `Esta tela volta ao início em ${restante} segundos.`;
    if (restante <= 0) reiniciar();
  }, 1000);
}

function telaFechado() {
  palco.innerHTML = `
    <section class="totem__fechado">
      <div class="totem__ticket-folha">${desenharFolha({ aFrente: 0 })}</div>
      <h1 class="totem__titulo">Atendimento encerrado por hoje.</h1>
      <p class="totem__apoio">Abrimos amanhã às 6h. De segunda a sexta, das 6h às 17h; aos sábados, das 6h às 11h.</p>
    </section>`;
}

function reiniciar() {
  clearInterval(contagem);
  escolhidos = new Set();
  telaExames();
  palco.querySelector('h1')?.focus();
}

function focarTitulo() {
  palco.querySelector('h1')?.focus();
}

palco.addEventListener('click', (evento) => {
  const exame = evento.target.closest('[data-exame]');
  const atendimento = evento.target.closest('[data-atendimento]');

  if (exame) {
    const id = exame.dataset.exame;
    if (escolhidos.has(id)) escolhidos.delete(id);
    else escolhidos.add(id);
    exame.setAttribute('aria-pressed', String(escolhidos.has(id)));
    palco.querySelector('[data-continuar]').disabled = escolhidos.size === 0;
  } else if (evento.target.closest('[data-continuar]')) {
    telaAtendimento();
    focarTitulo();
  } else if (evento.target.closest('[data-voltar]')) {
    telaExames();
    focarTitulo();
  } else if (atendimento) {
    telaSenha(atendimento.dataset.atendimento).then(focarTitulo);
  } else if (evento.target.closest('[data-abrir-ferramenta]')) {
    abrirFerramenta();
  } else if (evento.target.closest('[data-concluir]')) {
    reiniciar();
  }
});

function abrirFerramenta() {
  const alvo = dialogo.querySelector('[data-ferramenta]');
  alvo.replaceChildren();
  alvo.className = '';
  montarFerramenta(alvo, {
    contexto: 'totem',
    aoEscolher: (resultado) => {
      dialogo.close();
      telaSenha(RESULTADO_PARA_ATENDIMENTO[resultado]).then(focarTitulo);
    },
  });
  dialogo.showModal();
}

dialogo.querySelector('[data-fechar-dialogo]').addEventListener('click', () => dialogo.close());

// No esboço, o endereço pode abrir direto numa etapa: ?etapa=atendimento|senha|ferramenta|fechado
const etapa = new URLSearchParams(location.search).get('etapa');
escolhidos = new Set(etapa ? ['coleta'] : []);
if (etapa === 'atendimento') telaAtendimento();
else if (etapa === 'senha') telaSenha('normal');
else if (etapa === 'fechado') telaFechado();
else if (etapa === 'ferramenta') { telaAtendimento(); abrirFerramenta(); }
else telaExames();
