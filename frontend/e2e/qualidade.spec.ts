import { devices, expect, test, type Page } from '@playwright/test'
import { certo, chamar, entrarComo, novaMesa, novaMesaDoOp, novoAgente, novaPessoa, novoPersonagem } from './apoio'

const { viewport, userAgent, deviceScaleFactor, isMobile, hasTouch } = devices['iPhone 13']

/** O que passa da largura da tela obriga a rolar de lado. */
const sobraDeLado = (pagina: Page) => pagina.evaluate(() => document.documentElement.scrollWidth - document.documentElement.clientWidth)

test('teclado: rola o dado, troca o modo e muda o PV', async ({ page, request }) => {
  const pessoa = await novaPessoa(request, 'Lia')
  const id = await novoPersonagem(request, pessoa, 'Borin')
  await entrarComo(page, pessoa)
  await page.goto(`/personagens/${id}`)
  const pv = page.getByRole('button', { name: /pontos de vida atuais/ })
  const antes = parseInt((await pv.textContent())!)

  await page.keyboard.press('v')
  await expect(page.getByRole('radio', { name: 'Vantagem', exact: true })).toBeChecked()
  await page.keyboard.press('6')
  await expect(page.getByText('Últimas rolagens')).toBeVisible()
  await page.keyboard.press('[')
  await expect(pv).toHaveText(String(antes - 5))
  await page.keyboard.press('+')
  await expect(pv).toHaveText(String(antes - 4))
})

test('a noite e a letra maior continuam depois de recarregar', async ({ page, request }) => {
  await entrarComo(page, await novaPessoa(request, 'Lia'))
  await page.goto('/conta')
  const fundo = () => page.evaluate(() => getComputedStyle(document.body).backgroundColor)
  const dia = await fundo()
  await page.getByRole('button', { name: 'Noite', exact: true }).click()
  await page.getByRole('button', { name: 'Maior' }).click()
  await page.reload()
  await expect(page.getByRole('button', { name: 'Maior' })).toHaveAttribute('aria-pressed', 'true')
  expect(await fundo()).not.toBe(dia)
  expect(await page.evaluate(() => getComputedStyle(document.documentElement).fontSize)).toBe('20px')
})

for (const [aparelho, width] of [['num tablet em pé', 768], ['num celular', 390]] as const) {
  test(`${aparelho}, o topo mostra inteiros o sistema e a pessoa`, async ({ page, request }) => {
    await page.setViewportSize({ width, height: 844 })
    await entrarComo(page, await novaPessoa(request, 'Marina'))
    for (const letra of ['normal', 'maior']) {
      await page.evaluate((l) => localStorage.setItem('flyrpg.aparencia', JSON.stringify({ letra: l })), letra)
      for (const inicio of ['/dnd5e', '/op']) {
        await page.goto(inicio)
        const topo = page.getByRole('banner')
        for (const nome of [topo.getByRole('link', { name: /trocar de sistema/ }), topo.getByText('Marina')]) {
          await expect(nome).toBeVisible()
          expect(await nome.evaluate((n) => n.scrollWidth - n.clientWidth), `${inicio}, letra ${letra}`).toBeLessThanOrEqual(0)
        }
      }
    }
  })
}

test.describe('no celular', () => {
  test.use({ viewport, userAgent, deviceScaleFactor, isMobile, hasTouch })

  for (const letra of ['normal', 'maior']) {
    test(`nenhuma tela rola de lado, com a letra ${letra}`, async ({ page, request }) => {
      const mesa = await novaMesa(request)
      const maga = await novoPersonagem(request, mesa.jogador, 'Elara', 'mago')
      await certo(chamar(request, mesa.mestre, 'PUT', `/campanhas/${mesa.campanhaId}/agenda`, { horarios: [{ dia: 'FRIDAY', periodo: 'NOITE' }] }))
      const campanha = `/campanhas/${mesa.campanhaId}`
      const ficha = `/personagens/${maga}`
      await page.addInitScript((l) => localStorage.setItem('flyrpg.aparencia', JSON.stringify({ letra: l })), letra)
      const largas: string[] = []
      for (const [pessoa, telas] of [
        [mesa.jogador, ['/', '/conta', '/dados', '/ferramentas', '/personagens/novo', '/personagens/prontos', ficha, `${ficha}/estado`, `${ficha}/caracteristicas`, `${ficha}/inventario`, `${ficha}/magias`, `${ficha}/diario`, campanha, ...['grupo', 'mundo', 'ajustes'].map((t) => `${campanha}/${t}`)]],
        [mesa.mestre, ['/campanhas', campanha, ...['grupo', 'preparar', 'mundo', 'ajustes', 'bestiario', 'encontros', 'conteudo', 'wiki', 'tesouros', 'calendario', 'lojas'].map((t) => `${campanha}/${t}`)]],
      ] as const) {
        await entrarComo(page, pessoa)
        for (const tela of telas) {
          await page.goto(tela)
          await page.waitForLoadState('networkidle')
          const sobra = await sobraDeLado(page)
          if (sobra > 0) largas.push(`${tela}: ${sobra}px`)
        }
      }
      expect(largas).toEqual([])
    })
  }

  for (const letra of ['normal', 'maior']) {
    test(`nenhuma tela do OP rola de lado, com a letra ${letra}`, async ({ page, request }) => {
      const mesa = await novaMesaDoOp(request)
      const ocultista = await novoAgente(request, mesa.jogador, 'ocultista')
      const campanha = `/op/campanhas/${mesa.campanhaId}`
      const { membros } = (await certo(chamar(request, mesa.mestre, 'GET', `/campanhas/${mesa.campanhaId}`))) as { membros: { id: number; papel: string }[] }
      const membro = membros.find((m) => m.papel === 'JOGADOR')!.id
      const ficha = `/op/personagens/${ocultista}`
      await page.addInitScript((l) => localStorage.setItem('flyrpg.aparencia', JSON.stringify({ letra: l })), letra)
      const largas: string[] = []
      for (const [pessoa, telas] of [
        [mesa.jogador, ['/op', '/op/dados', '/op/ferramentas', '/op/personagens/novo', '/op/personagens/prontos', ficha, ...['combate', 'poderes', 'rituais', 'inventario', 'diario'].map((t) => `${ficha}/${t}`), campanha, ...['grupo', 'mundo', 'ajustes'].map((t) => `${campanha}/${t}`)]],
        [mesa.mestre, ['/op/campanhas', campanha, ...['grupo', 'preparar', 'mundo', 'ajustes', 'bestiario', 'encontros', 'conteudo', 'wiki', 'calendario', `membros/${membro}`].map((t) => `${campanha}/${t}`)]],
      ] as const) {
        await entrarComo(page, pessoa)
        for (const tela of telas) {
          await page.goto(tela)
          await page.waitForLoadState('networkidle')
          const sobra = await sobraDeLado(page)
          if (sobra > 0) largas.push(`${tela}: ${sobra}px`)
        }
      }
      expect(largas).toEqual([])
    })
  }

  test('os dados e a agenda cabem nos seus quadros', async ({ page, request }) => {
    const mesa = await novaMesa(request)
    await entrarComo(page, mesa.jogador)
    await page.goto('/dados')
    for (const nome of ['d4', 'd20', 'd100']) {
      const botao = page.getByRole('button', { name: nome, exact: true })
      expect(await botao.evaluate((b) => b.scrollWidth <= b.clientWidth), nome).toBe(true)
      expect((await botao.boundingBox())!.height).toBeGreaterThanOrEqual(44)
    }
    await page.goto(`/campanhas/${mesa.campanhaId}/grupo`)
    const manha = page.getByRole('rowheader', { name: 'Manhã' })
    await expect(manha).toBeVisible()
    expect(await manha.evaluate((c) => c.scrollWidth <= c.clientWidth)).toBe(true)
  })
})
