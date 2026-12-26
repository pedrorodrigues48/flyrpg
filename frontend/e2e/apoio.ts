import { expect, type APIRequestContext, type Page } from '@playwright/test'

export const SENHA = 'dado-de-vinte'
let contador = 0

/** Cada teste usa as próprias contas, então podem rodar juntos. */
export function emailNovo(nome: string) {
  return `${nome.toLowerCase()}-${Date.now()}-${contador++}-${Math.floor(Math.random() * 1e6)}@exemplo.dev`
}

export type Pessoa = { nome: string; email: string; token: string }

/** Conta criada direto na API: o cadastro pela tela tem o teste dele. */
export async function novaPessoa(api: APIRequestContext, nome: string): Promise<Pessoa> {
  const email = emailNovo(nome)
  await certo(api.post('/api/contas', { data: { nome, email, senha: SENHA } }))
  const { token } = (await certo(api.post('/api/contas/login', { data: { email, senha: SENHA } }))) as { token: string }
  return { nome, email, token }
}

/** Abre as telas já dentro da conta. */
export async function entrarComo(pagina: Page, pessoa: Pessoa) {
  await pagina.goto('/entrar')
  await pagina.evaluate((token) => localStorage.setItem('flyrpg.token', token), pessoa.token)
}

export function chamar(api: APIRequestContext, pessoa: Pessoa, metodo: 'GET' | 'POST' | 'PUT' | 'DELETE', caminho: string, corpo?: unknown) {
  return api.fetch('/api' + caminho, { method: metodo, headers: { Authorization: `Bearer ${pessoa.token}` }, data: corpo })
}

export async function certo(pedido: ReturnType<APIRequestContext['fetch']>): Promise<unknown> {
  const resposta = await pedido
  expect(resposta.ok(), `${resposta.url()}: ${resposta.status()} ${await resposta.text()}`).toBe(true)
  const texto = await resposta.text()
  return texto ? JSON.parse(texto) : null
}

const GUERREIRO = {
  raca: 'anao-da-colina', classe: 'guerreiro', antecedente: 'acolito', metodo: 'VALORES_PADRAO',
  atributos: { forca: 15, destreza: 10, constituicao: 14, inteligencia: 8, sabedoria: 13, carisma: 12 },
  periciasDaClasse: ['ATLETISMO', 'PERCEPCAO'],
}
const MAGA = {
  raca: 'alto-elfo', classe: 'mago', antecedente: 'acolito', metodo: 'VALORES_PADRAO',
  atributos: { forca: 8, destreza: 14, constituicao: 13, inteligencia: 15, sabedoria: 12, carisma: 10 },
  periciasDaClasse: ['ARCANISMO', 'INVESTIGACAO'],
}

export async function novoPersonagem(api: APIRequestContext, dono: Pessoa, nome: string, classe: 'guerreiro' | 'mago' = 'guerreiro') {
  const corpo = { nome, ...(classe === 'mago' ? MAGA : GUERREIRO) }
  return ((await certo(chamar(api, dono, 'POST', '/personagens', corpo))) as { id: number }).id
}

/** Uma mesa pronta: o mestre e um jogador com personagem. */
export async function novaMesa(api: APIRequestContext, nome = 'A Mina Perdida') {
  const mestre = await novaPessoa(api, 'Marina')
  const jogador = await novaPessoa(api, 'Caio')
  const personagemId = await novoPersonagem(api, jogador, 'Borin')
  const campanha = (await certo(chamar(api, mestre, 'POST', '/campanhas', { nome }))) as { id: number; codigoDeConvite: string }
  await certo(chamar(api, jogador, 'POST', `/convites/${campanha.codigoDeConvite}`, { personagemId }))
  return { mestre, jogador, personagemId, campanhaId: campanha.id, convite: campanha.codigoDeConvite }
}

/** Um dos agentes prontos do OP, de cada classe. */
export async function novoAgente(api: APIRequestContext, dono: Pessoa, codigo: 'combatente' | 'especialista' | 'ocultista', nome = '') {
  return ((await certo(chamar(api, dono, 'POST', `/op/agentes/prontos/${codigo}`, { nome }))) as { id: number }).id
}

/** Uma mesa do OP: o mestre com uma ameaça num encontro pronto, e uma jogadora com agente. */
export async function novaMesaDoOp(api: APIRequestContext) {
  const mestre = await novaPessoa(api, 'Marina')
  const jogador = await novaPessoa(api, 'Bia')
  const agenteId = await novoAgente(api, jogador, 'combatente', 'Teresa')
  const { id, codigoDeConvite } = (await certo(chamar(api, mestre, 'POST', '/campanhas', { nome: 'O Sanatório', sistema: 'OP' }))) as { id: number; codigoDeConvite: string }
  await certo(chamar(api, jogador, 'POST', `/convites/${codigoDeConvite}`, { personagemId: agenteId }))
  const dados = {
    vd: 20, tamanho: 'MEDIO', tipo: 'CRIATURA', elemento: 'MORTE', defesa: 14, pv: 30, deslocamento: 9,
    atributos: { agilidade: 2, forca: 1, intelecto: 0, presenca: 1, vigor: 2 }, pericias: {}, defesas: [], presenca: { dt: 99, dano: '1d4', nexImune: null },
    acoes: [{ nome: 'Mão Fria', execucao: 'Padrão', ataque: { dados: 2, bonus: 5, margem: 20, multiplicador: 2, alcance: null }, dano: '1d8+2', tipoDeDano: 'MORTE', descricao: null }],
    descricao: null,
  }
  const ameaca = (await certo(chamar(api, mestre, 'POST', '/conteudos?tipo=AMEACA', { nome: 'Vulto do Porão', fonte: '', dados, efeitos: [] }))) as { id: number }
  await certo(chamar(api, mestre, 'POST', `/campanhas/${id}/encontros`, { nome: 'O corredor', criaturas: [{ codigo: null, monstroId: ameaca.id, quantidade: 1 }] }))
  return { mestre, jogador, agenteId, campanhaId: id }
}
