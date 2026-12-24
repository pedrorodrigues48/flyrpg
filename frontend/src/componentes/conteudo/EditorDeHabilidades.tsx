import { useState } from 'react'
import type { Atributo, DanoDaHabilidade, Habilidade, QuandoDoDano, TipoDeDano } from '../../api/tipos'
import { ATRIBUTOS, TIPOS_DE_DANO } from '../../util/formato'
import { daLista, emLista, opcoesDe } from './campos'
import { numerosDa, ONDE, QUANDO_DO_DANO } from './monstros'
import estilo from './FormularioDeConteudo.module.css'

const NOVA: Habilidade = { nome: '', onde: 'ACAO', uso: null, descricao: '', ataque: null, salvaguarda: null, danos: [] }
const MAXIMO_DE_DANOS = 6

/** Os traços e as ações do monstro. Cada um fica recolhido: só o que está sendo mexido aparece inteiro. */
export function EditorDeHabilidades({ valor, aoMudar }: { valor: string; aoMudar: (valor: string) => void }) {
  const lista = daLista<Habilidade>(valor)
  const [abertas, setAbertas] = useState<boolean[]>([])
  const abrir = (i: number, aberta: boolean) => setAbertas((atual) => lista.map((_, j) => (i === j ? aberta : (atual[j] ?? false))))

  return (
    <div role="group" aria-label="Traços e ações" className={estilo.editor}>
      <span className={estilo.rotulo}>Traços e ações</span>
      {lista.map((h, i) => (
        <details
          key={i}
          className={estilo.parte}
          open={abertas[i] ?? false}
          onToggle={(e) => {
            // O navegador também avisa quando fomos nós que abrimos
            if (e.currentTarget.open !== (abertas[i] ?? false)) abrir(i, e.currentTarget.open)
          }}
          onInvalidCapture={() => abrir(i, true)}
        >
          <summary>
            <strong>{h.nome || 'Sem nome'}</strong> <span className="ds-rotulo">{[ONDE[h.onde], numerosDa(h)].filter(Boolean).join(' · ')}</span>
          </summary>
          <UmaHabilidade
            habilidade={h}
            aoMudar={(novo) => aoMudar(emLista(lista.map((x, j) => (i === j ? { ...x, ...novo } : x))))}
            tirar={() => {
              setAbertas((atual) => atual.filter((_, j) => j !== i))
              aoMudar(emLista(lista.filter((_, j) => j !== i)))
            }}
          />
        </details>
      ))}
      <button
        type="button"
        className="ds-botao ds-botao--contorno ds-botao--pequeno"
        onClick={() => {
          setAbertas([...lista.map(() => false), true])
          aoMudar(emLista([...lista, NOVA]))
        }}
      >
        Somar traço ou ação
      </button>
    </div>
  )
}

type Props = { habilidade: Habilidade; aoMudar: (novo: Partial<Habilidade>) => void; tirar: () => void }

function UmaHabilidade({ habilidade: h, aoMudar, tirar }: Props) {
  const mudarDano = (i: number, novo: Partial<DanoDaHabilidade>) =>
    aoMudar({ danos: h.danos.map((d, j) => (i === j ? { ...d, ...novo } : d)) })

  function trocarSalvaguarda(atributo: string) {
    aoMudar({ salvaguarda: atributo ? { cd: 12, aoPassar: 'METADE', ...h.salvaguarda, atributo: atributo as Atributo } : null })
  }

  return (
    <div className={estilo.editor}>
      <div className={estilo.linha}>
        <label className="ds-campo">
          <span>Nome da ação</span>
          <input value={h.nome} required maxLength={80} autoComplete="off" placeholder="Mordida" onChange={(e) => aoMudar({ nome: e.target.value })} />
        </label>
        <label className="ds-campo">
          <span>O que é</span>
          <select value={h.onde} onChange={(e) => aoMudar({ onde: e.target.value as Habilidade['onde'] })}>
            {opcoesDe(ONDE).map((o) => <option key={o.valor} value={o.valor}>{o.nome}</option>)}
          </select>
        </label>
        <label className="ds-campo">
          <span>Bônus para acertar</span>
          <input
            type="number" min={-10} max={30} value={h.ataque ?? ''} placeholder="não ataca"
            onChange={(e) => aoMudar({ ataque: e.target.value === '' ? null : Number(e.target.value) })}
          />
        </label>
        <label className="ds-campo">
          <span>Uso (opcional)</span>
          <input value={h.uso ?? ''} maxLength={60} autoComplete="off" placeholder="3/dia" onChange={(e) => aoMudar({ uso: e.target.value || null })} />
        </label>
      </div>

      {h.danos.map((d, i) => (
        <div key={i} className={estilo.dano} role="group" aria-label={`Dano ${i + 1}`}>
          <label className="ds-campo">
            <span>Dano</span>
            <input value={d.dados} required maxLength={30} autoComplete="off" placeholder="1d6+2" onChange={(e) => mudarDano(i, { dados: e.target.value })} />
          </label>
          <label className="ds-campo">
            <span>Tipo de dano</span>
            <select value={d.tipo ?? ''} onChange={(e) => mudarDano(i, { tipo: (e.target.value || null) as TipoDeDano | null })}>
              <option value="">O mesmo da arma</option>
              {opcoesDe(TIPOS_DE_DANO).map((o) => <option key={o.valor} value={o.valor}>{o.nome}</option>)}
            </select>
          </label>
          <label className="ds-campo">
            <span>Quando vale</span>
            <select value={d.quando} onChange={(e) => mudarDano(i, { quando: e.target.value as QuandoDoDano })}>
              {opcoesDe(QUANDO_DO_DANO).map((o) => <option key={o.valor} value={o.valor}>{o.nome}</option>)}
            </select>
          </label>
          <button type="button" className="ds-botao ds-botao--contorno" onClick={() => aoMudar({ danos: h.danos.filter((_, j) => j !== i) })}>
            Tirar
          </button>
        </div>
      ))}
      {h.danos.length < MAXIMO_DE_DANOS && (
        <div>
          <button
            type="button"
            className="ds-botao ds-botao--contorno ds-botao--pequeno"
            onClick={() => aoMudar({
              danos: [...h.danos, { dados: '', tipo: 'CORTANTE', quando: h.ataque === null && h.salvaguarda ? 'SALVAGUARDA' : 'SEMPRE' }],
            })}
          >
            Somar dano
          </button>
        </div>
      )}

      <div className={estilo.linha}>
        <label className="ds-campo">
          <span>Salvaguarda do alvo</span>
          <select value={h.salvaguarda?.atributo ?? ''} onChange={(e) => trocarSalvaguarda(e.target.value)}>
            <option value="">Nenhuma</option>
            {ATRIBUTOS.map((a) => <option key={a.codigo} value={a.codigo}>{a.nome}</option>)}
          </select>
        </label>
        {h.salvaguarda && (
          <>
            <label className="ds-campo">
              <span>CD</span>
              <input
                type="number" min={1} max={40} required value={h.salvaguarda.cd || ''}
                onChange={(e) => aoMudar({ salvaguarda: { ...h.salvaguarda!, cd: Number(e.target.value) } })}
              />
            </label>
            <label className="ds-campo">
              <span>Se passar</span>
              <select
                value={h.salvaguarda.aoPassar}
                onChange={(e) => aoMudar({ salvaguarda: { ...h.salvaguarda!, aoPassar: e.target.value as 'METADE' | 'NADA' } })}
              >
                <option value="METADE">Metade</option>
                <option value="NADA">Nada</option>
              </select>
            </label>
          </>
        )}
      </div>

      <label className="ds-campo">
        <span>O que faz (opcional)</span>
        <textarea rows={3} value={h.descricao} maxLength={5000} onChange={(e) => aoMudar({ descricao: e.target.value })} />
      </label>
      <div>
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={tirar}>
          Tirar {h.nome || 'esta ação'}
        </button>
      </div>
    </div>
  )
}
