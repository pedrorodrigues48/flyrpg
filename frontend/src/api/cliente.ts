// Fala com a API: põe o token, transforma o JSON de erro (ProblemDetail) em mensagens legíveis.
import { mostrouGuardado, naoRespondeu, respondeu } from './conexao'
import { esquecerTudo, ficaGuardado, guardar, lerGuardado } from './guardado'

export const CHAVE_DO_TOKEN = 'flyrpg.token'
export const SESSAO_EXPIRADA = 'flyrpg:sessao-expirada'
/** Algo foi salvo na API: a cópia da ficha no aparelho ficou velha. */
export const MUDOU_ALGO = 'flyrpg:mudou-algo'

export function tokenGuardado(): string | null {
  return localStorage.getItem(CHAVE_DO_TOKEN)
}

/** Sem token (saiu, venceu ou apagou a conta), a ficha guardada no aparelho some junto. */
export function guardarToken(token: string | null) {
  if (token) {
    localStorage.setItem(CHAVE_DO_TOKEN, token)
  } else {
    localStorage.removeItem(CHAVE_DO_TOKEN)
    void esquecerTudo()
  }
}

/** Um erro que a API respondeu (ou a falta de resposta, com status 0). */
export class ErroDaApi extends Error {
  readonly status: number
  readonly mensagens: string[]
  readonly campos: Record<string, string>

  constructor(status: number, mensagens: string[], campos: Record<string, string> = {}) {
    super(mensagens.join(' '))
    this.name = 'ErroDaApi'
    this.status = status
    this.mensagens = mensagens
    this.campos = campos
  }
}

type Problema = {
  title?: string
  detail?: string
  erros?: string[]
  campos?: Record<string, string>
  motivo?: string
}

export const API_FORA_DO_AR = import.meta.env.PROD
  ? 'Não deu para falar com o FlyRPG. Confira a internet e tente de novo.'
  : 'A API não respondeu. Se você acabou de rodar o ./rodar.cmd, espere aparecer "Started FlyRpgApplication" e tente de novo.'

const ERRO_NOSSO = 'Algo deu errado no FlyRPG e nada foi salvo. Tente de novo; se continuar, recarregue a página.'

/** Lê a resposta de erro da API e escolhe as mensagens mais úteis pra mostrar. */
export function erroDaResposta(status: number, corpo: unknown): ErroDaApi {
  if (corpo === null || typeof corpo !== 'object') {
    return status >= 500 ? new ErroDaApi(status, [API_FORA_DO_AR]) : new ErroDaApi(status, [`Erro ${status}`])
  }
  if (status >= 500) return new ErroDaApi(status, [ERRO_NOSSO])
  const problema = corpo as Problema
  const campos = problema.campos ?? {}
  let mensagens: string[]
  if (problema.erros?.length) mensagens = problema.erros
  else if (Object.keys(campos).length) mensagens = Object.values(campos)
  else if (problema.motivo) mensagens = [`${problema.title ?? 'Pedido inválido'}: ${problema.motivo}`]
  else mensagens = [problema.detail ?? problema.title ?? `Erro ${status}`]
  return new ErroDaApi(status, mensagens, campos)
}

const FICHA_NAO_GUARDADA =
  'Sem conexão, e esta parte da ficha ainda não está guardada neste aparelho. Abra o personagem uma vez com internet.'

/**
 * Faz o pedido. Sem resposta da API, uma leitura da ficha devolve a cópia guardada no aparelho;
 * o que muda alguma coisa falha na hora, para ninguém achar que salvou.
 */
async function pedir(url: string, pedido: RequestInit, token: string | null): Promise<Response> {
  const daFicha = pedido.method === 'GET' && ficaGuardado(url)
  const resposta = await fetch(url, pedido).catch(() => null)
  // Um 5xx sem JSON não veio da nossa API: é o servidor da frente dizendo que ela não respondeu
  const caiu = !resposta || (resposta.status >= 500 && !resposta.headers.get('Content-Type')?.includes('json'))

  if (!caiu) {
    respondeu()
    // 422 também: é como a API diz que a classe não conjura
    if (daFicha && (resposta.ok || resposta.status === 422)) {
      void guardar(url, resposta.clone(), () => tokenGuardado() === token).catch(() => undefined)
    }
    if (pedido.method !== 'GET' && resposta.ok) window.dispatchEvent(new Event(MUDOU_ALGO))
    return resposta
  }

  naoRespondeu()
  if (daFicha) {
    const guardado = await lerGuardado(url).catch(() => null)
    if (guardado) {
      mostrouGuardado(guardado.em)
      return guardado.resposta
    }
    if (/^\/api\/(personagens|op\/agentes)\//.test(url)) throw new ErroDaApi(0, [FICHA_NAO_GUARDADA])
  }
  if (!resposta) throw new ErroDaApi(0, [API_FORA_DO_AR])
  return resposta
}

type Consulta = Record<string, string | number | boolean | undefined>
/** "texto" manda o corpo como está: a API lê o arquivo da pessoa e diz a linha do erro. */
type Opcoes = { metodo?: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'; corpo?: unknown; texto?: string; consulta?: Consulta }

export async function chamar<T>(caminho: string, { metodo = 'GET', corpo, texto: cru, consulta }: Opcoes = {}): Promise<T> {
  const token = tokenGuardado()
  const cabecalhos: Record<string, string> = { Accept: 'application/json' }
  if (corpo !== undefined || cru !== undefined) cabecalhos['Content-Type'] = 'application/json'
  if (token) cabecalhos.Authorization = `Bearer ${token}`

  let url = '/api' + caminho
  if (consulta) {
    const parametros = new URLSearchParams()
    for (const [chave, valor] of Object.entries(consulta)) {
      if (valor !== undefined) parametros.set(chave, String(valor))
    }
    if (parametros.size) url += '?' + parametros.toString()
  }

  const resposta = await pedir(
    url,
    { method: metodo, headers: cabecalhos, body: corpo === undefined ? cru : JSON.stringify(corpo) },
    token,
  )

  const texto = await resposta.text()
  let json: unknown = null
  if (texto) {
    try {
      json = JSON.parse(texto)
    } catch {
      json = null
    }
  }

  if (!resposta.ok) {
    if (resposta.status === 401 && token) window.dispatchEvent(new Event(SESSAO_EXPIRADA))
    throw erroDaResposta(resposta.status, json)
  }
  return json as T
}

/** Para arquivos (ex.: o retrato): manda e recebe bytes crus. Devolve null quando a API responde 204. */
export async function chamarArquivo(
  caminho: string,
  { metodo = 'GET', arquivo }: { metodo?: 'GET' | 'PUT' | 'DELETE'; arquivo?: Blob } = {},
): Promise<Blob | null> {
  const token = tokenGuardado()
  const cabecalhos: Record<string, string> = {}
  if (arquivo) cabecalhos['Content-Type'] = arquivo.type || 'application/octet-stream'
  if (token) cabecalhos.Authorization = `Bearer ${token}`

  const resposta = await pedir('/api' + caminho, { method: metodo, headers: cabecalhos, body: arquivo }, token)
  if (!resposta.ok) {
    if (resposta.status === 401 && token) window.dispatchEvent(new Event(SESSAO_EXPIRADA))
    const json: unknown = await resposta
      .text()
      .then((t) => JSON.parse(t) as unknown)
      .catch(() => null)
    throw erroDaResposta(resposta.status, json)
  }
  if (resposta.status === 204 || metodo !== 'GET') return null
  return resposta.blob()
}
