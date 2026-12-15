import { defineConfig } from 'vite';
import { resolve } from 'node:path';

const pagina = (caminho) => resolve(import.meta.dirname, caminho);

export default defineConfig({
  server: { port: 5173, strictPort: true },
  preview: { port: 4173, strictPort: true },
  build: {
    rollupOptions: {
      input: {
        inicio: pagina('index.html'),
        nossaHistoria: pagina('nossa-historia/nossa-historia.html'),
        acompanhar: pagina('acompanhar/acompanhar.html'),
        totem: pagina('totem/totem.html'),
        tv: pagina('tv/tv.html'),
        guiche: pagina('guiche/guiche.html'),
        esboco: pagina('esboco/esboco.html'),
      },
    },
  },
});
