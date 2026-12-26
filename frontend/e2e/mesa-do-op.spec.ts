import { expect, test, type Browser, type Page } from '@playwright/test'
import { entrarComo, novaMesaDoOp, novaPessoa, novoAgente, type Pessoa } from './apoio'

async function abrirPara(navegador: Browser, pessoa: Pessoa, caminho: string): Promise<Page> {
  const contexto = await navegador.newContext({ baseURL: 'http://localhost:5183', locale: 'pt-BR' })
  const pagina = await contexto.newPage()
  await entrarComo(pagina, pessoa)
  await pagina.goto(caminho)
  return pagina
}

test('a campanha do OP: criar, convidar, e só entra agente', async ({ browser, request }) => {
  const marina = await novaPessoa(request, 'Marina')
  const bia = await novaPessoa(request, 'Bia')
  await novoAgente(request, bia, 'combatente', 'Teresa')

  const mestre = await abrirPara(browser, marina, '/op/campanhas')
  await mestre.getByLabel('Nome da campanha').fill('O Sanatório')
  await mestre.getByRole('button', { name: 'Criar e ser o mestre' }).click()
  await expect(mestre).toHaveURL(/\/op\/campanhas\/\d+$/)
  await mestre.getByRole('navigation', { name: 'Partes da campanha' }).getByRole('link', { name: 'Ajustes' }).click()
  const link = await mestre.getByLabel(/Link de convite/).inputValue()

  const jogadora = await abrirPara(browser, bia, new URL(link).pathname)
  await jogadora.getByLabel('Agente').selectOption({ label: 'Teresa (Combatente, NEX 5%)' })
  await jogadora.getByRole('button', { name: 'Entrar na campanha' }).click()
  await expect(jogadora.getByRole('heading', { name: 'O Sanatório' })).toBeVisible()
  await expect(jogadora.getByRole('link', { name: 'Preparar' })).toHaveCount(0)

  // O que é só do D&D não aparece
  await mestre.getByRole('link', { name: 'Mundo' }).click()
  await expect(mestre.getByRole('link', { name: 'Wiki' })).toBeVisible()
  await expect(mestre.getByRole('link', { name: /Lojas|Tesouros/ })).toHaveCount(0)
  await mestre.context().close()
  await jogadora.context().close()
})

test('o combate do OP: susto, golpe, escudo e NEX para o grupo', async ({ browser, request }) => {
  const mesa = await novaMesaDoOp(request)
  const campanha = `/op/campanhas/${mesa.campanhaId}`
  const mestre = await abrirPara(browser, mesa.mestre, campanha)
  const jogadora = await abrirPara(browser, mesa.jogador, campanha)
  mestre.on('dialog', (d) => void d.accept())

  await mestre.getByLabel('Encontro').selectOption('O corredor')
  await mestre.getByRole('button', { name: 'Começar combate' }).click()
  await jogadora.getByRole('button', { name: 'Rolar iniciativa' }).click()
  const ordem = jogadora.getByRole('list', { name: 'Ordem de iniciativa' })
  await expect(ordem).toContainText('Vulto do Porão')
  // Quem joga não vê a Defesa nem os PV da ameaça
  await expect(ordem).not.toContainText(/Defesa|30/)

  // Ninguém passa numa DT 99: a Sanidade cai
  await mestre.getByRole('button', { name: 'Opções de Vulto do Porão' }).click()
  const acoes = mestre.getByRole('button', { name: 'Ações de Vulto do Porão' })
  if (!(await acoes.isVisible())) await mestre.getByRole('button', { name: 'Opções de Vulto do Porão' }).click()
  await acoes.click()
  await mestre.getByRole('button', { name: 'Rolar o susto de quem vê' }).click()
  const susto = mestre.getByRole('form', { name: 'Resultado de Ver Vulto do Porão' })
  await expect(susto.getByRole('checkbox', { name: /Teresa/ })).toBeChecked()
  await susto.getByRole('button', { name: 'Aplicar o dano' }).click()
  await expect(susto.getByRole('list', { name: 'Dano aplicado' })).toContainText(/Teresa perdeu [1-4] de Sanidade/)
  await susto.getByRole('button', { name: 'Fechar' }).click()

  await mestre.getByRole('button', { name: 'Rolar Mão Fria' }).click()
  const golpe = mestre.getByRole('form', { name: 'Resultado de Mão Fria' })
  await golpe.getByLabel('Dano', { exact: true }).fill('9')
  await golpe.getByRole('checkbox', { name: /Teresa/ }).check()
  await golpe.getByRole('button', { name: 'Aplicar o dano' }).click()
  await expect(ordem).toContainText('13 / 22')

  await mestre.getByRole('button', { name: 'Escudo do Mestre' }).click()
  await expect(mestre.getByRole('region', { name: 'Escudo do Mestre' })).toContainText('13 / 22')

  await mestre.getByRole('link', { name: 'Grupo' }).click()
  await mestre.getByRole('button', { name: 'Dar ao grupo' }).click()
  await expect(mestre.getByText(/Teresa: pode subir até 10%/)).toBeVisible()
  await jogadora.goto(`/op/personagens/${mesa.agenteId}`)
  await expect(jogadora.getByText('O mestre liberou até 10%')).toBeVisible()
  await mestre.context().close()
  await jogadora.context().close()
})
