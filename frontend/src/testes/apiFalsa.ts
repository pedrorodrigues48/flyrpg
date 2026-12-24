import { vi } from 'vitest'

type Resposta = { status?: number; corpo?: unknown }
type Rota = (url: string, init: RequestInit) => Resposta | undefined

/** Troca o fetch por uma API de mentira; cada rota decide se responde aquele pedido. */
export function apiFalsa(...rotas: Rota[]) {
  const chamadas: { url: string; metodo: string; corpo: unknown }[] = []
  const falso = vi.fn(async (entrada: RequestInfo | URL, init: RequestInit = {}) => {
    const url = String(entrada)
    chamadas.push({ url, metodo: init.method ?? 'GET', corpo: init.body ? JSON.parse(String(init.body)) : undefined })
    for (const rota of rotas) {
      const resposta = rota(url, init)
      if (resposta) {
        return new Response(resposta.corpo === undefined ? null : JSON.stringify(resposta.corpo), {
          status: resposta.status ?? 200,
          headers: { 'Content-Type': 'application/json' },
        })
      }
    }
    return new Response(JSON.stringify({ detail: `Sem rota falsa para ${url}` }), { status: 404 })
  })
  vi.stubGlobal('fetch', falso)
  return chamadas
}

/** O trecho é o fim do caminho: "/campanhas/3" não responde por "/campanhas/3/mapa", que tem outro formato. */
export function quando(metodo: string, trecho: string, resposta: Resposta): Rota {
  const bate = (url: string) => url.endsWith(trecho) || url.includes(`${trecho}?`) || url.includes(`${trecho}&`)
  return (url, init) => ((init.method ?? 'GET') === metodo && bate(url) ? resposta : undefined)
}
