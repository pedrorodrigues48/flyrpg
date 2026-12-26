import { expect, test, type Page } from '@playwright/test'
import { certo, chamar, entrarComo, novaPessoa, novoPersonagem } from './apoio'

const guardadas = (pagina: Page) =>
  pagina.evaluate(async () => {
    if (!(await caches.has('flyrpg-ficha'))) return []
    return (await (await caches.open('flyrpg-ficha')).keys()).map((p) => new URL(p.url).pathname)
  })

test('a ficha abre sem internet, só para ler, e some do aparelho ao sair', async ({ page, context, request }) => {
  const pessoa = await novaPessoa(request, 'Lia')
  const id = await novoPersonagem(request, pessoa, 'Elara', 'mago')
  await certo(chamar(request, pessoa, 'POST', `/personagens/${id}/diario`, { titulo: 'A torre', texto: 'A porta abre com sal.' }))

  await entrarComo(page, pessoa)
  await page.evaluate(() => navigator.serviceWorker.ready)
  await page.goto(`/personagens/${id}`)
  await expect(page.getByRole('heading', { name: 'Elara' })).toBeVisible()
  // As abas que não foram abertas também são guardadas
  await expect.poll(() => guardadas(page), { timeout: 15_000 }).toContain(`/api/personagens/${id}/diario`)

  await context.setOffline(true)
  await page.goto(`/personagens/${id}`)
  await expect(page.getByRole('heading', { name: 'Elara' })).toBeVisible()
  await expect(page.getByText(/cópia guardada neste aparelho/)).toBeVisible()
  for (const aba of ['PV e condições', 'Características', 'Inventário', 'Magias']) {
    await page.getByRole('link', { name: aba }).click()
    await expect(page.getByText('ainda não está guardada')).toHaveCount(0)
  }
  await page.getByRole('link', { name: 'Diário' }).click()
  await page.getByRole('button', { name: /A torre/ }).click()
  await expect(page.getByLabel('Texto')).toHaveValue('A porta abre com sal.')

  // Voltou: a faixa some sozinha
  await context.setOffline(false)
  await expect(page.getByText(/cópia guardada/)).toHaveCount(0, { timeout: 15_000 })

  await context.setOffline(true)
  await page.getByRole('button', { name: 'Lia' }).click()
  await page.getByRole('button', { name: 'Sair' }).click()
  await expect(page.getByRole('button', { name: 'Entrar' })).toBeVisible()
  await expect.poll(() => guardadas(page)).toEqual([])
  await page.goto(`/personagens/${id}`)
  await expect(page.getByRole('button', { name: 'Entrar' })).toBeVisible()
})

test('o navegador aceita instalar como app', async ({ page, request }) => {
  await entrarComo(page, await novaPessoa(request, 'Lia'))
  await page.evaluate(() => navigator.serviceWorker.ready)
  const cdp = await page.context().newCDPSession(page)
  const { errors } = await cdp.send('Page.getAppManifest')
  expect(errors).toEqual([])
  const { installabilityErrors } = await cdp.send('Page.getInstallabilityErrors')
  // Os testes rodam em janela anônima, o único motivo que pode sobrar
  expect(installabilityErrors.map((e) => e.errorId).filter((e) => e !== 'in-incognito')).toEqual([])
})
