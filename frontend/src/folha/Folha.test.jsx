import { render } from '@testing-library/react';
import { describe, expect, it } from 'vitest';
import Folha, { FOLIOLOS_NA_FOLHA, foliolosDaFolha } from './Folha.jsx';

describe('a folha da vez', () => {
  it('tem 10 folíolos, um por pessoa à frente', () => {
    expect(FOLIOLOS_NA_FOLHA).toBe(10);
    expect(foliolosDaFolha(0)).toHaveLength(10);
  });

  it('enche um folíolo por pessoa, até 10', () => {
    const cheios = (aFrente) => foliolosDaFolha(aFrente).filter((foliolo) => foliolo.estado === 'cheio').length;
    expect(cheios(0)).toBe(0);
    expect(cheios(4)).toBe(4);
    expect(cheios(25)).toBe(10);
  });

  it('o folíolo da ponta acende na sua vez', () => {
    const { container, rerender } = render(<Folha aFrente={3} />);
    expect(container.querySelector('.folha__voce').dataset.estado).toBe('espera');
    rerender(<Folha aFrente={0} vez />);
    expect(container.querySelector('.folha__voce').dataset.estado).toBe('vez');
  });

  it('fica fora da árvore de acessibilidade (o texto ao lado já diz quanto falta)', () => {
    const { container } = render(<Folha aFrente={2} />);
    expect(container.querySelector('svg').getAttribute('aria-hidden')).toBe('true');
  });
});
