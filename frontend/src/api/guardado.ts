// A cópia da ficha que fica no aparelho, para abrir sem internet (só para ler).
// Usa o Cache Storage do navegador, que só existe em https ou em localhost. Sem ele, nada é guardado e o resto funciona igual.

const NOME = 'flyrpg-ficha'
const GUARDADO_EM = 'x-guardado-em'

/** Só a escolha do sistema e o que a ficha precisa para ser lida. Campanha, chat e segredos do mestre nunca ficam no aparelho. */
const DA_FICHA =
  /^\/api\/(contas\/eu|compendio\/condicoes|inicio\/sistemas|personagens|personagens\/\d+\/(ficha|estado|magias|caracteristicas|saberes|nivel|ataques|inventario|diario|retrato)|op\/catalogo|op\/agentes(\/\d+)?)(\?.*)?$/

const temOndeGuardar = () => 'caches' in globalThis

export const ficaGuardado = (url: string) => temOndeGuardar() && DA_FICHA.test(url)

/**
 * Guarda uma resposta que acabou de chegar.
 * @param aindaDentro se a pessoa ainda é a mesma: uma resposta que chega depois de sair não pode ficar no aparelho
 */
export async function guardar(url: string, resposta: Response, aindaDentro: () => boolean) {
  const corpo = resposta.status === 204 ? null : await resposta.arrayBuffer()
  const cabecalhos = { 'Content-Type': resposta.headers.get('Content-Type') ?? '', [GUARDADO_EM]: new Date().toISOString() }
  const gaveta = await caches.open(NOME)
  // Se saiu enquanto isso, abrir criou a gaveta de novo
  if (aindaDentro()) await gaveta.put(url, new Response(corpo, { status: resposta.status, headers: cabecalhos }))
  if (!aindaDentro()) await esquecerTudo()
}

export async function lerGuardado(url: string): Promise<{ resposta: Response; em: Date } | null> {
  const resposta = await (await caches.open(NOME)).match(url, { ignoreVary: true })
  return resposta ? { resposta, em: new Date(resposta.headers.get(GUARDADO_EM) ?? 0) } : null
}

/** Ao sair da conta: nada da ficha continua no aparelho. */
export async function esquecerTudo() {
  if (temOndeGuardar()) await caches.delete(NOME)
}

/** Ao apagar um personagem. */
export async function esquecerPersonagem(id: number) {
  if (!temOndeGuardar()) return
  const gaveta = await caches.open(NOME)
  for (const pedido of await gaveta.keys()) {
    const caminho = new URL(pedido.url).pathname
    if (caminho.startsWith(`/api/personagens/${id}/`) || caminho === `/api/op/agentes/${id}`) await gaveta.delete(pedido)
  }
}
