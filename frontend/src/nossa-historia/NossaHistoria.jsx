import { useRef } from 'react';
import { Link } from 'react-router';
import Folha from '../folha/Folha.jsx';
import Moldura from '../moldura/Moldura.jsx';
import { usarRolagemPicPay } from '../picpay/usarRolagemPicPay.js';
import { usarTitulo } from '../publico/usarTitulo.js';
import '../inicio/inicio.css';
import './nossa-historia.css';

const ANO_DE_FUNDACAO = 2012;

export default function NossaHistoria() {
  usarTitulo('Nossa história · Clínica Aroeira Diagnósticos');
  const heroi = useRef(null);
  usarRolagemPicPay(heroi);
  const anos = new Date().getFullYear() - ANO_DE_FUNDACAO;

  return (
    <main className="pagina-picpay">
      <section className="heroi historia-heroi" ref={heroi} aria-labelledby="historia-titulo">
        <div className="heroi__grade container">
          <div className="heroi__texto">
            <p className="rotulo">Nossa história</p>
            <h1 id="historia-titulo">Começou em frente a uma aroeira.</h1>
            <p className="heroi__apoio">
              Em 2012, a bioquímica Helena Sampaio montou um laboratório pequeno de coleta na Aldeota, de frente para
              uma aroeira antiga na calçada. A árvore virou o jeito de explicar o endereço. E o endereço virou o nome.
            </p>
          </div>
          <Moldura
            classe="historia-heroi__foto"
            foto="/fotos/aroeira-frutos.webp"
            alt="Galhos de aroeira carregados de frutos vermelhos"
            largura={1600}
            altura={1037}
            posicao="40% 45%"
            prioridade
          />
        </div>
      </section>

      <div className="folha-pagina">
        <section className="historia-nome" aria-labelledby="nome-titulo">
          <div className="container historia-nome__grade">
            <Moldura
              classe="historia-nome__foto"
              foto="/fotos/aroeira-folhas.webp"
              alt="Folhas compostas da aroeira contra a luz"
              largura={900}
              altura={1350}
              posicao="40% 40%"
            />
            <div className="historia-nome__coluna">
              <h2 id="nome-titulo">“É ali, na aroeira.”</h2>
              <div className="historia-nome__texto">
                <p>
                  A árvore está na calçada desde antes da clínica. Foi com ela que os pacientes começaram a explicar o
                  caminho para quem nunca tinha ido: é ali, na aroeira. O nome veio daí, e a folha da árvore virou o
                  símbolo da clínica.
                </p>
                <p>Hoje, a mesma folha mostra no celular de cada paciente quantas pessoas faltam até a vez dele.</p>
              </div>
            </div>
          </div>
        </section>

        <section className="historia-marcos" aria-labelledby="marcos-titulo">
          <div className="container">
            <h2 id="marcos-titulo">De um laboratório de coleta a quatro tipos de exame</h2>
            <ol className="historia-marcos__linha">
              <li>
                <span className="historia-marcos__ano numero">2012</span>
                <p>Helena abre um laboratório pequeno de coleta de sangue, em frente à aroeira.</p>
              </li>
              <li>
                <span className="historia-marcos__ano numero">Hoje</span>
                <p>Coleta de sangue, ultrassom, raio-x e eletrocardiograma, no mesmo endereço.</p>
              </li>
            </ol>
            <dl className="historia-marcos__numeros">
              <div>
                <dt>anos de clínica</dt>
                <dd className="numero">{anos}</dd>
              </div>
              <div>
                <dt>guichês na recepção</dt>
                <dd className="numero">3</dd>
              </div>
              <div>
                <dt>atendimentos por dia, em média</dt>
                <dd className="numero">220</dd>
              </div>
            </dl>
          </div>
        </section>

        <section className="historia-equipe" aria-labelledby="equipe-titulo">
          <div className="container">
            <h2 id="equipe-titulo">Quem faz a Aroeira</h2>
            <ul className="historia-equipe__lista">
              <li>
                <Moldura
                  foto="/fotos/helena.webp"
                  alt="Helena Sampaio, de jaleco, sorrindo no laboratório"
                  largura={900}
                  altura={1350}
                  posicao="50% 30%"
                />
                <div>
                  <h3>Helena Sampaio</h3>
                  <p className="historia-equipe__funcao">Bioquímica, fundadora</p>
                  <p>Abriu a clínica em 2012, de frente para a aroeira.</p>
                </div>
              </li>
              <li>
                <Moldura
                  foto="/fotos/socorro.webp"
                  alt="Socorro, sorrindo"
                  largura={900}
                  altura={1350}
                  posicao="50% 25%"
                />
                <div>
                  <h3>Socorro</h3>
                  <p className="historia-equipe__funcao">Recepcionista mais antiga</p>
                  <p>Na recepção, chama os idosos pelo nome.</p>
                </div>
              </li>
            </ul>
          </div>
        </section>

        <section className="historia-principio" aria-labelledby="principio-titulo">
          <div className="container historia-principio__grade">
            <h2 id="principio-titulo">O que guia a recepção</h2>
            <p className="historia-principio__frase">
              Que cada paciente sinta que tudo está sob controle e que ninguém vai ser esquecido.
            </p>
            <p>Por isso a fila tem regra, a prioridade segue a lei e a espera tem número.</p>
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
