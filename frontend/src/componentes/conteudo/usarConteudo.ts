import { useState } from 'react'
import { conteudos } from '../../api/fly'
import type { Conteudo, DadosPorTipo, PedidoDeConteudo, TipoDeConteudo } from '../../api/tipos'
import { useAcao, useCarregar } from '../../util/usarDados'
import { rascunhoDe, rascunhoNovo, type Campo, type Rascunho } from './campos'

/**
 * A lista de um tipo e tudo o que se faz nela: criar, duplicar, editar e apagar.
 * Depois de salvar, a lista recarrega e o que foi salvo fica aberto.
 */
export function useConteudo<T extends keyof DadosPorTipo & TipoDeConteudo>(tipo: T, campos: Campo[], abertaDeInicio: string | null = null) {
  type Item = Conteudo<DadosPorTipo[T]>
  const lista = useCarregar(() => conteudos.listar(tipo), `conteudos-${tipo}`)
  const acao = useAcao()
  const [aberta, setAberta] = useState<string | null>(abertaDeInicio)
  const [rascunho, setRascunho] = useState<Rascunho | null>(null)

  function comecar(novo: Rascunho | null) {
    acao.limparErro()
    setRascunho(novo)
  }

  async function salvar(pedido: PedidoDeConteudo): Promise<Item | undefined> {
    if (!rascunho) return undefined
    const { id } = rascunho
    const salvo = await acao.executar(() => (id === null ? conteudos.criar(tipo, pedido) : conteudos.editar<T>(id, pedido)))
    if (salvo) {
      setRascunho(null)
      setAberta(salvo.codigo)
      lista.recarregar()
    }
    return salvo
  }

  async function apagar(item: Item) {
    if (!window.confirm(`Apagar ${item.nome}? Quem já usa continua com ele.`)) return
    const feito = await acao.executar(() => conteudos.apagar(item.id).then(() => true))
    if (feito) {
      setAberta(null)
      lista.recarregar()
    }
  }

  return {
    lista,
    aberta,
    abrir: setAberta,
    rascunho,
    criar: (nome: string) => comecar(rascunhoNovo(campos, nome)),
    duplicar: (item: Item) => comecar(rascunhoDe(campos, item, null, `${item.nome} (cópia)`)),
    editar: (item: Item) => comecar(rascunhoDe(campos, item, item.id)),
    cancelar: () => comecar(null),
    salvar,
    apagar,
    ocupado: acao.ocupado,
    erro: acao.erro,
  }
}
