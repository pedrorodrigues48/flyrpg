import { expect, test } from '@playwright/test'
import { certo, chamar, entrarComo, novaPessoa, novoPersonagem } from './apoio'

test('criar um personagem passo a passo, do zero à ficha', async ({ page, request }) => {
  await entrarComo(page, await novaPessoa(request, 'Lia'))
  await page.goto('/personagens/novo')
  const continuar = page.getByRole('button', { name: 'Continuar' })
  const escolher = async (nome: string) => {
    await page.getByLabel('Buscar', { exact: true }).fill(nome)
    await page.getByRole('button', { name: new RegExp(`^${nome}`) }).first().click()
    await expect(page.getByText(`Escolha: ${nome}`)).toBeVisible()
    await continuar.click()
  }

  await escolher('Anão da Colina')
  await page.getByRole('radio', { name: /^Guerreiro/ }).check()
  await continuar.click()
  await escolher('Acólito')
  for (const [atributo, valor] of Object.entries({ Força: '15', Constituição: '14', Sabedoria: '13', Carisma: '12', Destreza: '10', Inteligência: '8' })) {
    await page.getByLabel(`Valor de ${atributo}`).selectOption({ label: valor })
  }
  // A ficha ao lado já mostra os números que a API calculou
  await expect(page.getByRole('region', { name: 'Como está ficando' })).toContainText(/14\s*PV|PV\s*14/)
  await continuar.click()
  await page.getByRole('checkbox', { name: 'Atletismo' }).check()
  await page.getByRole('checkbox', { name: 'Percepção' }).check()
  await continuar.click()
  // Falta responder as escolhas do equipamento: não dá para seguir sem elas
  await expect(continuar).toBeDisabled()
  await page.getByRole('checkbox', { name: /Começar com o equipamento/ }).uncheck()
  await continuar.click()
  await page.getByLabel('Nome do personagem').fill('Borin')
  await page.getByRole('button', { name: 'Criar personagem' }).click()

  await expect(page).toHaveURL(/\/personagens\/\d+$/)
  await expect(page.getByRole('heading', { name: 'Borin' })).toBeVisible()
  // 10 do d10, +3 de Constituição (14 + 2 da raça) e +1 da Tenacidade Anã
  await expect(page.getByRole('button', { name: /pontos de vida atuais/ })).toHaveText('14')
})

test('o diário salva sozinho', async ({ page, request }) => {
  const lia = await novaPessoa(request, 'Lia')
  const id = await novoPersonagem(request, lia, 'Borin')
  await entrarComo(page, lia)
  await page.goto(`/personagens/${id}/diario`)
  await page.getByRole('button', { name: 'Nova anotação' }).click()
  await page.getByLabel('Título').fill('A mina')
  await page.getByLabel('Texto').fill('O anão mentiu sobre a chave.')
  await expect
    .poll(async () => JSON.stringify(await certo(chamar(request, lia, 'GET', `/personagens/${id}/diario`))))
    .toContain('O anão mentiu sobre a chave.')
  await page.reload()
  await page.getByRole('button', { name: /A mina/ }).click()
  await expect(page.getByLabel('Texto')).toHaveValue('O anão mentiu sobre a chave.')
})
