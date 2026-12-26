import type { ReactNode } from 'react'
import type { ArmaDoAgente, CatalogoDoOp, ItemDoAgente } from '../../../api/op'
import type { Entrada } from '../../../componentes/conteudo/ListaDeConteudo'
import { DetalheDaArma, DetalheDoItem } from '../Detalhes'
import { entradaDeArma, entradaDeItem } from '../entradas'
import { TIPOS_DE_ITEM } from '../nomes'
import { ListaDoOp } from './ListaDoOp'

type Equipamento = ArmaDoAgente | ItemDoAgente
const GRUPOS = Object.fromEntries(Object.values(TIPOS_DE_ITEM).map((g) => [g, g]))
const ehArma = (i: Equipamento): i is ArmaDoAgente => 'dano' in i

/** Armas e itens na mesma lista, para pôr na mochila. */
export function ListaDeEquipamento({ catalogo, acao }: { catalogo: CatalogoDoOp; acao: (item: Equipamento) => ReactNode }) {
  return (
    <ListaDoOp<Equipamento>
      tipos={['EQUIPAMENTO', 'ARMA']} tipoDe={(i) => (ehArma(i) ? 'ARMA' : 'EQUIPAMENTO')} catalogo={catalogo} itens={[...catalogo.armas, ...catalogo.itens]}
      entrada={(i) => (ehArma(i) ? entradaDeArma(i) : entradaDeItem(i)) as Entrada<Equipamento>} exemplo="lanterna, pistola" grupos={GRUPOS} nomeDosGrupos="O quê"
      detalhe={(i) => (ehArma(i) ? <DetalheDaArma arma={i} catalogo={catalogo} /> : <DetalheDoItem item={i} />)} acao={acao}
    />
  )
}
