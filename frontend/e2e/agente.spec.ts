import { expect, test } from '@playwright/test'
import { certo, chamar, entrarComo, novaPessoa, novoAgente } from './apoio'

test('criar um agente passo a passo, com a ficha do lado', async ({ page, request }) => {
  await entrarComo(page, await novaPessoa(request, 'Lia'))
  await page.goto('/op/personagens/novo')
  const continuar = page.getByRole('button', { name: 'Continuar' })
  await continuar.click()

  // Faltam pontos: não dá para seguir
  await expect(continuar).toBeDisabled()
  for (const nome of ['Força', 'Força', 'Agilidade', 'Vigor']) await page.getByRole('button', { name: `Aumentar ${nome}` }).click()
  await expect(page.getByText('Todos os pontos no lugar.')).toBeVisible()
  await continuar.click()

  await page.getByLabel('Buscar', { exact: true }).fill('Militar')
  await page.getByRole('button', { name: /^Militar/ }).first().click()
  await page.getByRole('button', { name: 'Escolher Militar' }).click()
  await continuar.click()
  await page.getByRole('radio', { name: /Combatente/ }).check()
  // 20 do combatente mais o Vigor 2
  await expect(page.getByRole('complementary', { name: 'A ficha até aqui' })).toContainText('22')
  await continuar.click()
  for (const pericia of ['Luta', 'Fortitude', 'Atletismo', 'Iniciativa']) await page.getByRole('checkbox', { name: new RegExp(`^${pericia}`) }).check()
  await continuar.click()
  await page.getByLabel('Buscar', { exact: true }).fill('machado')
  await page.getByRole('button', { name: /^Machado/ }).first().click()
  await page.getByRole('button', { name: 'Levar Machado', exact: true }).click()
  await continuar.click()
  await page.getByLabel('Nome do agente').fill('Teresa')
  await page.getByRole('button', { name: 'Criar agente' }).click()

  await expect(page).toHaveURL(/\/op\/personagens\/\d+$/)
  await expect(page.getByRole('heading', { name: 'Teresa' })).toBeVisible()
})

test('a perícia rola com um toque e mostra todos os dados; o ataque traz o dano', async ({ page, request }) => {
  const lia = await novaPessoa(request, 'Lia')
  const id = await novoAgente(request, lia, 'especialista')
  await entrarComo(page, lia)
  await page.goto(`/op/personagens/${id}`)
  await page.getByRole('button', { name: /^Investigação/ }).click()
  const dados = page.getByRole('region', { name: 'Dados' })
  await expect(dados.getByRole('heading', { name: 'Investigação' })).toBeVisible()
  // Intelecto 3: três d20, e só um vale
  await expect(dados.getByText('não valeu')).toHaveCount(2)
  await expect(dados.getByText(/3d20\+7, fica o maior/)).toBeVisible()

  await page.getByRole('link', { name: 'Combate' }).click()
  await page.getByRole('button', { name: /^Revólver/ }).click()
  await expect(page.getByText(/Acerto \d+, dano \d+ de balístico/i)).toBeVisible()
})

test('a Vida cai, o NEX sobe e volta, e um personagem não abre no sistema errado', async ({ page, request }) => {
  const lia = await novaPessoa(request, 'Lia')
  const id = await novoAgente(request, lia, 'combatente')
  await entrarComo(page, lia)
  await page.goto(`/dnd5e/personagens/${id}`)
  await expect(page).toHaveURL(new RegExp(`/op/personagens/${id}$`))
  await page.getByRole('button', { name: 'Sofrer 5 de dano' }).click()
  await expect.poll(async () => ((await certo(chamar(request, lia, 'GET', `/op/agentes/${id}`))) as { escolhas: { recursos: { pv: number } } }).escolhas.recursos.pv).toBe(17)

  await page.getByRole('button', { name: /Subir/ }).click()
  await page.getByRole('button', { name: /^Aniquilador/ }).first().click()
  await page.getByRole('button', { name: 'Escolher Aniquilador' }).click()
  await page.getByRole('dialog').getByRole('button', { name: 'Subir para 10%' }).click()
  await page.getByRole('button', { name: 'Voltar para a ficha' }).click()
  await expect(page.getByText('NEX 10%').first()).toBeVisible()
})

test('o item que falta se cria ali mesmo, muda a ficha e só a dona vê', async ({ page, request }) => {
  const lia = await novaPessoa(request, 'Lia')
  const id = await novoAgente(request, lia, 'combatente')
  const limite = async () => ((await certo(chamar(request, lia, 'GET', `/op/agentes/${id}`))) as { ficha: { carga: { limite: number } } }).ficha.carga.limite
  const antes = await limite()
  await entrarComo(page, lia)
  await page.goto(`/op/personagens/${id}/inventario`)
  await page.getByRole('button', { name: 'Pôr na mochila' }).click()
  await page.getByRole('button', { name: 'Criar item' }).click()
  await page.getByLabel('Nome', { exact: true }).fill('Colete de Bolsos')
  await page.getByRole('combobox', { name: 'O que é' }).selectOption('Acessório')
  await page.getByRole('button', { name: 'Somar um efeito' }).click()
  await page.getByRole('combobox', { name: 'Efeito' }).selectOption('Espaços para carregar')
  await page.getByLabel('Quanto', { exact: true }).fill('4')
  await page.getByRole('button', { name: 'Salvar item' }).click()

  // A lista volta com o item aberto, já no catálogo
  await page.getByRole('button', { name: 'Pôr Colete de Bolsos na mochila' }).click()
  await page.getByRole('checkbox', { name: 'Colete de Bolsos em uso' }).check()
  await expect.poll(limite).toBe(antes + 4)

  const nina = await novaPessoa(request, 'Nina')
  const { proprios } = (await certo(chamar(request, nina, 'GET', '/op/catalogo'))) as { proprios: unknown[] }
  expect(proprios).toEqual([])
})

test('a ficha do agente abre sem internet', async ({ page, context, request }) => {
  const lia = await novaPessoa(request, 'Lia')
  const id = await novoAgente(request, lia, 'ocultista')
  await certo(chamar(request, lia, 'POST', `/personagens/${id}/diario`, { titulo: 'O porto', texto: 'O relógio parou.' }))
  await entrarComo(page, lia)
  await page.evaluate(() => navigator.serviceWorker.ready)
  await page.goto(`/op/personagens/${id}`)
  await expect(page.getByRole('heading', { name: 'Ocultista', exact: true })).toBeVisible()
  await expect.poll(() => page.evaluate(async () => (await (await caches.open('flyrpg-ficha')).keys()).map((p) => new URL(p.url).pathname)), { timeout: 15_000 })
    .toEqual(expect.arrayContaining([`/api/personagens/${id}/diario`, '/api/op/catalogo']))

  await context.setOffline(true)
  await page.goto(`/op/personagens/${id}`)
  await expect(page.getByText(/cópia guardada neste aparelho/)).toBeVisible()
  for (const aba of ['Combate', 'Poderes', 'Rituais', 'Inventário']) {
    await page.getByRole('link', { name: aba, exact: true }).click()
    await expect(page.getByText('ainda não está guardada')).toHaveCount(0)
  }
  await page.getByRole('link', { name: 'Diário', exact: true }).click()
  await expect(page.getByRole('button', { name: /O porto/ })).toBeVisible()
})
