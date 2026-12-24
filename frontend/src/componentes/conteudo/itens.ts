import type { Conteudo, DadosDeItem, Preco, UnidadeDePeso } from '../../api/tipos'
import { CATEGORIAS, formatarNumero } from '../../util/formato'
import type { Entrada } from './ListaDeConteudo'

export const pesoDe = (d: DadosDeItem, unidade: UnidadeDePeso) =>
  unidade === 'KG' ? `${formatarNumero(d.pesoEmQuilos)} kg` : `${formatarNumero(d.pesoEmLibras)} lb`

export const precoDe = (preco: Preco) => `${formatarNumero(preco.quantidade)} ${preco.moeda}`

export function entradaDeItem(item: Conteudo<DadosDeItem>, unidade: UnidadeDePeso): Entrada<Conteudo<DadosDeItem>> {
  return {
    chave: item.codigo,
    nome: item.nome,
    origem: item.origem,
    fonte: item.fonte,
    resumo: `${CATEGORIAS[item.dados.categoria]} · ${pesoDe(item.dados, unidade)}`,
    destaque: item.dados.preco ? precoDe(item.dados.preco) : undefined,
    valor: item,
  }
}
