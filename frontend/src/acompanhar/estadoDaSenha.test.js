import { describe, expect, it } from 'vitest';
import { telaDaSenha } from './estadoDaSenha.js';

const base = { codigo: 'N041', chamadas: 0, guiche: null, estimativa: { minimo: 15, maximo: 20 } };

describe('tela da senha', () => {
  it('na fila mostra quantas pessoas faltam e a faixa', () => {
    const tela = telaDaSenha({ ...base, estado: 'EMITIDA', pessoasAFrente: 6 });
    expect(tela.variante).toBe('fila');
    expect(tela.titulo).toBe('Faltam 6 pessoas antes de você.');
    expect(tela.estimativa).toBe('Estimativa: 15 a 20 min.');
  });

  it('perto da vez pede para ficar perto da recepção, no singular quando é 1', () => {
    expect(telaDaSenha({ ...base, estado: 'EMITIDA', pessoasAFrente: 1 }).titulo).toBe(
      'Falta 1 pessoa. Fique perto da recepção.',
    );
    expect(telaDaSenha({ ...base, estado: 'EMITIDA', pessoasAFrente: 0 }).titulo).toContain('próxima');
  });

  it('chamada mostra o guichê e acende a vez', () => {
    const tela = telaDaSenha({ ...base, estado: 'CHAMADA', guiche: 2, chamadas: 1, pessoasAFrente: 0 });
    expect(tela.variante).toBe('chamada');
    expect(tela.vez).toBe(true);
    expect(tela.titulo).toContain('guichê 2');
  });

  it('chamada de novo conta as vezes', () => {
    expect(telaDaSenha({ ...base, estado: 'CHAMADA', guiche: 2, chamadas: 2, pessoasAFrente: 0 }).estimativa).toBe(
      'Chamada 2 vezes.',
    );
  });

  it('estados finais têm texto próprio', () => {
    expect(telaDaSenha({ ...base, estado: 'AUSENTE', pessoasAFrente: 0 }).variante).toBe('ausente');
    expect(telaDaSenha({ ...base, estado: 'FINALIZADA', pessoasAFrente: 0 }).variante).toBe('finalizada');
    expect(telaDaSenha({ ...base, estado: 'CANCELADA', pessoasAFrente: 0 }).variante).toBe('cancelada');
  });
});
