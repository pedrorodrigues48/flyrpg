// Fala com a API: põe o token, transforma o JSON de erro (ProblemDetail) em mensagens legíveis.

const CHAVE_DO_TOKEN = 'flyrpg.token'
export const SESSAO_EXPIRADA = 'flyrpg:sessao-expirada'

export function tokenGuardado(): string | null {
  return localStorage.getItem(CHAVE_DO_TOKEN)
}

export function guardarToken(token: string | null) {
  if (token) localStorage.setItem(CHAVE_DO_TOKEN, token)
  else localStorage.removeItem(CHAVE_DO_TOKEN)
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

export const API_FORA_DO_AR =
  'A API não respondeu. Se você acabou de rodar o ./rodar.cmd, espere aparecer "Started FlyRpgApplication" e tente de novo.'

/** Lê a resposta de erro da API e escolhe as mensagens mais úteis pra mostrar. */
export function erroDaResposta(status: number, corpo: unknown): ErroDaApi {
  if (corpo === null || typeof corpo !== 'object') {
    return status >= 500 ? new ErroDaApi(status, [API_FORA_DO_AR]) : new ErroDaApi(status, [`Erro ${status}`])
  }
  const problema = corpo as Problema
  const campos = problema.campos ?? {}
  let mensagens: string[]
  if (problema.erros?.length) mensagens = problema.erros
  else if (Object.keys(campos).length) mensagens = Object.values(campos)
  else if (problema.motivo) mensagens = [`${problema.title ?? 'Pedido inválido'}: ${problema.motivo}`]
  else mensagens = [problema.detail ?? problema.title ?? `Erro ${status}`]
  return new ErroDaApi(status, mensagens, campos)
}

type Consulta = Record<string, string | number | boolean | undefined>
/** "texto" manda o corpo como está: a API lê o arquivo da pessoa e diz a linha do erro. */
type Opcoes = { metodo?: 'GET' | 'POST' | 'PUT' | 'DELETE'; corpo?: unknown; texto?: string; consulta?: Consulta }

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

  let resposta: Response
  try {
    resposta = await fetch(url, {
      method: metodo,
      headers: cabecalhos,
      body: corpo === undefined ? cru : JSON.stringify(corpo),
    })
  } catch {
    throw new ErroDaApi(0, [API_FORA_DO_AR])
  }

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

  let resposta: Response
  try {
    resposta = await fetch('/api' + caminho, { method: metodo, headers: cabecalhos, body: arquivo })
  } catch {
    throw new ErroDaApi(0, [API_FORA_DO_AR])
  }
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
