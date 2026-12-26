import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { chamar, guardarToken } from './cliente'
import { personagens } from './fly'

/** O Cache Storage não existe no jsdom: este faz só o que o guardado.ts usa. */
function gavetasFalsas() {
  const gavetas = new Map<string, Map<string, Response>>()
  return {
    gavetas,
    open: async (nome: string) => {
      const gaveta = gavetas.get(nome) ?? new Map<string, Response>()
      gavetas.set(nome, gaveta)
      return {
        put: async (url: string, r: Response) => void gaveta.set(url, r),
        match: async (url: string) => gaveta.get(url)?.clone(),
        keys: async () => [...gaveta.keys()].map((url) => ({ url: `http://localhost${url}` })),
        delete: async (p: { url: string }) => gaveta.delete(p.url.replace('http://localhost', '')),
      }
    },
    delete: async (nome: string) => gavetas.delete(nome),
  }
}

let falsas: ReturnType<typeof gavetasFalsas>
const guardadas = () => [...(falsas.gavetas.get('flyrpg-ficha')?.keys() ?? [])]
const json = (corpo: unknown, status = 200) =>
  new Response(JSON.stringify(corpo), { status, headers: { 'Content-Type': 'application/json' } })
const comInternet = (corpo: unknown = { nome: 'Borin' }) => vi.stubGlobal('fetch', vi.fn(async () => json(corpo)))
const semInternet = () => vi.stubGlobal('fetch', vi.fn(async () => Promise.reject(new TypeError('Failed to fetch'))))

describe('a ficha guardada no aparelho', () => {
  beforeEach(() => {
    falsas = gavetasFalsas()
    vi.stubGlobal('caches', falsas)
    localStorage.setItem('flyrpg.token', 'da-lia')
  })
  afterEach(() => vi.unstubAllGlobals())

  it('sem internet, devolve a última ficha lida', async () => {
    comInternet()
    await chamar('/personagens/7/ficha')
    await vi.waitFor(() => expect(guardadas()).toEqual(['/api/personagens/7/ficha']))
    semInternet()
    expect(await chamar('/personagens/7/ficha')).toEqual({ nome: 'Borin' })
  })

  it('também quando quem responde é o servidor da frente, e não a API', async () => {
    comInternet()
    await chamar('/personagens/7/ficha')
    await vi.waitFor(() => expect(guardadas()).toHaveLength(1))
    vi.stubGlobal('fetch', vi.fn(async () => new Response('Bad Gateway', { status: 502 })))
    expect(await chamar('/personagens/7/ficha')).toEqual({ nome: 'Borin' })
  })

  it('mudar alguma coisa sem internet falha, não finge que salvou', async () => {
    semInternet()
    await expect(chamar('/personagens/7/estado/dano', { metodo: 'POST', corpo: { valor: 3 } })).rejects.toThrow()
  })

  it('campanha, chat e o resto da API não ficam no aparelho', async () => {
    comInternet()
    for (const caminho of ['/campanhas/3', '/campanhas/3/notas', '/contas/eu/dados', '/personagens/7/exportacao', '/rolagens']) {
      await chamar(caminho)
    }
    await new Promise((r) => setTimeout(r, 20))
    expect(guardadas()).toEqual([])
  })

  it('perder o login apaga tudo', async () => {
    comInternet()
    await chamar('/personagens/7/diario')
    await vi.waitFor(() => expect(guardadas()).toHaveLength(1))
    guardarToken(null)
    await vi.waitFor(() => expect(falsas.gavetas.size).toBe(0))
  })

  it('uma resposta que chega depois de sair não volta para o aparelho', async () => {
    let responder: (r: Response) => void = () => undefined
    vi.stubGlobal('fetch', vi.fn(() => new Promise<Response>((r) => (responder = r))))
    const pedido = chamar('/personagens/7/diario')
    guardarToken(null)
    responder(json([{ titulo: 'Segredo' }]))
    await pedido
    await new Promise((r) => setTimeout(r, 20))
    expect(guardadas()).toEqual([])
  })

  it('apagar um personagem tira só a ficha dele', async () => {
    comInternet()
    await chamar('/personagens/7/ficha')
    await chamar('/personagens/71/ficha')
    await vi.waitFor(() => expect(guardadas()).toHaveLength(2))
    await personagens.apagar(7)
    expect(guardadas()).toEqual(['/api/personagens/71/ficha'])
  })
})
