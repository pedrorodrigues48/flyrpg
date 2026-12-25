import { useCallback, useRef, useState, type Ref } from 'react'
import { createPortal } from 'react-dom'
import { compendio } from '../api/fly'
import { useCarregar } from '../util/usarDados'
import { Carregando } from './Carregando'
import { camposDoItem } from './conteudo/campos'
import { DetalheDaMagia } from './conteudo/DetalheDaMagia'
import { DetalheDaRaca, DetalheDoAntecedente } from './conteudo/DetalheDaOrigem'
import { DetalheDaSubclasse } from './conteudo/DetalheDaSubclasse'
import { DetalheDoItem } from './conteudo/DetalheDoItem'
import { DetalheDoTalento } from './conteudo/DetalheDoTalento'
import { FichaDoMonstro } from './conteudo/FichaDoMonstro'
import { entradaDeItem, GRUPOS } from './conteudo/itens'
import { ListaComCriar } from './conteudo/ListaComCriar'
import { camposDaMagia, entradaDeMagia } from './conteudo/magias'
import { CAMPOS_DO_MONSTRO, entradaDeMonstro } from './conteudo/monstros'
import { camposDaRaca, camposDoAntecedente, entradaDeAntecedente, entradaDeRaca } from './conteudo/origens'
import { camposDaSubclasseDe, entradaDeSubclasse } from './conteudo/subclasses'
import { CAMPOS_DO_TALENTO, entradaDeTalento } from './conteudo/talentos'
import { Erro } from './Erro'
import { IconeCompendio } from './icones/Icones'
import estilo from './PainelDoCompendio.module.css'

const ABAS = [
  { aba: 'MAGIAS', nome: 'Magias' },
  { aba: 'ITENS', nome: 'Itens' },
  { aba: 'MONSTROS', nome: 'Monstros' },
  { aba: 'RACAS', nome: 'Raças' },
  { aba: 'ANTECEDENTES', nome: 'Antecedentes' },
  { aba: 'SUBCLASSES', nome: 'Subclasses' },
  { aba: 'TALENTOS', nome: 'Talentos' },
] as const

type Aba = (typeof ABAS)[number]['aba']

/** O botão do topo e o painel lateral: o jogador consulta o SRD sem sair da ficha. */
export function CompendioLateral({ classeDoIcone }: { classeDoIcone?: string }) {
  const [aberto, setAberto] = useState(false)
  const botao = useRef<HTMLButtonElement>(null)

  return (
    <>
      <button
        ref={botao}
        type="button"
        aria-expanded={aberto}
        aria-controls="compendio-lateral"
        onClick={() => setAberto((a) => !a)}
      >
        <IconeCompendio className={classeDoIcone} />
        Compêndio
      </button>
      {aberto &&
        createPortal(
          <Painel
            fechar={() => {
              setAberto(false)
              botao.current?.focus()
            }}
          />,
          document.body,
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

  return (
    <aside
      id="compendio-lateral"
      className={`ds-folha ${estilo.painel}`}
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
        <DaAba key={aba} aba={aba} busca={busca} aoBuscar={setBusca} campoDeBusca={campo} />
      </div>
    </aside>
  )
}

const CAMPOS_DA_MAGIA = camposDaMagia()
const CAMPOS_DO_ITEM = camposDoItem('KG')

type PropsDaAba = { busca: string; aoBuscar: (b: string) => void; campoDeBusca: Ref<HTMLInputElement> }

/** Todos os tipos na mesma lista: buscar, criar, duplicar, editar e apagar funcionam igual. */
function DaAba({ aba, ...comum }: PropsDaAba & { aba: Aba }) {
  switch (aba) {
    case 'MAGIAS':
      return (
        <ListaComCriar
          {...comum} tipo="MAGIA" singular="magia" campos={CAMPOS_DA_MAGIA} entrada={entradaDeMagia} exemplo="Bola de Fogo, evocação..."
          detalhe={(m) => <DetalheDaMagia magia={m.dados} classes={m.dados.classes} />}
        />
      )
    case 'ITENS':
      return (
        <ListaComCriar
          {...comum} tipo="ITEM" singular="item" campos={CAMPOS_DO_ITEM} entrada={(i) => entradaDeItem(i, 'KG')} grupos={GRUPOS}
          exemplo="corda, tocha, espada..."
          detalhe={(i, todos) => (
            <DetalheDoItem item={i.dados} efeitos={i.efeitos} nomes={new Map(todos.map((outro) => [outro.codigo, outro.nome]))} />
          )}
        />
      )
    case 'MONSTROS':
      // Os que cada mestre cria aqui já aparecem no bestiário das campanhas dele
      return (
        <ListaComCriar
          {...comum} tipo="MONSTRO" singular="monstro" campos={CAMPOS_DO_MONSTRO} entrada={entradaDeMonstro} exemplo="goblin, morto-vivo..."
          detalhe={(m) => <FichaDoMonstro monstro={m.dados} />}
        />
      )
    case 'TALENTOS':
      return (
        <ListaComCriar
          {...comum} tipo="TALENTO" singular="talento" campos={CAMPOS_DO_TALENTO} entrada={entradaDeTalento}
          detalhe={(t) => <DetalheDoTalento talento={t} />}
        />
      )
    default:
      return <ComOpcoes aba={aba} {...comum} />
  }
}

async function opcoesDosFormularios() {
  const [classes, idiomas, ferramentas] = await Promise.all([compendio.classes(), compendio.idiomas(), compendio.ferramentas()])
  return { classes, idiomas, ferramentas }
}

/** Os tipos cujo formulário precisa das listas de classes, idiomas e ferramentas. */
function ComOpcoes({ aba, ...comum }: PropsDaAba & { aba: 'RACAS' | 'ANTECEDENTES' | 'SUBCLASSES' }) {
  const { dados, erro } = useCarregar(opcoesDosFormularios, 'opcoes-dos-formularios')
  if (!dados) return erro ? <Erro erro={erro} /> : <Carregando />
  if (aba === 'RACAS') {
    return (
      <ListaComCriar
        {...comum} tipo="RACA" singular="raça" campos={camposDaRaca(dados.idiomas, dados.ferramentas)} entrada={entradaDeRaca}
        detalhe={(r) => <DetalheDaRaca raca={r} />}
      />
    )
  }
  if (aba === 'ANTECEDENTES') {
    return (
      <ListaComCriar
        {...comum} tipo="ANTECEDENTE" singular="antecedente" campos={camposDoAntecedente(dados.idiomas, dados.ferramentas)}
        entrada={entradaDeAntecedente} detalhe={(a) => <DetalheDoAntecedente antecedente={a} />}
      />
    )
  }
  return (
    <ListaComCriar
      {...comum} tipo="SUBCLASSE" singular="subclasse" campos={camposDaSubclasseDe(dados.classes)} entrada={entradaDeSubclasse}
      grupos={Object.fromEntries(dados.classes.map((c) => [c.codigo, c.nome]))} nomeDosGrupos="Classe" detalhe={(s) => <DetalheDaSubclasse subclasse={s.dados} />}
    />
  )
}
