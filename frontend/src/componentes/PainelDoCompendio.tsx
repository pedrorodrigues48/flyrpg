import { useEffect, useRef, useState } from 'react'
import { compendio } from '../api/fly'
import type { ItemDoCompendio, MagiaDoCompendio, Monstro } from '../api/tipos'
import { CATEGORIAS, MOEDAS, formatarNumero, metros } from '../util/formato'
import { normalizar } from '../util/monstros'
import { useCarregar } from '../util/usarDados'
import { Erro } from './Erro'
import estilo from './PainelDoCompendio.module.css'

type Aba = 'MAGIAS' | 'ITENS' | 'MONSTROS'

const ABAS: { aba: Aba; nome: string }[] = [
  { aba: 'MAGIAS', nome: 'Magias' },
  { aba: 'ITENS', nome: 'Itens' },
  { aba: 'MONSTROS', nome: 'Monstros' },
]

const MAXIMO_NA_LISTA = 40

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
  const campo = useRef<HTMLInputElement>(null)

  useEffect(() => {
    campo.current?.focus()
  }, [])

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

      <label className="campo">
        <span>Buscar</span>
        <input
          ref={campo}
          value={busca}
          onChange={(e) => setBusca(e.target.value)}
          placeholder="Bola de Fogo, corda, goblin..."
          autoComplete="off"
          spellCheck={false}
        />
      </label>

      <div role="tablist" aria-label="O que buscar" className={estilo.abas}>
        {ABAS.map((a) => (
          <button key={a.aba} type="button" role="tab" aria-selected={a.aba === aba} onClick={() => setAba(a.aba)}>
            {a.nome}
          </button>
        ))}
      </div>

      <div role="tabpanel" aria-label={ABAS.find((a) => a.aba === aba)!.nome} className={estilo.resultados}>
        {aba === 'MAGIAS' && <Magias termo={normalizar(busca.trim())} />}
        {aba === 'ITENS' && <Itens termo={normalizar(busca.trim())} />}
        {aba === 'MONSTROS' && <Monstros termo={normalizar(busca.trim())} />}
      </div>
    </aside>
  )
}

/** Uma lista filtrada em que um item abre os detalhes embaixo dele. */
function Lista<T>({
  itens,
  termo,
  nomeDe,
  chaveDe,
  resumo,
  detalhe,
  vazio,
}: {
  itens: T[]
  termo: string
  nomeDe: (i: T) => string
  chaveDe: (i: T) => string
  resumo: (i: T) => string
  detalhe: (i: T) => React.ReactNode
  vazio: string
}) {
  const [aberto, setAberto] = useState<string | null>(null)
  const achados = itens.filter((i) => !termo || normalizar(nomeDe(i)).includes(termo))
  if (achados.length === 0) return <p>{termo ? `Nada com "${termo}".` : vazio}</p>
  return (
    <>
      <ul className={estilo.lista}>
        {achados.slice(0, MAXIMO_NA_LISTA).map((i) => {
          const chave = chaveDe(i)
          return (
            <li key={chave}>
              <button type="button" className={estilo.item} aria-expanded={aberto === chave} onClick={() => setAberto(aberto === chave ? null : chave)}>
                <strong>{nomeDe(i)}</strong>
                <span className="discreto">{resumo(i)}</span>
              </button>
              {aberto === chave && <div className={estilo.detalhe}>{detalhe(i)}</div>}
            </li>
          )
        })}
      </ul>
      {achados.length > MAXIMO_NA_LISTA && (
        <p className="discreto">Mostrando {MAXIMO_NA_LISTA} de {achados.length}. Digite mais letras para afinar.</p>
      )}
    </>
  )
}

const maiuscula = (t: string) => t.charAt(0) + t.slice(1).toLowerCase()

function Magias({ termo }: { termo: string }) {
  const dados = useCarregar(compendio.todasAsMagias, 'magias-todas')
  if (dados.erro) return <Erro erro={dados.erro} />
  if (!dados.dados) return <p className="discreto">Carregando...</p>
  return (
    <Lista<MagiaDoCompendio>
      itens={dados.dados}
      termo={termo}
      nomeDe={(m) => m.nome}
      chaveDe={(m) => m.codigo}
      resumo={(m) => `${m.circulo === 0 ? 'Truque' : `${m.circulo}º círculo`} · ${maiuscula(m.escola)}`}
      vazio="Nenhuma magia no catálogo."
      detalhe={(m) => (
        <>
          <p>
            {m.circulo === 0 ? 'Truque' : `${m.circulo}º círculo`} de {maiuscula(m.escola).toLowerCase()}.
          </p>
          <p>
            {m.concentracao ? 'Exige concentração. ' : ''}
            {m.ritual ? 'Pode ser conjurada como ritual. ' : ''}
          </p>
          <p>Classes: {m.classes.map((c) => c.charAt(0).toUpperCase() + c.slice(1)).join(', ')}.</p>
        </>
      )}
    />
  )
}

function Itens({ termo }: { termo: string }) {
  const dados = useCarregar(() => compendio.itens('KG'), 'itens-kg')
  if (dados.erro) return <Erro erro={dados.erro} />
  if (!dados.dados) return <p className="discreto">Carregando...</p>
  return (
    <Lista<ItemDoCompendio>
      itens={dados.dados}
      termo={termo}
      nomeDe={(i) => i.nome}
      chaveDe={(i) => i.codigo}
      resumo={(i) => CATEGORIAS[i.categoria]}
      vazio="Nenhum item no catálogo."
      detalhe={(i) => (
        <>
          <p>
            {CATEGORIAS[i.categoria]} · {formatarNumero(i.peso)} kg
          </p>
          <p>{i.preco ? `${formatarNumero(i.preco.quantidade)} ${MOEDAS.find((m) => m.codigo === i.preco!.moeda)?.nome.toLowerCase()}` : 'Sem preço no catálogo.'}</p>
        </>
      )}
    />
  )
}

function Monstros({ termo }: { termo: string }) {
  const dados = useCarregar(compendio.monstros, 'monstros-srd')
  if (dados.erro) return <Erro erro={dados.erro} />
  if (!dados.dados) return <p className="discreto">Carregando...</p>
  return (
    <Lista<Monstro>
      itens={dados.dados}
      termo={termo}
      nomeDe={(m) => m.nome}
      chaveDe={(m) => m.codigo ?? m.nome}
      resumo={(m) => `ND ${m.nd} · ${m.tipo}`}
      vazio="Nenhum monstro no catálogo."
      detalhe={(m) => (
        <>
          <p>
            CA {m.classeDeArmadura} · PV {m.pv} ({m.dadosDeVida}) · {metros(m.deslocamento)} · {formatarNumero(m.xp)} XP
          </p>
          {m.acoes.split('\n\n').map((trecho) => (
            <p key={trecho}>{trecho}</p>
          ))}
        </>
      )}
    />
  )
}
