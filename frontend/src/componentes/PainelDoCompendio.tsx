import { useCallback, useRef, useState, type Ref } from 'react'
import { compendio, conteudos } from '../api/fly'
import type { DadosDeMonstro, MagiaDoCompendio } from '../api/tipos'
import { formatarNumero, metros } from '../util/formato'
import { useCarregar } from '../util/usarDados'
import { AcoesDoConteudo } from './conteudo/AcoesDoConteudo'
import { camposDoItem } from './conteudo/campos'
import { FormularioDeConteudo } from './conteudo/FormularioDeConteudo'
import { entradaDeItem, resumoDaArma } from './conteudo/itens'
import { ListaDeConteudo } from './conteudo/ListaDeConteudo'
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

const maiuscula = (t: string) => t.charAt(0) + t.slice(1).toLowerCase()

function Magias({ busca, aoBuscar, campo }: DaAba) {
  const dados = useCarregar(compendio.todasAsMagias, 'magias-todas')
  const [aberta, setAberta] = useState<string | null>(null)
  if (dados.erro) return <Erro erro={dados.erro} />
  if (!dados.dados) return <p className="discreto">Carregando...</p>
  return (
    <ListaDeConteudo<MagiaDoCompendio>
      singular="magia"
      entradas={dados.dados.map((m) => ({
        chave: m.codigo,
        nome: m.nome,
        origem: 'SRD',
        fonte: 'SRD 5.1',
        resumo: `${m.circulo === 0 ? 'Truque' : `${m.circulo}º círculo`} · ${maiuscula(m.escola)}`,
        valor: m,
      }))}
      busca={busca}
      aoBuscar={aoBuscar}
      campoDeBusca={campo}
      exemplo="Bola de Fogo, evocação..."
      aberta={aberta}
      aoAbrir={setAberta}
      detalhe={(m) => (
        <>
          <p>
            {m.circulo === 0 ? 'Truque' : `${m.circulo}º círculo`} de {maiuscula(m.escola).toLowerCase()}.
          </p>
          {(m.concentracao || m.ritual) && (
            <p>
              {m.concentracao ? 'Exige concentração. ' : ''}
              {m.ritual ? 'Pode ser conjurada como ritual. ' : ''}
            </p>
          )}
          <p>Classes: {m.classes.map((c) => c.charAt(0).toUpperCase() + c.slice(1)).join(', ')}.</p>
        </>
      )}
    />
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
        aberta={itens.aberta}
        aoAbrir={itens.abrir}
        aoCriar={itens.criar}
        detalhe={(item) => (
          <>
            {item.dados.arma && <p>{resumoDaArma(item.dados.arma)}</p>}
            {!item.dados.preco && <p>Sem preço no catálogo.</p>}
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

/** Aqui os monstros são só para consulta: criar é no bestiário da campanha. */
function Monstros({ busca, aoBuscar, campo }: DaAba) {
  const dados = useCarregar(() => conteudos.listar('MONSTRO'), 'conteudos-MONSTRO')
  const [aberta, setAberta] = useState<string | null>(null)
  if (dados.erro) return <Erro erro={dados.erro} />
  if (!dados.dados) return <p className="discreto">Carregando...</p>
  return (
    <ListaDeConteudo<DadosDeMonstro>
      singular="monstro"
      entradas={dados.dados.map((m) => ({
        chave: m.codigo,
        nome: m.nome,
        origem: m.origem,
        fonte: m.fonte,
        resumo: m.dados.tipo,
        destaque: `ND ${m.dados.nd}`,
        valor: m.dados,
      }))}
      busca={busca}
      aoBuscar={aoBuscar}
      campoDeBusca={campo}
      exemplo="goblin, morto-vivo..."
      aberta={aberta}
      aoAbrir={setAberta}
      detalhe={(m) => (
        <>
          <p>
            CA {m.classeDeArmadura} · PV {m.pv}
            {m.dadosDeVida && ` (${m.dadosDeVida})`} · {metros(m.deslocamento)} · {formatarNumero(m.xp)} XP
          </p>
          {m.acoes.split('\n\n').map((trecho, i) => (
            <p key={i}>{trecho}</p>
          ))}
        </>
      )}
    />
  )
}
