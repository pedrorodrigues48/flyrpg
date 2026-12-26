import { expect, test } from '@playwright/test'
import { emailNovo, entrarComo, novaMesa, novaPessoa, SENHA } from './apoio'

test('criar conta, trocar a senha e derrubar o outro aparelho', async ({ page, browser }) => {
  const email = emailNovo('lia')
  await page.goto('/cadastrar')
  await page.getByLabel('Nome').fill('Lia')
  await page.getByLabel('E-mail').fill(email)
  await page.getByLabel('Senha').fill(SENHA)
  await page.getByRole('button', { name: 'Criar conta' }).click()
  await expect(page.getByRole('button', { name: 'Lia' })).toBeVisible()

  const outroAparelho = await browser.newContext()
  const celular = await outroAparelho.newPage()
  await celular.goto('/entrar')
  await celular.getByLabel('E-mail').fill(email)
  await celular.getByLabel('Senha').fill(SENHA)
  await celular.getByRole('button', { name: 'Entrar' }).click()
  await expect(celular.getByRole('button', { name: 'Lia' })).toBeVisible()
  await celular.getByRole('link', { name: 'Entrar em D&D 5e' }).click()
  await expect(celular.getByRole('heading', { name: 'Seus personagens' })).toBeVisible()

  await page.getByRole('button', { name: 'Lia' }).click()
  await page.getByRole('link', { name: 'Minha conta' }).click()
  await page.getByLabel('Senha atual').fill(SENHA)
  await page.getByLabel(/Senha nova/).fill('dado-de-doze')
  await page.getByRole('button', { name: 'Trocar a senha' }).click()
  await expect(page.getByText(/Senha trocada/)).toBeVisible()

  await celular.getByRole('link', { name: 'Campanhas' }).click()
  await expect(celular.getByText(/Sua sessão expirou/)).toBeVisible()
  await outroAparelho.close()
  await page.getByRole('link', { name: 'FlyRPG' }).click()
  await page.getByRole('link', { name: 'Entrar em D&D 5e' }).click()
  await page.getByRole('link', { name: 'Campanhas' }).click()
  await expect(page.getByRole('heading', { name: 'Campanhas', exact: true })).toBeVisible()
})

test('cinco senhas erradas: espera, sem trancar a conta em outro endereço', async ({ page, request }) => {
  const pessoa = await novaPessoa(request, 'Nina')
  await page.goto('/entrar')
  await page.getByLabel('E-mail').fill(pessoa.email)
  for (let i = 0; i < 5; i++) {
    await page.getByLabel('Senha').fill(`chute-errado-${i}`)
    await page.getByRole('button', { name: 'Entrar' }).click()
    await expect(page.getByRole('alert')).toHaveText('E-mail ou senha errados')
    await expect(page.getByRole('button', { name: 'Entrar' })).toBeEnabled()
  }
  await page.getByLabel('Senha').fill(SENHA)
  await page.getByRole('button', { name: 'Entrar' }).click()
  await expect(page.getByRole('alert')).toContainText('tentativas demais')

  // A dona da conta, em outro endereço, entra (neste PC o endereço dá para simular pelo cabeçalho do proxy)
  const deOutroLugar = await request.post('/api/contas/login', {
    headers: { 'X-Forwarded-For': '200.10.10.10' },
    data: { email: pessoa.email, senha: SENHA },
  })
  expect(deOutroLugar.status()).toBe(200)
})

test('apagar a conta: a mesa com outras pessoas segura, sem ela some tudo', async ({ page, request }) => {
  const mesa = await novaMesa(request)
  await entrarComo(page, mesa.mestre)
  await page.goto('/conta')
  await page.getByRole('button', { name: 'Ver o que some' }).click()
  await expect(page.getByRole('link', { name: 'A Mina Perdida' })).toBeVisible()
  await expect(page.getByRole('button', { name: /para sempre/ })).toHaveCount(0)

  await entrarComo(page, mesa.jogador)
  await page.goto('/conta')
  await page.getByRole('button', { name: 'Ver o que some' }).click()
  await expect(page.getByText(/Borin/)).toBeVisible()
  await expect(page.getByText(/Continuam, sem você: A Mina Perdida/)).toBeVisible()
  await page.getByLabel(/Sua senha/).fill(SENHA)
  await page.getByRole('button', { name: /para sempre/ }).click()
  await expect(page.getByText('Sua conta foi apagada.')).toBeVisible()
})
