import { useEffect } from 'react';

/** Título da aba por página (o site é uma SPA). Sem título, não mexe (telas embutidas na demonstração). */
export function usarTitulo(titulo) {
  useEffect(() => {
    if (titulo) document.title = titulo;
  }, [titulo]);
}
