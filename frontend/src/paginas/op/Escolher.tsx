import type { ReactNode } from 'react'
import type { CatalogoDoOp } from '../../api/op'
import type { TipoDoOp } from '../../api/tipos'
import type { Valores } from '../../componentes/conteudo/campos'
import type { Entrada } from '../../componentes/conteudo/ListaDeConteudo'
import { ListaDoOp } from './conteudo/ListaDoOp'
import estilo from './Escolher.module.css'

type Props<T extends { codigo: string; nome: string }> = {
  /** "Trilha", "Rituais": o que se está escolhendo. */
  titulo: string
  /** O que se cria quando falta na lista. */
  tipo: TipoDoOp
  catalogo: CatalogoDoOp
  padroes?: Valores
  itens: T[]
  entrada: (item: T) => Entrada<T>
  detalhe: (item: T) => ReactNode
  escolhidos: string[]
  mudar: (codigos: string[]) => void
  limite?: number
  /** Por que este não pode ser escolhido agora. */
  impedimento?: (item: T) => string | undefined
  exemplo?: string
  grupos?: Record<string, string>
  nomeDosGrupos?: string
  /** Se vier, o que se abre aparece neste lugar em vez de embaixo da linha. */
  aoLado?: HTMLElement | null
}

/** Uma lista de onde se escolhe um ou alguns: abre para ler, e o botão escolhe. */
export function Escolher<T extends { codigo: string; nome: string }>({
  titulo, tipo, catalogo, padroes, itens, entrada, detalhe, escolhidos, mudar, limite = 1, impedimento, exemplo, grupos, nomeDosGrupos, aoLado,
}: Props<T>) {
  const nomes = escolhidos.map((c) => itens.find((i) => i.codigo === c)?.nome ?? c)

  function escolher(item: T) {
    const escolhido = escolhidos.includes(item.codigo)
    const cheio = !escolhido && limite > 1 && escolhidos.length >= limite
    return (
      <button
        type="button"
        className={`ds-botao ds-botao--pequeno ${escolhido ? 'ds-botao--contorno' : ''}`}
        disabled={cheio || (!escolhido && !!impedimento?.(item))}
        onClick={() => mudar(escolhido ? escolhidos.filter((c) => c !== item.codigo) : limite === 1 ? [item.codigo] : [...escolhidos, item.codigo])}
      >
        {escolhido ? `Tirar ${item.nome}` : `Escolher ${item.nome}`}
      </button>
    )
  }

  return (
    <section className={estilo.escolher} aria-label={titulo}>
      <p role="status" className={estilo.escolhidos}>
        {titulo}
        {limite > 1 && ` (${escolhidos.length} de ${limite})`}: <strong>{nomes.join(', ') || 'falta escolher'}</strong>
      </p>
      <ListaDoOp
        tipos={[tipo]} catalogo={catalogo} padroes={padroes} itens={itens} entrada={entrada} exemplo={exemplo} grupos={grupos} nomeDosGrupos={nomeDosGrupos}
        abertaDeInicio={escolhidos[0]} aoLado={aoLado} acao={escolher}
        detalhe={(item) => {
          const falta = escolhidos.includes(item.codigo) ? undefined : impedimento?.(item)
          return (
            <>
              {aoLado && <h3 className={estilo.nome}>{item.nome}</h3>}
              {detalhe(item)}
              {falta && <p className={estilo.falta}>{falta}</p>}
            </>
          )
        }}
      />
    </section>
  )
}
