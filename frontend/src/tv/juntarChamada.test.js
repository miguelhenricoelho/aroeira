import { describe, expect, it } from 'vitest';
import { juntarChamada } from './Tv.jsx';

describe('lista da TV', () => {
  it('a chamada nova entra na frente', () => {
    const lista = juntarChamada([{ codigo: 'N001', guiche: 1 }], { codigo: 'N002', guiche: 2 });
    expect(lista.map((item) => item.codigo)).toEqual(['N002', 'N001']);
  });

  it('chamar de novo não duplica a senha na lista', () => {
    const lista = juntarChamada(
      [
        { codigo: 'N002', guiche: 2 },
        { codigo: 'N001', guiche: 1 },
      ],
      { codigo: 'N001', guiche: 1 },
    );
    expect(lista.map((item) => item.codigo)).toEqual(['N001', 'N002']);
  });

  it('guarda só a atual e as 5 últimas', () => {
    let lista = [];
    for (let numero = 1; numero <= 9; numero += 1) {
      lista = juntarChamada(lista, { codigo: `N00${numero}`, guiche: 1 });
    }
    expect(lista).toHaveLength(6);
    expect(lista[0].codigo).toBe('N009');
  });
});
