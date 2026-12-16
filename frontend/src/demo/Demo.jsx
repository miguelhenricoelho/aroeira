import { useEffect, useState } from 'react';
import { Link } from 'react-router';
import { MarcaDaFolha } from '../folha/Folha.jsx';
import Guiche from '../guiche/Guiche.jsx';
import { usarTitulo } from '../publico/usarTitulo.js';
import { api } from '../services/api.js';
import Totem from '../totem/Totem.jsx';
import Tv from '../tv/Tv.jsx';
import './demo.css';

const UNIDADE = 'demo';
const VELOCIDADES = [1, 5, 20];

const fonteDaDemonstracao = {
  painel: () => api.get('/demo/painel'),
  agir: (guiche, acao) => api.post(`/demo/guiches/${guiche.numero}/${acao}`),
};

/**
 * Modo demonstração, sem login: totem, guichê e TV lado a lado, numa unidade separada da real.
 * O simulador gera chegadas e opera os guichês 2 e 3; o guichê 1 é de quem está testando.
 */
export default function Demo() {
  usarTitulo('Demonstração do sistema de senhas · Aroeira');
  const [simulador, setSimulador] = useState({ ativo: false, velocidade: 1, guicheDeQuemTesta: 1 });
  const [aviso, setAviso] = useState('');
  const [ocupado, setOcupado] = useState(false);

  useEffect(() => {
    api.get('/demo/simulador').then(setSimulador).catch(() => null);
  }, []);

  async function configurar(mudanca) {
    try {
      setSimulador(await api.post('/demo/simulador', { ...simulador, ...mudanca }));
    } catch (erro) {
      setAviso(erro.message);
    }
  }

  async function acao(caminho, mensagem) {
    setOcupado(true);
    try {
      await api.post(caminho);
      setAviso(mensagem);
    } catch (erro) {
      setAviso(erro.message);
    } finally {
      setOcupado(false);
    }
  }

  return (
    <div className="demo">
      <header className="demo__topo">
        <Link className="demo__marca" to="/">
          <span className="demo__folha">
            <MarcaDaFolha />
          </span>
          Aroeira
        </Link>
        <div className="demo__texto">
          <p className="rotulo">Demonstração · dados fictícios, separados da clínica real</p>
          <h1>Tire uma senha, chame no guichê 1 e veja a TV e o celular mudarem na hora.</h1>
        </div>
      </header>

      <section className="demo__controles" aria-label="Simulador">
        <div className="demo__grupo">
          <button
            className={`botao ${simulador.ativo ? 'botao--secundario' : 'botao--primario'}`}
            type="button"
            onClick={() => configurar({ ativo: !simulador.ativo })}
          >
            {simulador.ativo ? 'Pausar o movimento' : 'Ligar o movimento da recepção'}
          </button>
          <div className="demo__velocidades" role="group" aria-label="Velocidade">
            {VELOCIDADES.map((velocidade) => (
              <button
                key={velocidade}
                type="button"
                className="demo__velocidade"
                aria-pressed={simulador.velocidade === velocidade}
                onClick={() => configurar({ velocidade })}
              >
                {velocidade}×
              </button>
            ))}
          </div>
        </div>
        <div className="demo__grupo">
          <button
            className="botao botao--secundario"
            type="button"
            disabled={ocupado}
            onClick={() => acao('/demo/pico', 'Chegaram 25 pessoas de uma vez, como no pico das 6h.')}
          >
            Simular o pico das 6h
          </button>
          <button
            className="botao botao--secundario"
            type="button"
            disabled={ocupado}
            onClick={() => acao('/demo/reiniciar', 'A demonstração recomeçou do zero.')}
          >
            Recomeçar do zero
          </button>
        </div>
        <p className="demo__aviso" role="status">
          {aviso ||
            (simulador.ativo
              ? `O movimento está ligado em ${simulador.velocidade}×: chegam pessoas e os guichês 2 e 3 atendem sozinhos.`
              : 'Com o movimento ligado, chegam pessoas e os guichês 2 e 3 atendem sozinhos.')}
        </p>
      </section>

      <main className="demo__palco">
        <section className="demo__painel demo__painel--totem" aria-label="Totem">
          <h2 className="demo__rotulo">1 · Totem</h2>
          <Totem unidade={UNIDADE} embutido />
        </section>
        <section className="demo__painel" aria-label="Guichê 1">
          <h2 className="demo__rotulo">2 · Seu guichê</h2>
          <div className="demo__guiche">
            <Guiche fonte={fonteDaDemonstracao} numero={1} unidade={UNIDADE} compacto />
          </div>
        </section>
        <section className="demo__painel demo__painel--tv" aria-label="Painel da TV">
          <h2 className="demo__rotulo">3 · TV da recepção</h2>
          <Tv unidade={UNIDADE} embutido />
        </section>
      </main>
      <p className="demo__nota">
        A senha do totem traz um QR: aponte o celular para ele e acompanhe a sua vez. Tudo aqui some quando a demonstração
        recomeça.
      </p>
    </div>
  );
}
