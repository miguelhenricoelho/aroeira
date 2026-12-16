import { describe, expect, it } from 'vitest';
import { textoDaFaixa, textoDoHorario } from './horario.js';

const HOJE = new Date(2026, 11, 15, 20, 0); // terça, 15/12/2026, 20h

describe('texto do horário', () => {
  it('aberto mostra a hora de fechar', () => {
    expect(textoDoHorario({ estado: 'ABERTO', fechaAs: '2026-12-15T17:00:00' }, HOJE)).toBe(
      'Aberto agora · fecha às 17h',
    );
  });

  it('pico avisa do movimento', () => {
    expect(textoDoHorario({ estado: 'PICO', fechaAs: '2026-12-15T17:00:00' }, HOJE)).toContain('maior movimento');
  });

  it('fechado à noite abre amanhã', () => {
    expect(textoDoHorario({ estado: 'FECHADO', proximaAbertura: '2026-12-16T06:00:00' }, HOJE)).toBe(
      'Fechado agora · Abre amanhã às 6h',
    );
  });

  it('fechado no sábado à tarde abre segunda', () => {
    const sabado = new Date(2026, 11, 19, 14, 0);
    expect(textoDoHorario({ estado: 'FECHADO', proximaAbertura: '2026-12-21T06:00:00' }, sabado)).toBe(
      'Fechado agora · Abre segunda às 6h',
    );
  });

  it('fechado de madrugada abre hoje', () => {
    const madrugada = new Date(2026, 11, 16, 4, 30);
    expect(textoDoHorario({ estado: 'FECHADO', proximaAbertura: '2026-12-16T06:00:00' }, madrugada)).toBe(
      'Fechado agora · Abre hoje às 6h',
    );
  });
});

describe('faixa de espera', () => {
  it('formata as três formas', () => {
    expect(textoDaFaixa({ minimo: 0, maximo: 0 })).toBe('agora');
    expect(textoDaFaixa({ minimo: 0, maximo: 5 })).toBe('até 5 min');
    expect(textoDaFaixa({ minimo: 15, maximo: 30 })).toBe('15–30 min');
  });
});
