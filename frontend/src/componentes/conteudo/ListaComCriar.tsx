import { useState, type ReactNode, type Ref } from 'react'
import { createPortal } from 'react-dom'
import type { Conteudo, DadosPorTipo, TipoDeConteudo } from '../../api/tipos'
import { Carregando } from '../Carregando'
import { Erro } from '../Erro'
import { AcoesDoConteudo } from './AcoesDoConteudo'
import type { Campo } from './campos'
import { FormularioDeConteudo } from './FormularioDeConteudo'
import { ImportarEExportar } from './ImportarEExportar'
import { ListaDeConteudo, type Entrada } from './ListaDeConteudo'
import estilo from './ListaDeConteudo.module.css'
import { useConteudo } from './usarConteudo'

type Tipo = keyof DadosPorTipo & TipoDeConteudo
type Item<T extends Tipo> = Conteudo<DadosPorTipo[T]>

type Props<T extends Tipo> = {
  tipo: T
  /** "talento", "raça": aparece em "Criar talento". */
  singular: string
  campos: Campo[]
  entrada: (item: Item<T>) => Entrada<Item<T>>
  detalhe: (item: Item<T>, todos: Item<T>[]) => ReactNode
  /** O botão principal da linha aberta, ex.: "Escolher". */
  acao?: (item: Item<T>) => ReactNode
  /** Quais aparecem aqui. */
  so?: (item: Item<T>) => boolean
  exemplo?: string
  grupos?: Record<string, string>
  nomeDosGrupos?: string
  busca?: string
  aoBuscar?: (busca: string) => void
  campoDeBusca?: Ref<HTMLInputElement>
  /** O que fazer além de abrir o que acabou de ser salvo. */
  aoSalvar?: (item: Item<T>, novo: boolean) => void
  abertaDeInicio?: string
  aoAbrir?: (item: Item<T>) => void
  /** Se vier, o detalhe da linha aberta aparece dentro deste elemento em vez de embaixo dela. */
  aoLado?: HTMLElement | null
}

/** A lista de um tipo com tudo o que se faz nela: buscar, criar, duplicar, editar e apagar, sem sair do lugar. */
export function ListaComCriar<T extends Tipo>(props: Props<T>) {
  const { tipo, singular, campos } = props
  const conteudo = useConteudo(tipo, campos, props.abertaDeInicio)
  const [minhaBusca, setMinhaBusca] = useState('')
  const busca = props.busca ?? minhaBusca
  const aoBuscar = props.aoBuscar ?? setMinhaBusca

  if (conteudo.rascunho) {
    const novo = conteudo.rascunho.id === null
    return (
      <FormularioDeConteudo
        key={`${conteudo.rascunho.id}-${conteudo.rascunho.valores.nome}`}
        singular={singular}
        campos={campos}
        inicial={conteudo.rascunho}
        aoSalvar={(pedido) =>
          void conteudo.salvar(pedido).then((salvo) => {
            if (!salvo) return
            aoBuscar(salvo.nome)
            props.aoSalvar?.(salvo, novo)
          })
        }
        cancelar={conteudo.cancelar}
        ocupado={conteudo.ocupado}
        erro={conteudo.erro}
      />
    )
  }
  const todos = conteudo.lista.dados
  if (!todos) return conteudo.lista.erro ? <Erro erro={conteudo.lista.erro} /> : <Carregando />
  const detalhe = (item: Item<T>) => (
    <>
      {props.detalhe(item, todos)}
      {item.origem !== 'SRD' && item.fonte && <p className="ds-rotulo">Fonte: {item.fonte}</p>}
      <div className={estilo.acoes}>
        {props.acao?.(item)}
        <AcoesDoConteudo
          item={item}
          duplicar={() => conteudo.duplicar(item)}
          editar={() => conteudo.editar(item)}
          apagar={() => void conteudo.apagar(item)}
          ocupado={conteudo.ocupado}
        />
      </div>
    </>
  )
  const aberta = todos.find((item) => item.codigo === conteudo.aberta)

  function abrir(chave: string | null) {
    conteudo.abrir(chave)
    const item = todos!.find((i) => i.codigo === chave)
    if (item) props.aoAbrir?.(item)
  }

  return (
    <>
      <Erro erro={conteudo.erro} />
      <ListaDeConteudo
        singular={singular}
        entradas={todos.filter(props.so ?? (() => true)).map(props.entrada)}
        busca={busca}
        aoBuscar={aoBuscar}
        campoDeBusca={props.campoDeBusca}
        exemplo={props.exemplo}
        grupos={props.grupos}
        nomeDosGrupos={props.nomeDosGrupos}
        aberta={conteudo.aberta}
        aoAbrir={abrir}
        aoCriar={conteudo.criar}
        detalhe={props.aoLado === undefined ? detalhe : undefined}
      />
      {props.aoLado && aberta && createPortal(detalhe(aberta), props.aoLado)}
      <ImportarEExportar tipo={tipo} singular={singular} aoImportar={conteudo.lista.recarregar} />
    </>
  )
}
