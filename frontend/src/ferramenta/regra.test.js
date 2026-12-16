import { describe, expect, it } from 'vitest';
import { precisaDaProxima, resultadoDaPrioridade } from './regra.js';
import { RESULTADOS } from './Ferramenta.jsx';

describe('regra da ferramenta de prioridade', () => {
  it('80 anos ou mais decide na primeira resposta', () => {
    expect(resultadoDaPrioridade({ idade: '80+' })).toBe('especial');
    expect(precisaDaProxima({ idade: '80+' }, 1)).toBe(false);
  });

  it('60 a 79 anos é preferencial sem perguntar mais nada', () => {
    expect(resultadoDaPrioridade({ idade: '60-79' })).toBe('preferencial');
    expect(precisaDaProxima({ idade: '60-79' }, 1)).toBe(false);
  });

  it('menos de 60 segue para as situações da lei e depois para doador', () => {
    expect(precisaDaProxima({ idade: '<60' }, 1)).toBe(true);
    expect(resultadoDaPrioridade({ idade: '<60', situacao: 'sim' })).toBe('preferencial');
    expect(precisaDaProxima({ idade: '<60', situacao: 'nao' }, 2)).toBe(true);
    expect(resultadoDaPrioridade({ idade: '<60', situacao: 'nao', doador: 'sim' })).toBe('doador');
    expect(resultadoDaPrioridade({ idade: '<60', situacao: 'nao', doador: 'nao' })).toBe('normal');
  });

  it('cada resultado aponta para um nível que a API aceita', () => {
    const niveis = Object.values(RESULTADOS).map((resultado) => resultado.nivel);
    expect(niveis.sort()).toEqual(['DOADOR', 'ESPECIAL', 'NORMAL', 'PREFERENCIAL']);
  });
});
