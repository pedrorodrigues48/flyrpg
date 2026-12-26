import { useState, type ReactNode } from 'react'
import { createPortal } from 'react-dom'
import { ListaDeConteudo, type Entrada } from '../../componentes/conteudo/ListaDeConteudo'
import estilo from './Escolher.module.css'

type Props<T extends { codigo: string; nome: string }> = {
  /** "Trilha", "Rituais": o que se está escolhendo. */
  titulo: string
  singular: string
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
  titulo, singular, itens, entrada, detalhe, escolhidos, mudar, limite = 1, impedimento, exemplo, grupos, nomeDosGrupos, aoLado,
}: Props<T>) {
  const [busca, setBusca] = useState('')
  const [aberta, setAberta] = useState<string | null>(escolhidos[0] ?? null)
  const nomes = escolhidos.map((c) => itens.find((i) => i.codigo === c)?.nome ?? c)
  const itemAberto = itens.find((i) => i.codigo === aberta)

  function comBotao(item: T) {
    const escolhido = escolhidos.includes(item.codigo)
    const falta = escolhido ? undefined : impedimento?.(item)
    const cheio = !escolhido && limite > 1 && escolhidos.length >= limite
    return (
      <>
        {aoLado && <h3 className={estilo.nome}>{item.nome}</h3>}
        {detalhe(item)}
        {falta && <p className={estilo.falta}>{falta}</p>}
        <div>
          <button
            type="button"
            className={`ds-botao ds-botao--pequeno ${escolhido ? 'ds-botao--contorno' : ''}`}
            disabled={!!falta || cheio}
            onClick={() => mudar(escolhido ? escolhidos.filter((c) => c !== item.codigo) : limite === 1 ? [item.codigo] : [...escolhidos, item.codigo])}
          >
            {escolhido ? `Tirar ${item.nome}` : `Escolher ${item.nome}`}
          </button>
        </div>
      </>
    )
  }

  return (
    <section className={estilo.escolher} aria-label={titulo}>
      <p role="status" className={estilo.escolhidos}>
        {titulo}
        {limite > 1 && ` (${escolhidos.length} de ${limite})`}: <strong>{nomes.join(', ') || 'falta escolher'}</strong>
      </p>
      <ListaDeConteudo
        singular={singular}
        entradas={itens.map(entrada)}
        busca={busca}
        aoBuscar={setBusca}
        exemplo={exemplo}
        grupos={grupos}
        nomeDosGrupos={nomeDosGrupos}
        aberta={aberta}
        aoAbrir={setAberta}
        detalhe={aoLado === undefined ? comBotao : undefined}
      />
      {aoLado && itemAberto && createPortal(comBotao(itemAberto), aoLado)}
    </section>
  )
}
