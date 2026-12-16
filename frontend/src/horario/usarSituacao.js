import { useEffect, useState } from 'react';
import { publico } from '../services/api.js';
import { assinar, topicos } from '../services/tempo-real.js';

const RECARGA_MS = 60_000;

/** Situação de agora (horário, fila e espera). Atualiza quando a fila muda e a cada minuto. */
export function usarSituacao(unidade = 'aroeira') {
  const [situacao, setSituacao] = useState(null);
  const [erro, setErro] = useState(null);

  useEffect(() => {
    let ativo = true;
    function carregar() {
      publico
        .situacao(unidade)
        .then((dados) => {
          if (ativo) {
            setSituacao(dados);
            setErro(null);
          }
        })
        .catch((falha) => ativo && setErro(falha));
    }
    carregar();
    const intervalo = setInterval(carregar, RECARGA_MS);
    const cancelar = assinar(topicos.fila(unidade), carregar);
    return () => {
      ativo = false;
      clearInterval(intervalo);
      cancelar();
    };
  }, [unidade]);

  return { situacao, erro };
}
