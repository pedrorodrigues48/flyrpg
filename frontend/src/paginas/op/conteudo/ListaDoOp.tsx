import { useMemo, useState, type ReactNode, type Ref } from 'react'
import { createPortal } from 'react-dom'
import { conteudos } from '../../../api/fly'
import { conteudoDoOp, type CatalogoDoOp } from '../../../api/op'
import type { PedidoDeConteudo, TipoDoOp } from '../../../api/tipos'
import { AcoesDoConteudo } from '../../../componentes/conteudo/AcoesDoConteudo'
import { rascunhoDe, rascunhoNovo, type Rascunho, type Valores } from '../../../componentes/conteudo/campos'
import { FormularioDeConteudo } from '../../../componentes/conteudo/FormularioDeConteudo'
import { ListaDeConteudo, type Entrada } from '../../../componentes/conteudo/ListaDeConteudo'
import estilo from '../../../componentes/conteudo/ListaDeConteudo.module.css'
import { Erro } from '../../../componentes/Erro'
import { useAcao } from '../../../util/usarDados'
import { catalogoMudou } from '../usarCatalogo'
import { camposDoOp, NOMES_DO_OP } from './camposDoOp'
import { paraCopiar } from './copia'

type Coisa = { codigo: string; nome: string }

type Props<T extends Coisa> = {
  /** O que se cria aqui. Com dois, a lista mistura os dois: arma e item. */
  tipos: [TipoDoOp, TipoDoOp?]
  tipoDe?: (item: T) => TipoDoOp
  catalogo: CatalogoDoOp
  itens: T[]
  entrada: (item: T) => Entrada<T>
  detalhe: (item: T) => ReactNode
  /** O botão principal da linha aberta, ex.: "Escolher". */
  acao?: (item: T) => ReactNode
  /** O que já vem escolhido ao criar: a trilha criada pelo combatente é de combatente. */
  padroes?: Valores
  exemplo?: string
  grupos?: Record<string, string>
  nomeDosGrupos?: string
  busca?: string
  aoBuscar?: (busca: string) => void
  campoDeBusca?: Ref<HTMLInputElement>
  abertaDeInicio?: string | null
  /** Se vier, o que se abre aparece neste lugar em vez de embaixo da linha. */
  aoLado?: HTMLElement | null
}

/** A lista do OP com tudo o que se faz nela: buscar, criar, duplicar, editar e apagar, sem sair do lugar. */
export function ListaDoOp<T extends Coisa>(props: Props<T>) {
  const { tipos, catalogo, itens, padroes, aoLado } = props
  const acao = useAcao()
  const [minhaBusca, setMinhaBusca] = useState('')
  const busca = props.busca ?? minhaBusca
  const aoBuscar = props.aoBuscar ?? setMinhaBusca
  const [aberta, setAberta] = useState(props.abertaDeInicio ?? null)
  const [editando, setEditando] = useState<{ tipo: TipoDoOp; rascunho: Rascunho } | null>(null)
  const donos = useMemo(() => new Map(catalogo.proprios.map((p) => [p.codigo, p])), [catalogo])
  const tipoEditado = editando?.tipo
  const campos = useMemo(() => (tipoEditado ? camposDoOp(tipoEditado, catalogo) : []), [tipoEditado, catalogo])
  const tipoDe = props.tipoDe ?? (() => tipos[0])

  function comecar(tipo: TipoDoOp, rascunho: Rascunho) {
    acao.limparErro()
    setEditando({ tipo, rascunho })
  }
  const criar = (tipo: TipoDoOp) => (nome: string) => {
    const novo = rascunhoNovo(camposDoOp(tipo, catalogo), nome)
    comecar(tipo, { ...novo, valores: { ...novo.valores, ...padroes } })
  }

  async function salvar(pedido: PedidoDeConteudo) {
    if (!editando) return
    const { tipo, rascunho: { id } } = editando
    const salvo = await acao.executar(() => (id === null ? conteudoDoOp.criar(tipo, pedido) : conteudoDoOp.editar(id, pedido)))
    if (!salvo) return
    setEditando(null)
    setAberta(salvo.codigo)
    aoBuscar(salvo.nome)
    catalogoMudou()
  }

  async function apagar(id: number, nome: string) {
    if (!window.confirm(`Apagar ${nome}? Quem já usa continua com isso.`)) return
    if (!(await acao.executar(() => conteudos.apagar(id).then(() => true)))) return
    setAberta(null)
    aoBuscar('')
    catalogoMudou()
  }

  if (editando) {
    return (
      <FormularioDeConteudo
        singular={NOMES_DO_OP[editando.tipo].singular} campos={campos} inicial={editando.rascunho} aoSalvar={(p) => void salvar(p)}
        cancelar={() => setEditando(null)} ocupado={acao.ocupado} erro={acao.erro}
      />
    )
  }

  function detalhe(item: T) {
    const dono = donos.get(item.codigo)
    const tipo = tipoDe(item)
    const abrir = (id: number | null, dados: object, nome: string) =>
      comecar(tipo, rascunhoDe(camposDoOp(tipo, catalogo), { nome: item.nome, fonte: dono?.fonte ?? '', dados }, id, nome))
    return (
      <>
        {props.detalhe(item)}
        {dono?.fonte && <p className="ds-rotulo">Fonte: {dono.fonte}</p>}
        <div className={estilo.acoes}>
          {props.acao?.(item)}
          <AcoesDoConteudo
            item={{ id: dono?.id ?? null, nome: item.nome, origem: dono?.origem ?? 'SRD' }}
            duplicar={() => abrir(null, paraCopiar(item, catalogo), `${item.nome} (cópia)`)}
            editar={() => abrir(dono!.id, item, item.nome)}
            apagar={() => void apagar(dono!.id, item.nome)}
            ocupado={acao.ocupado}
          />
        </div>
      </>
    )
  }

  const [principal, outro] = tipos
  const itemAberto = itens.find((i) => i.codigo === aberta)
  return (
    <>
      <Erro erro={acao.erro} />
      <ListaDeConteudo
        singular={NOMES_DO_OP[principal].singular} busca={busca} aoBuscar={aoBuscar} campoDeBusca={props.campoDeBusca} exemplo={props.exemplo}
        entradas={itens.map((i) => {
          const dono = donos.get(i.codigo)
          return dono ? { ...props.entrada(i), origem: dono.origem, fonte: dono.fonte } : props.entrada(i)
        })}
        nomeDosProntos="Só os do FlyRPG" grupos={props.grupos} nomeDosGrupos={props.nomeDosGrupos} aberta={aberta} aoAbrir={setAberta}
        aoCriar={criar(principal)} tambem={outro && { singular: NOMES_DO_OP[outro].singular, aoCriar: criar(outro) }}
        detalhe={aoLado === undefined ? detalhe : undefined}
      />
      {aoLado && itemAberto && createPortal(detalhe(itemAberto), aoLado)}
    </>
  )
}
