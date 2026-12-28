import { expect, test, type Browser, type Page } from '@playwright/test'
import { certo, chamar, entrarComo, novaMesa, novaPessoa, novoPersonagem, type Pessoa } from './apoio'

/** Cada pessoa no seu navegador, já com a mesa aberta. */
async function abrirPara(navegador: Browser, pessoa: Pessoa, caminho: string): Promise<Page> {
  const contexto = await navegador.newContext({ baseURL: 'http://localhost:5183', locale: 'pt-BR' })
  const pagina = await contexto.newPage()
  await entrarComo(pagina, pessoa)
  await pagina.goto(caminho)
  return pagina
}

test('o mestre cria a campanha e o jogador entra pelo convite', async ({ browser, request }) => {
  const marina = await novaPessoa(request, 'Marina')
  const caio = await novaPessoa(request, 'Caio')
  await novoPersonagem(request, caio, 'Borin')

  const mestre = await abrirPara(browser, marina, '/campanhas')
  await mestre.getByLabel('Nome da campanha').fill('A Mina Perdida')
  await mestre.getByRole('button', { name: 'Criar e ser o mestre' }).click()
  await expect(mestre.getByRole('link', { name: 'Preparar' })).toBeVisible()
  await mestre.getByRole('navigation', { name: 'Partes da campanha' }).getByRole('link', { name: 'Ajustes' }).click()
  const link = await mestre.getByLabel(/Link de convite/).inputValue()

  const jogador = await abrirPara(browser, caio, new URL(link).pathname)
  await jogador.getByLabel('Personagem').selectOption({ label: 'Borin (guerreiro de nível 1)' })
  await jogador.getByRole('button', { name: 'Entrar na campanha' }).click()
  await expect(jogador.getByRole('heading', { name: 'A Mina Perdida' })).toBeVisible()
  // O que é só do mestre não aparece para ele
  await expect(jogador.getByRole('link', { name: 'Preparar' })).toHaveCount(0)
  await jogador.getByRole('link', { name: 'Mundo' }).click()
  await expect(jogador.getByRole('link', { name: /Wiki/ })).toBeVisible()
  await expect(jogador.getByRole('link', { name: /Bestiário/ })).toHaveCount(0)
  await jogador.getByRole('link', { name: 'Ajustes' }).click()
  await expect(jogador.getByRole('button', { name: 'Sair da campanha' })).toBeVisible()
  await expect(jogador.getByRole('button', { name: 'Apagar campanha' })).toHaveCount(0)

  await mestre.getByRole('link', { name: 'Grupo' }).click()
  await mestre.reload()
  await expect(mestre.getByText('Borin').first()).toBeVisible()
  await mestre.context().close()
  await jogador.context().close()
})

test('ao vivo: chat, rolagem e handout chegam na hora, e quem sai para de ouvir', async ({ browser, request }) => {
  const mesa = await novaMesa(request)
  const campanha = `/campanhas/${mesa.campanhaId}`
  const mestre = await abrirPara(browser, mesa.mestre, campanha)
  const jogador = await abrirPara(browser, mesa.jogador, campanha)
  // Sai da mesa e volta: a conexão escutada precisa ser a da página que fica, e não a de uma que já foi embora
  await jogador.goto('/conta')
  const conexao = jogador.waitForEvent('websocket')
  await jogador.goto(campanha)
  const fechou = (await conexao).waitForEvent('close', { timeout: 30_000 })

  await jogador.getByLabel('Mensagem').fill('Abro a porta devagar.')
  await jogador.getByRole('button', { name: 'Enviar' }).click()
  await expect(mestre.getByText('Abro a porta devagar.')).toBeVisible()

  const rolagens = mestre.getByRole('region', { name: /olagens/ })
  await rolagens.getByText('Escrever a rolagem').click()
  await rolagens.getByLabel('Dados', { exact: true }).fill('1d20+3')
  await rolagens.getByLabel('Para quê').fill('Escutar atrás da porta')
  await rolagens.getByRole('button', { name: 'Rolar na mesa' }).click()
  await expect(jogador.getByText('Escutar atrás da porta').first()).toBeVisible()

  await mestre.getByRole('link', { name: 'Preparar' }).click()
  await jogador.getByRole('link', { name: 'Mundo' }).click()
  const handouts = mestre.getByRole('region', { name: 'Handouts' })
  await handouts.getByLabel('Título').fill('Carta queimada')
  await handouts.getByLabel('Texto').fill('Encontre-me na ponte.')
  await handouts.getByRole('button', { name: 'Criar handout' }).click()
  await expect(handouts.getByText('Escondido')).toBeVisible()
  await expect(jogador.getByText('Carta queimada')).toHaveCount(0)
  await handouts.getByRole('button', { name: 'Revelar' }).click()
  await expect(jogador.getByText('Encontre-me na ponte.')).toHaveCount(0)
  await jogador.getByRole('button', { name: 'Abrir Carta queimada' }).click()
  await expect(jogador.getByText('Encontre-me na ponte.')).toBeVisible()

  mestre.on('dialog', (d) => void d.accept())
  await mestre.getByRole('link', { name: 'Grupo' }).click()
  await mestre.getByRole('button', { name: 'Remover' }).click()
  await fechou
  await mestre.context().close()
  await jogador.context().close()
})

test('combate: iniciativa, dano que aparece na ficha do jogador e fim', async ({ browser, request }) => {
  const mesa = await novaMesa(request)
  const campanha = `/campanhas/${mesa.campanhaId}`
  const mestre = await abrirPara(browser, mesa.mestre, campanha)
  const jogador = await abrirPara(browser, mesa.jogador, campanha)
  mestre.on('dialog', (d) => void d.accept())

  await mestre.getByRole('button', { name: 'Começar combate' }).click()
  await expect(jogador.getByText('O combate começou. Role a iniciativa de Borin.')).toBeVisible()
  await jogador.getByRole('button', { name: 'Rolar iniciativa' }).click()
  await expect(mestre.getByLabel('Iniciativa de Borin')).not.toHaveValue('')
  await mestre.getByRole('button', { name: 'Próximo turno' }).click()
  await expect(jogador.getByText('É a sua vez, Borin.')).toBeVisible()

  await mestre.getByRole('button', { name: 'Aplicar dano' }).first().click()
  const golpe = mestre.getByRole('form', { name: 'Aplicar dano' })
  await golpe.getByLabel('Dano', { exact: true }).fill('5')
  await golpe.getByRole('checkbox', { name: /Borin/ }).check()
  await golpe.getByRole('button', { name: 'Aplicar o dano' }).click()
  await expect(jogador.getByRole('list', { name: 'Ordem de iniciativa' })).toContainText('9 / 14')

  await mestre.getByRole('button', { name: 'Encerrar', exact: true }).click()
  await expect(jogador.getByRole('list', { name: 'Ordem de iniciativa' })).toHaveCount(0)
  await jogador.goto(`/personagens/${mesa.personagemId}`)
  await expect(jogador.getByRole('button', { name: /pontos de vida atuais/ })).toHaveText('9')
  await mestre.context().close()
  await jogador.context().close()
})

test('loja: o jogador só vê aberta, compra e paga', async ({ browser, request }) => {
  const mesa = await novaMesa(request)
  const lojas = `/campanhas/${mesa.campanhaId}/lojas`
  await certo(chamar(request, mesa.jogador, 'PUT', `/personagens/${mesa.personagemId}/inventario/moedas`, { po: 50 }))
  const { lojas: [loja] } = (await certo(chamar(request, mesa.mestre, 'POST', lojas, { nome: 'Ferraria do Osk', compraPor: 50 }))) as { lojas: { id: number }[] }
  await certo(chamar(request, mesa.mestre, 'PUT', `${lojas}/${loja!.id}/itens`, { codigo: 'tocha', preco: { quantidade: 10, moeda: 'PO' }, estoque: 3 }))

  const mestre = await abrirPara(browser, mesa.mestre, lojas)
  const jogador = await abrirPara(browser, mesa.jogador, lojas)
  await expect(jogador.getByText(/Nenhuma loja aberta agora/)).toBeVisible()
  await mestre.getByRole('button', { name: 'Abrir para os jogadores' }).click()
  await jogador.getByLabel('Comprar quantos: Tocha').fill('2')
  await jogador.getByRole('button', { name: 'Comprar Tocha' }).click()
  await expect(jogador.getByText('Comprou 2× Tocha.')).toBeVisible()
  await expect(jogador.getByText(/tem 30 po/)).toBeVisible()
  await expect(mestre.getByText(/restam 1/)).toBeVisible()
  await mestre.context().close()
  await jogador.context().close()
})
