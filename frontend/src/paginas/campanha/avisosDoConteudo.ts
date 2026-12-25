import type { ConteudoDaCampanha } from '../../api/tipos'
import { plural } from '../../util/formato'

/** Quantos conteúdos esperam o mestre: pedidos novos e aprovados que o dono editou depois. */
export function avisosDoConteudo(lista: Pick<ConteudoDaCampanha, 'situacao' | 'mudancas'>[] | undefined) {
  const pedidos = lista?.filter((c) => c.situacao === 'PENDENTE').length ?? 0
  const editados = lista?.filter((c) => c.mudancas.length > 0).length ?? 0
  const texto = [pedidos > 0 && plural(pedidos, 'pedido', 'pedidos'), editados > 0 && plural(editados, 'editado', 'editados')]
    .filter(Boolean)
    .join(', ')
  return { quantos: pedidos + editados, texto }
}
