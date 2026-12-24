import type { Arma, Conteudo, DadosDeItem, Preco, UnidadeDePeso } from '../../api/tipos'
import { CATEGORIAS, danoEscrito, formatarNumero, metros, PROPRIEDADES } from '../../util/formato'
import type { Entrada } from './ListaDeConteudo'

export const pesoDe = (d: DadosDeItem, unidade: UnidadeDePeso) =>
  unidade === 'KG' ? `${formatarNumero(d.pesoEmQuilos)} kg` : `${formatarNumero(d.pesoEmLibras)} lb`

export const precoDe = (preco: Preco) => `${formatarNumero(preco.quantidade)} ${preco.moeda}`

/** "Marcial. Versátil (1d10). Alcance 6 m, até 18 m com desvantagem." */
export function resumoDaArma(a: Arma): string {
  const propriedades = a.propriedades.map((p) => (p === 'VERSATIL' ? `${PROPRIEDADES[p]} (${a.danoVersatil})` : PROPRIEDADES[p]))
  return [
    a.categoria === 'SIMPLES' ? 'Arma simples' : 'Arma marcial',
    propriedades.join(', '),
    a.alcance && `Alcance ${metros(a.alcance)}${a.alcanceLongo ? `, até ${metros(a.alcanceLongo)} com desvantagem` : ''}`,
    a.especial?.replace(/\.$/, ''),
  ]
    .filter(Boolean)
    .map((t) => `${t}.`)
    .join(' ')
}

export function entradaDeItem(item: Conteudo<DadosDeItem>, unidade: UnidadeDePeso): Entrada<Conteudo<DadosDeItem>> {
  return {
    chave: item.codigo,
    nome: item.nome,
    origem: item.origem,
    fonte: item.fonte,
    resumo: [
      CATEGORIAS[item.dados.categoria],
      item.dados.arma?.dano && danoEscrito(item.dados.arma.dano, item.dados.arma.tipoDeDano),
      pesoDe(item.dados, unidade),
    ]
      .filter(Boolean)
      .join(' · '),
    destaque: item.dados.preco ? precoDe(item.dados.preco) : undefined,
    valor: item,
  }
}
