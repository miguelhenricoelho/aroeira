import { useEffect, useState } from 'react';
import { ouvirSessao, sessaoAtual } from '../services/sessao.js';

/** A sessão da equipe como estado do React. */
export function usarSessao() {
  const [sessao, setSessao] = useState(sessaoAtual);
  useEffect(() => ouvirSessao(setSessao), []);
  return sessao;
}
