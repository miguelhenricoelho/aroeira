// Caminho completo, com o back em Java e o PostgreSQL de verdade:
// site → totem → celular → entrada da equipe → guichê → TV → celular muda sozinho → administração → demonstração.
import { expect, test } from '@playwright/test';
import { mkdirSync } from 'node:fs';

const PRINTS = 'e2e/prints';
const AREA = process.env.AROEIRA_SENHA_DA_AREA;
const ADMIN = process.env.AROEIRA_ADMIN_EMAIL;
const SENHA_ADMIN = process.env.AROEIRA_ADMIN_SENHA;
const CELULAR = { width: 360, height: 780 };
const DESKTOP = { width: 1440, height: 900 };

mkdirSync(PRINTS, { recursive: true });

test.describe.configure({ mode: 'serial' });

/**
 * Falha o teste se a página tiver erro de JavaScript ou pedido que deu 5xx.
 * Respostas 4xx esperadas (como a renovação de sessão sem cookie) não contam.
 */
function vigiar(pagina) {
  const problemas = [];
  pagina.on('pageerror', (erro) => problemas.push(`erro na página: ${erro.message}`));
  pagina.on('console', (mensagem) => {
    const texto = mensagem.text();
    if (mensagem.type() === 'error' && !texto.startsWith('Failed to load resource')) {
      problemas.push(`console: ${texto}`);
    }
  });
  pagina.on('response', (resposta) => {
    if (resposta.status() >= 500) problemas.push(`${resposta.status()} ${resposta.url()}`);
  });
  return problemas;
}

async function print(pagina, nome, { inteira = false } = {}) {
  await pagina.waitForTimeout(400);
  await pagina.screenshot({ path: `${PRINTS}/${nome}.jpg`, type: 'jpeg', quality: 70, fullPage: inteira });
}

let token;
let codigo;

test('site público mostra a recepção agora', async ({ browser }) => {
  for (const [tamanho, viewport] of [
    ['1440', DESKTOP],
    ['360', CELULAR],
  ]) {
    const contexto = await browser.newContext({ viewport });
    const pagina = await contexto.newPage();
    const problemas = vigiar(pagina);
    await pagina.goto('/');
    await expect(pagina.getByRole('heading', { level: 1, name: 'Na Aroeira, você sabe quanto falta.' })).toBeVisible();
    await expect(pagina.getByText('pessoas esperando')).toBeVisible();
    await expect(pagina.locator('.agora__numeros dd').first()).toHaveText(/^\d+$/);
    await print(pagina, `01-inicio-${tamanho}`, { inteira: true });
    await pagina.goto('/nossa-historia');
    await expect(pagina.getByRole('heading', { level: 1 })).toHaveText('Começou em frente a uma aroeira.');
    await print(pagina, `02-historia-${tamanho}`);
    expect(problemas).toEqual([]);
    await contexto.close();
  }
});

test('totem emite a senha com QR e código', async ({ browser }) => {
  const contexto = await browser.newContext({ viewport: { width: 1080, height: 1920 } });
  const pagina = await contexto.newPage();
  await pagina.addInitScript(() => {
    window.print = () => {};
  });
  const problemas = vigiar(pagina);
  await pagina.goto('/totem');
  await pagina.getByRole('button', { name: /Coleta de sangue/ }).click();
  await pagina.getByRole('button', { name: /Continuar/ }).click();
  await print(pagina, '03-totem-atendimento');
  await pagina.getByRole('button', { name: /^Normal/ }).click();

  const titulo = pagina.locator('#senha-titulo');
  await expect(titulo).toHaveText(/^N\d{3}$/);
  codigo = (await titulo.textContent()).trim();
  const curto = (await pagina.locator('.totem__qr-codigo .numero').textContent()).trim();
  await expect(pagina.locator('.totem__qr-imagem svg.qr')).toBeVisible();
  await print(pagina, '04-totem-senha');
  expect(problemas).toEqual([]);
  await contexto.close();

  // Quem não tem o QR digita a senha e o código impressos.
  const celular = await browser.newContext({ viewport: CELULAR });
  const pagCelular = await celular.newPage();
  await pagCelular.goto('/acompanhar');
  await pagCelular.getByLabel('Senha', { exact: true }).fill(codigo);
  await pagCelular.getByLabel('Código do ticket').fill(curto);
  await pagCelular.getByRole('button', { name: 'Acompanhar' }).click();
  await expect(pagCelular).toHaveURL(/\/s\/[A-Za-z0-9_-]{22}$/);
  token = pagCelular.url().split('/s/')[1];
  await expect(pagCelular.locator('.senha__codigo')).toHaveText(codigo);
  await print(pagCelular, '05-celular-na-fila');
  await celular.close();
});

test('guichê chama, a TV e o celular mudam na hora', async ({ browser }) => {
  // Celular aberto esperando.
  const celular = await browser.newContext({ viewport: CELULAR });
  const pagCelular = await celular.newPage();
  await pagCelular.goto(`/s/${token}`);
  await expect(pagCelular.locator('.senha__codigo')).toHaveText(codigo);

  // TV aberta.
  const tv = await browser.newContext({ viewport: { width: 1920, height: 1080 } });
  const pagTv = await tv.newPage();
  const problemasTv = vigiar(pagTv);
  await pagTv.goto('/tv');
  await expect(pagTv.getByRole('heading', { name: 'Chamando agora' })).toBeVisible();

  // Equipe entra com as duas senhas e chama no guichê 2.
  const equipe = await browser.newContext({ viewport: DESKTOP });
  const pagEquipe = await equipe.newPage();
  const problemasEquipe = vigiar(pagEquipe);
  await pagEquipe.goto('/equipe');
  await pagEquipe.getByLabel('Senha da área').fill(AREA);
  await print(pagEquipe, '06-equipe-area');
  await pagEquipe.getByRole('button', { name: 'Continuar' }).click();
  await pagEquipe.getByLabel('E-mail').fill(ADMIN);
  await pagEquipe.getByLabel('Senha', { exact: true }).fill(SENHA_ADMIN);
  await pagEquipe.getByRole('button', { name: 'Entrar' }).click();
  await expect(pagEquipe.getByRole('heading', { name: 'Em qual guichê você está?' })).toBeVisible();
  await pagEquipe.getByRole('button', { name: /^2/ }).click();
  await pagEquipe.getByRole('button', { name: /Chamar próxima/ }).click();
  await expect(pagEquipe.locator('.guiche__senha')).toHaveText(codigo);
  await print(pagEquipe, '07-guiche-chamada');

  // A TV recebe pelo WebSocket, sem recarregar.
  await expect(pagTv.locator('.tv__senha')).toContainText(codigo);
  await expect(pagTv.locator('.tv__guiche-numero')).toHaveText('2');
  await print(pagTv, '08-tv-chamada');

  // O celular também, sem recarregar.
  await expect(pagCelular.getByRole('heading', { level: 1 })).toContainText('guichê 2');
  await print(pagCelular, '09-celular-sua-vez');

  // Atalhos do teclado: I inicia, F finaliza.
  await pagEquipe.keyboard.press('i');
  await expect(pagEquipe.locator('.guiche__estado')).toHaveText('Em atendimento');
  await pagEquipe.keyboard.press('f');
  await expect(pagEquipe.getByText('Nenhuma senha neste guichê.')).toBeVisible();
  await expect(pagCelular.getByRole('heading', { level: 1 })).toHaveText('Atendimento concluído.');

  // Administração mostra a senha nos números do período.
  await pagEquipe.getByRole('link', { name: 'Administração' }).click();
  await expect(pagEquipe.getByRole('heading', { name: 'Relatórios' })).toBeVisible();
  await expect(pagEquipe.locator('.admin__numeros dd').first()).not.toHaveText('0');
  await print(pagEquipe, '10-admin', { inteira: true });

  expect(problemasTv).toEqual([]);
  expect(problemasEquipe).toEqual([]);
  await Promise.all([celular.close(), tv.close(), equipe.close()]);
});

test('demonstração funciona sem login e não mexe na clínica real', async ({ browser }) => {
  const contexto = await browser.newContext({ viewport: DESKTOP });
  const pagina = await contexto.newPage();
  await pagina.addInitScript(() => {
    window.print = () => {};
  });
  const problemas = vigiar(pagina);
  await pagina.goto('/demo');
  await pagina.getByRole('button', { name: 'Recomeçar do zero' }).click();
  await pagina.getByRole('button', { name: 'Simular o pico das 6h' }).click();
  await expect(pagina.getByText('Chegaram 25 pessoas de uma vez')).toBeVisible();
  await pagina.getByRole('button', { name: /Chamar próxima/ }).click();
  await expect(pagina.locator('.demo__guiche .guiche__senha')).toHaveText(/^[NP]\d{3}$/);
  const chamada = (await pagina.locator('.demo__guiche .guiche__senha').textContent()).trim();
  await expect(pagina.locator('.tv__senha')).toContainText(chamada);
  await print(pagina, '11-demo', { inteira: true });
  expect(problemas).toEqual([]);

  // A clínica real continua só com a senha do teste anterior.
  const situacao = await (await pagina.request.get('/api/publico/aroeira/situacao')).json();
  expect(situacao.aguardandoNormal + situacao.aguardandoPreferencial).toBe(0);
  await contexto.close();
});

test('celular em 360 px não tem rolagem lateral', async ({ browser }) => {
  const contexto = await browser.newContext({ viewport: CELULAR });
  const pagina = await contexto.newPage();
  for (const caminho of ['/', '/nossa-historia', '/acompanhar', `/s/${token}`, '/privacidade', '/demo', '/equipe']) {
    await pagina.goto(caminho);
    await pagina.waitForTimeout(300);
    const sobra = await pagina.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);
    expect(sobra, `rolagem lateral em ${caminho}`).toBeLessThanOrEqual(0);
  }
  await print(pagina, '12-equipe-360');
  await contexto.close();
});
