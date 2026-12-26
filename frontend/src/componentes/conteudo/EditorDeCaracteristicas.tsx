import { useState } from 'react'
import type { QuandoDoExtra, RegraDeCaracteristica, TipoDeDano, UsosDaRegra } from '../../api/tipos'
import { ATRIBUTOS, TIPOS_DE_DANO } from '../../util/formato'
import { daLista, opcoesDe } from './campos'
import { EditorDeEfeitos } from './EditorDeEfeitos'
import { TODOS_OS_EFEITOS } from './efeitos'
import { caracteristicaNova } from './subclasses'
import estilo from './FormularioDeConteudo.module.css'

const QUANDO: Record<QuandoDoExtra, string> = {
  ARMA: 'Qualquer arma',
  CORPO_A_CORPO: 'Só corpo a corpo',
  FURTIVO: 'Acuidade ou à distância',
}

/** As características da subclasse, uma embaixo da outra. Só a que está sendo mexida aparece inteira. */
export function EditorDeCaracteristicas({ valor, aoMudar }: { valor: string; aoMudar: (valor: string) => void }) {
  const lista = daLista<RegraDeCaracteristica>(valor)
  const [abertas, setAbertas] = useState<boolean[]>(() => lista.map((c) => !c.nome))
  const abrir = (i: number, aberta: boolean) => setAbertas((atual) => lista.map((_, j) => (i === j ? aberta : (atual[j] ?? false))))
  // Sem nenhuma, a lista vai vazia e a API explica: melhor que sumir do pedido
  const guardar = (nova: RegraDeCaracteristica[]) => aoMudar(JSON.stringify(nova))

  return (
    <div role="group" aria-label="Características" className={estilo.editor}>
      <span className={estilo.rotulo}>Características</span>
      {lista.map((c, i) => (
        <details
          key={i}
          className={estilo.parte}
          open={abertas[i] ?? false}
          onToggle={(e) => {
            if (e.currentTarget.open !== (abertas[i] ?? false)) abrir(i, e.currentTarget.open)
          }}
          onInvalidCapture={() => abrir(i, true)}
        >
          <summary>
            <strong>{c.nome || 'Sem nome'}</strong> <span className="ds-rotulo">{c.nivel}º nível</span>
          </summary>
          <Uma
            de={c}
            aoMudar={(novo) => guardar(lista.map((x, j) => (i === j ? { ...x, ...novo } : x)))}
            tirar={() => {
              setAbertas((atual) => atual.filter((_, j) => j !== i))
              guardar(lista.filter((_, j) => j !== i))
            }}
          />
        </details>
      ))}
      <button
        type="button"
        className="ds-botao ds-botao--contorno ds-botao--pequeno"
        onClick={() => {
          setAbertas([...lista.map(() => false), true])
          guardar([...lista, caracteristicaNova(lista.at(-1)?.nivel ?? 1)])
        }}
      >
        Somar característica
      </button>
    </div>
  )
}

type Props = { de: RegraDeCaracteristica; aoMudar: (novo: Partial<RegraDeCaracteristica>) => void; tirar: () => void }

/** Uma do SRD duplicada pode mudar com o nível; o formulário edita só o caso simples e preserva o resto. */
const usosSimples = (u: UsosDaRegra | null) => !u || (Object.keys(u.faixas).length <= 1 && !u.vezesONivel && !u.base)

function Uma({ de: c, aoMudar, tirar }: Props) {
  const efeitos = c.efeitos[0]?.efeitos ?? []
  const usos = c.usos
  const extra = c.danoExtra
  const mudarUsos = (novo: Partial<UsosDaRegra>) =>
    aoMudar({ usos: { base: 0, faixas: { [c.nivel]: 1 }, atributo: null, vezesONivel: 0, curtoDesde: null, descanso: 'LONGO', ...usos, ...novo } })

  function trocarNivel(nivel: number) {
    const mudar = <T,>(faixas: Record<string, T>) =>
      Object.keys(faixas).length === 1 ? { [nivel]: Object.values(faixas)[0]! } : faixas
    aoMudar({
      nivel,
      efeitos: c.efeitos.length === 1 ? [{ nivel, efeitos }] : c.efeitos,
      usos: usos && { ...usos, faixas: mudar(usos.faixas) },
      danoExtra: extra && { ...extra, dados: mudar(extra.dados) },
    })
  }

  return (
    <div className={estilo.editor}>
      <div className={estilo.linha}>
        <label className="ds-campo">
          <span>Nome da característica</span>
          <input value={c.nome} required maxLength={80} autoComplete="off" onChange={(e) => aoMudar({ nome: e.target.value })} />
        </label>
        <label className="ds-campo">
          <span>Nível</span>
          <input type="number" min={1} max={20} required value={c.nivel || ''} onChange={(e) => trocarNivel(Number(e.target.value))} />
        </label>
      </div>
      <label className="ds-campo">
        <span>O que faz</span>
        <textarea rows={4} value={c.descricao} maxLength={10000} onChange={(e) => aoMudar({ descricao: e.target.value })} />
      </label>

      <details className={estilo.mais}>
        <summary>Na ficha: efeitos, usos e dano</summary>
        <div className={estilo.escondidos}>
          {c.efeitos.length <= 1 ? (
            <EditorDeEfeitos
              tipos={TODOS_OS_EFEITOS}
              efeitos={efeitos}
              aoMudar={(novos) => aoMudar({ efeitos: novos.length ? [{ nivel: c.nivel, efeitos: novos }] : [] })}
            />
          ) : (
            <p className="ds-rotulo">Os efeitos mudam com o nível e continuam como no original.</p>
          )}

          {usosSimples(usos) ? (
            <div className={estilo.linha}>
              <label className="ds-campo">
                <span>Usos</span>
                <select
                  value={!usos ? '' : (usos.atributo ?? 'NUMERO')}
                  onChange={(e) => {
                    const v = e.target.value
                    if (!v) aoMudar({ usos: null, ativavel: false })
                    else if (v === 'NUMERO') mudarUsos({ atributo: null, faixas: { [c.nivel]: 1 } })
                    else mudarUsos({ atributo: v as UsosDaRegra['atributo'], faixas: {} })
                  }}
                >
                  <option value="">Sem contador</option>
                  <option value="NUMERO">Um número</option>
                  {ATRIBUTOS.map((a) => (
                    <option key={a.codigo} value={a.codigo}>
                      Modificador de {a.nome}
                    </option>
                  ))}
                </select>
              </label>
              {usos && !usos.atributo && (
                <label className="ds-campo">
                  <span>Quantos</span>
                  <input
                    type="number" min={1} max={100} required value={Object.values(usos.faixas)[0] || ''}
                    onChange={(e) => mudarUsos({ faixas: { [c.nivel]: Number(e.target.value) } })}
                  />
                </label>
              )}
              {usos && (
                <label className="ds-campo">
                  <span>Volta no descanso</span>
                  <select value={usos.descanso} onChange={(e) => mudarUsos({ descanso: e.target.value as 'CURTO' | 'LONGO' })}>
                    <option value="LONGO">Longo</option>
                    <option value="CURTO">Curto ou longo</option>
                  </select>
                </label>
              )}
              {usos && efeitos.length > 0 && (
                <label className="ds-campo">
                  <span>Os efeitos valem</span>
                  <select value={String(c.ativavel ?? false)} onChange={(e) => aoMudar({ ativavel: e.target.value === 'true' })}>
                    <option value="false">Sempre</option>
                    <option value="true">Só depois de usar, até encerrar</option>
                  </select>
                </label>
              )}
            </div>
          ) : (
            <p className="ds-rotulo">Os usos mudam com o nível e continuam como no original.</p>
          )}

          {extra && Object.keys(extra.dados).length > 1 ? (
            <p className="ds-rotulo">O dano a mais muda com o nível e continua como no original.</p>
          ) : (
            <div className={estilo.linha}>
              <label className="ds-campo">
                <span>Dano a mais no ataque (opcional)</span>
                <input
                  value={extra ? Object.values(extra.dados)[0] : ''} maxLength={30} autoComplete="off" placeholder="1d8"
                  onChange={(e) => aoMudar({
                    danoExtra: e.target.value
                      ? { quando: 'ARMA', tipo: null, sempre: false, ...extra, dados: { [c.nivel]: e.target.value } } : null,
                  })}
                />
              </label>
              {extra && (
                <>
                  <label className="ds-campo">
                    <span>Tipo de dano</span>
                    <select value={extra.tipo ?? ''} onChange={(e) => aoMudar({ danoExtra: { ...extra, tipo: (e.target.value || null) as TipoDeDano | null } })}>
                      <option value="">O mesmo da arma</option>
                      {opcoesDe(TIPOS_DE_DANO).map((o) => <option key={o.valor} value={o.valor}>{o.nome}</option>)}
                    </select>
                  </label>
                  <label className="ds-campo">
                    <span>Em quais ataques</span>
                    <select value={extra.quando} onChange={(e) => aoMudar({ danoExtra: { ...extra, quando: e.target.value as QuandoDoExtra } })}>
                      {opcoesDe(QUANDO).map((o) => <option key={o.valor} value={o.valor}>{o.nome}</option>)}
                    </select>
                  </label>
                  <label className="ds-campo">
                    <span>Quando entra</span>
                    <select value={String(extra.sempre)} onChange={(e) => aoMudar({ danoExtra: { ...extra, sempre: e.target.value === 'true' } })}>
                      <option value="false">Quando eu marcar</option>
                      <option value="true">Sempre</option>
                    </select>
                  </label>
                </>
              )}
            </div>
          )}
        </div>
      </details>
      <div>
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={tirar}>
          Tirar {c.nome || 'esta característica'}
        </button>
      </div>
    </div>
  )
}
