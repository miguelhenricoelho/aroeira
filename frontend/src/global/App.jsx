import { lazy, Suspense } from 'react';
import { createBrowserRouter, Link, RouterProvider, ScrollRestoration, Outlet } from 'react-router';
import Acompanhar, { EntradaDoAcompanhamento } from '../acompanhar/Acompanhar.jsx';
import Inicio from '../inicio/Inicio.jsx';
import NossaHistoria from '../nossa-historia/NossaHistoria.jsx';
import Privacidade from '../privacidade/Privacidade.jsx';
import LayoutPublico from '../publico/LayoutPublico.jsx';
import { usarTitulo } from '../publico/usarTitulo.js';

// Telas da recepção e da equipe carregam à parte: o site público fica mais leve no celular.
const Admin = lazy(() => import('../admin/Admin.jsx'));
const Demo = lazy(() => import('../demo/Demo.jsx'));
const Entrada = lazy(() => import('../entrada/Entrada.jsx'));
const LayoutEquipe = lazy(() => import('../entrada/LayoutEquipe.jsx'));
const GuicheDaEquipe = lazy(() => import('../guiche/GuicheDaEquipe.jsx'));
const Totem = lazy(() => import('../totem/Totem.jsx'));
const Tv = lazy(() => import('../tv/Tv.jsx'));

function Raiz() {
  return (
    <>
      <ScrollRestoration />
      <Suspense fallback={<p className="carregando-pagina">Carregando…</p>}>
        <Outlet />
      </Suspense>
    </>
  );
}

function NaoEncontrada() {
  usarTitulo('Página não encontrada · Aroeira');
  return (
    <main className="container nao-encontrada">
      <h1>Esta página não existe.</h1>
      <p>Confira o endereço ou volte para o início.</p>
      <Link className="botao botao--primario" to="/">
        Ir para o início
      </Link>
    </main>
  );
}

const rotas = createBrowserRouter([
  {
    element: <Raiz />,
    children: [
      {
        element: <LayoutPublico />,
        children: [
          { path: '/', element: <Inicio /> },
          { path: '/nossa-historia', element: <NossaHistoria /> },
          { path: '/acompanhar', element: <EntradaDoAcompanhamento /> },
          { path: '/s/:token', element: <Acompanhar /> },
          { path: '/privacidade', element: <Privacidade /> },
          { path: '*', element: <NaoEncontrada /> },
        ],
      },
      { path: '/totem', element: <Totem /> },
      { path: '/tv', element: <Tv /> },
      { path: '/demo', element: <Demo /> },
      { path: '/equipe', element: <Entrada /> },
      {
        element: <LayoutEquipe />,
        children: [{ path: '/equipe/guiche', element: <GuicheDaEquipe /> }],
      },
      {
        element: <LayoutEquipe somenteAdmin />,
        children: [{ path: '/equipe/admin', element: <Admin /> }],
      },
    ],
  },
]);

export default function App() {
  return <RouterProvider router={rotas} />;
}
