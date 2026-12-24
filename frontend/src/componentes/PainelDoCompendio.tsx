import { useCallback, useRef, useState, type Ref } from 'react'
import { AcoesDoConteudo } from './conteudo/AcoesDoConteudo'
import { camposDoItem } from './conteudo/campos'
import { FichaDoMonstro } from './conteudo/FichaDoMonstro'
import { FormularioDeConteudo } from './conteudo/FormularioDeConteudo'
import { DetalheDaMagia } from './conteudo/DetalheDaMagia'
import { DetalheDoItem } from './conteudo/DetalheDoItem'
import { entradaDeItem, GRUPOS } from './conteudo/itens'
import { ListaDeConteudo } from './conteudo/ListaDeConteudo'
import { camposDaMagia, entradaDeMagia } from './conteudo/magias'
import { CAMPOS_DO_MONSTRO, resumoDoMonstro } from './conteudo/monstros'
import { useConteudo } from './conteudo/usarConteudo'
import { Erro } from './Erro'
import estilo from './PainelDoCompendio.module.css'

type Aba = 'MAGIAS' | 'ITENS' | 'MONSTROS'

const ABAS: { aba: Aba; nome: string }[] = [
  { aba: 'MAGIAS', nome: 'Magias' },
  { aba: 'ITENS', nome: 'Itens' },
  { aba: 'MONSTROS', nome: 'Monstros' },
]

/** O botão do topo e o painel lateral: o jogador consulta o SRD sem sair da ficha. */
export function CompendioLateral() {
  const [aberto, setAberto] = useState(false)
  const botao = useRef<HTMLButtonElement>(null)

  return (
    <>
      <button
        ref={botao}
        type="button"
        className="botao-texto"
        aria-expanded={aberto}
        aria-controls="compendio-lateral"
        onClick={() => setAberto((a) => !a)}
      >
        Compêndio
      </button>
      {aberto && (
        <Painel
          fechar={() => {
            setAberto(false)
            botao.current?.focus()
          }}
        />
      )}
    </>
  )
}

function Painel({ fechar }: { fechar: () => void }) {
  const [aba, setAba] = useState<Aba>('MAGIAS')
  const [busca, setBusca] = useState('')
  const jaFocou = useRef(false)

  /** A busca só existe depois que a lista carrega: aí ela pega o foco, uma vez só. */
  const campo = useCallback((input: HTMLInputElement | null) => {
    if (input && !jaFocou.current) {
      jaFocou.current = true
      input.focus()
    }
  }, [])
  const daAba = { busca, aoBuscar: setBusca, campo }

  return (
    <aside
      id="compendio-lateral"
      className={estilo.painel}
      aria-label="Compêndio"
      onKeyDown={(e) => {
        if (e.key === 'Escape') fechar()
      }}
    >
      <div className={estilo.topo}>
        <h2>Compêndio</h2>
        <button type="button" className="botao-texto" onClick={fechar}>
          Fechar
        </button>
      </div>

      <div role="tablist" aria-label="O que buscar" className={estilo.abas}>
        {ABAS.map((a) => (
          <button key={a.aba} type="button" role="tab" aria-selected={a.aba === aba} onClick={() => setAba(a.aba)}>
            {a.nome}
          </button>
        ))}
      </div>

      <div role="tabpanel" aria-label={ABAS.find((a) => a.aba === aba)!.nome} className={estilo.resultados}>
        {aba === 'MAGIAS' && <Magias {...daAba} />}
        {aba === 'ITENS' && <Itens {...daAba} />}
        {aba === 'MONSTROS' && <Monstros {...daAba} />}
      </div>
    </aside>
  )
}

type DaAba = { busca: string; aoBuscar: (b: string) => void; campo: Ref<HTMLInputElement> }

const CAMPOS_DA_MAGIA = camposDaMagia()

function Magias({ busca, aoBuscar, campo }: DaAba) {
  const magias = useConteudo('MAGIA', CAMPOS_DA_MAGIA)
  if (magias.rascunho) {
    return (
      <FormularioDeConteudo
        key={`${magias.rascunho.id}-${magias.rascunho.valores.nome}`}
        singular="magia"
        campos={CAMPOS_DA_MAGIA}
        inicial={magias.rascunho}
        aoSalvar={(pedido) => void magias.salvar(pedido).then((salva) => salva && aoBuscar(salva.nome))}
        cancelar={magias.cancelar}
        ocupado={magias.ocupado}
        erro={magias.erro}
      />
    )
  }
  if (magias.lista.erro) return <Erro erro={magias.lista.erro} />
  if (!magias.lista.dados) return <p className="discreto">Carregando...</p>
  return (
    <>
      <Erro erro={magias.erro} />
      <ListaDeConteudo
        singular="magia"
        entradas={magias.lista.dados.map(entradaDeMagia)}
        busca={busca}
        aoBuscar={aoBuscar}
        campoDeBusca={campo}
        exemplo="Bola de Fogo, evocação..."
        aberta={magias.aberta}
        aoAbrir={magias.abrir}
        aoCriar={magias.criar}
        detalhe={(magia) => (
          <>
            <DetalheDaMagia magia={magia.dados} classes={magia.dados.classes} />
            {magia.origem !== 'SRD' && magia.fonte && <p>Fonte: {magia.fonte}</p>}
            <div className={estilo.acoes}>
              <AcoesDoConteudo
                origem={magia.origem}
                duplicar={() => magias.duplicar(magia)}
                editar={() => magias.editar(magia)}
                apagar={() => void magias.apagar(magia)}
                ocupado={magias.ocupado}
              />
            </div>
          </>
        )}
      />
    </>
  )
}

const CAMPOS_DO_ITEM = camposDoItem('KG')

function Itens({ busca, aoBuscar, campo }: DaAba) {
  const itens = useConteudo('ITEM', CAMPOS_DO_ITEM)
  if (itens.rascunho) {
    return (
      <FormularioDeConteudo
        key={`${itens.rascunho.id}-${itens.rascunho.valores.nome}`}
        singular="item"
        campos={CAMPOS_DO_ITEM}
        inicial={itens.rascunho}
        aoSalvar={(pedido) => void itens.salvar(pedido).then((salvo) => salvo && aoBuscar(salvo.nome))}
        cancelar={itens.cancelar}
        ocupado={itens.ocupado}
        erro={itens.erro}
      />
    )
  }
  if (itens.lista.erro) return <Erro erro={itens.lista.erro} />
  if (!itens.lista.dados) return <p className="discreto">Carregando...</p>
  const nomes = new Map(itens.lista.dados.map((i) => [i.codigo, i.nome]))
  return (
    <>
      <Erro erro={itens.erro} />
      <ListaDeConteudo
        singular="item"
        entradas={itens.lista.dados.map((i) => entradaDeItem(i, 'KG'))}
        busca={busca}
        aoBuscar={aoBuscar}
        campoDeBusca={campo}
        exemplo="corda, tocha, espada..."
        grupos={GRUPOS}
        aberta={itens.aberta}
        aoAbrir={itens.abrir}
        aoCriar={itens.criar}
        detalhe={(item) => (
          <>
            <DetalheDoItem item={item.dados} efeitos={item.efeitos} nomes={nomes} />
            {item.origem !== 'SRD' && item.fonte && <p>Fonte: {item.fonte}</p>}
            <div className={estilo.acoes}>
              <AcoesDoConteudo
                origem={item.origem}
                duplicar={() => itens.duplicar(item)}
                editar={() => itens.editar(item)}
                apagar={() => void itens.apagar(item)}
                ocupado={itens.ocupado}
              />
            </div>
          </>
        )}
      />
    </>
  )
}

/** Os que cada mestre cria aqui já aparecem no bestiário das campanhas dele. */
function Monstros({ busca, aoBuscar, campo }: DaAba) {
  const monstros = useConteudo('MONSTRO', CAMPOS_DO_MONSTRO)
  if (monstros.rascunho) {
    return (
      <FormularioDeConteudo
        key={`${monstros.rascunho.id}-${monstros.rascunho.valores.nome}`}
        singular="monstro"
        campos={CAMPOS_DO_MONSTRO}
        inicial={monstros.rascunho}
        aoSalvar={(pedido) => void monstros.salvar(pedido).then((salvo) => salvo && aoBuscar(salvo.nome))}
        cancelar={monstros.cancelar}
        ocupado={monstros.ocupado}
        erro={monstros.erro}
      />
    )
  }
  if (monstros.lista.erro) return <Erro erro={monstros.lista.erro} />
  if (!monstros.lista.dados) return <p className="discreto">Carregando...</p>
  return (
    <>
      <Erro erro={monstros.erro} />
      <ListaDeConteudo
        singular="monstro"
        entradas={monstros.lista.dados.map((m) => ({
          chave: m.codigo,
          nome: m.nome,
          origem: m.origem,
          fonte: m.fonte,
          resumo: resumoDoMonstro(m.dados),
          destaque: `ND ${m.dados.nd}`,
          valor: m,
        }))}
        busca={busca}
        aoBuscar={aoBuscar}
        campoDeBusca={campo}
        exemplo="goblin, morto-vivo..."
        aberta={monstros.aberta}
        aoAbrir={monstros.abrir}
        aoCriar={monstros.criar}
        detalhe={(monstro) => (
          <>
            <FichaDoMonstro monstro={monstro.dados} />
            {monstro.origem !== 'SRD' && monstro.fonte && <p>Fonte: {monstro.fonte}</p>}
            <div className={estilo.acoes}>
              <AcoesDoConteudo
                origem={monstro.origem}
                duplicar={() => monstros.duplicar(monstro)}
                editar={() => monstros.editar(monstro)}
                apagar={() => void monstros.apagar(monstro)}
                ocupado={monstros.ocupado}
              />
            </div>
          </>
        )}
      />
    </>
  )
}
