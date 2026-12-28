import { useState } from 'react'
import { agentes, type Conforto } from '../../api/op'
import { Passos } from '../../sistemas/op/Passos'
import { useDoAgente, type DoAgente } from './contexto'
import estilo from './Combate.module.css'
import dossie from './Dossie.module.css'
import { LinhaDeAtaque } from './LinhaDeAtaque'
import { emMetros } from './nomes'
import { TextoDaRegra } from './TextoDaRegra'
import { useRolagens } from './usarRolagens'

export function Combate() {
  const contexto = useDoAgente()
  return (
    <div className={dossie.folhas}>
      <div className={dossie.coluna}>
        <Ataques contexto={contexto} />
        <Descanso contexto={contexto} />
      </div>
      <div className={dossie.coluna}>
        <Protecao contexto={contexto} />
        <CondicoesDoAgente contexto={contexto} />
      </div>
    </div>
  )
}

type Props = { contexto: DoAgente }

function Ataques({ contexto }: Props) {
  const { agente, catalogo } = contexto
  const rolagens = useRolagens(contexto)
  const usos = agente.escolhas.classe === 'COMBATENTE' ? agente.usosDaClasse : []
  const [pe, setPe] = useState(0)
  const [noDano, setNoDano] = useState(0)
  const uso = usos.find((u) => u.pe === pe)
  return (
    <section className={`ds-folha ${dossie.folha}`} aria-labelledby="titulo-ataques">
      <h2 id="titulo-ataques" className={dossie.titulo}>
        Ataques
      </h2>
      {usos.length > 0 && (
        <fieldset className={estilo.especial}>
          <legend>Ataque Especial no próximo golpe</legend>
          <label className="ds-campo">
            <span>Gastar</span>
            <select value={pe} onChange={(e) => { setPe(Number(e.target.value)); setNoDano(0) }}>
              <option value={0}>nada</option>
              {usos.map((u) => (
                <option key={u.pe} value={u.pe}>
                  {u.pe} PE por +{u.bonus}
                </option>
              ))}
            </select>
          </label>
          {uso && (
            <label className="ds-campo">
              <span>Somar em</span>
              <select value={noDano} onChange={(e) => setNoDano(Number(e.target.value))}>
                {Array.from({ length: uso.bonus / 5 + 1 }, (_, i) => i * 5).map((d) => (
                  <option key={d} value={d}>
                    {[uso.bonus - d > 0 && `+${uso.bonus - d} no ataque`, d > 0 && `+${d} no dano`].filter(Boolean).join(' e ')}
                  </option>
                ))}
              </select>
            </label>
          )}
        </fieldset>
      )}
      <ul className={estilo.lista}>
        {agente.ficha.ataques.map((a, i) => (
          <LinhaDeAtaque
            key={`${a.item}-${a.nome}`} ataque={a} catalogo={catalogo}
            resultado={rolagens.ultimoAtaque?.indice === i ? rolagens.ultimoAtaque : null}
            atacar={() => {
              void rolagens.atacar(i, uso ? uso.bonus - noDano : 0, uso ? noDano : 0)
              setPe(0)
              setNoDano(0)
            }}
          />
        ))}
      </ul>
      <p className="ds-rotulo">Só a arma marcada como em uso no inventário aparece aqui.</p>
    </section>
  )
}

function Protecao({ contexto: { agente, mudar } }: Props) {
  const { ficha } = agente
  const [temporarios, setTemporarios] = useState('')
  const numeros: [string, string | number | null][] = [
    ['Defesa', ficha.defesa], ['Esquiva', ficha.esquiva], ['Bloqueio', ficha.bloqueio], ['Resistência a dano', ficha.resistenciaADano || null],
    ['Deslocamento', emMetros(ficha.deslocamento)], ['Esforço por turno', ficha.limiteDePe],
  ]
  return (
    <section className={`ds-folha ${dossie.folha}`} aria-labelledby="titulo-defesa">
      <h2 id="titulo-defesa" className={dossie.titulo}>
        Defesa
      </h2>
      <dl className={estilo.numeros}>
        {numeros.map(([nome, valor]) => valor !== null && (
          <div key={nome}>
            <dt>{nome}</dt>
            <dd>{valor}</dd>
          </div>
        ))}
      </dl>
      <form
        className={estilo.formulario}
        onSubmit={(e) => {
          e.preventDefault()
          void mudar(() => agentes.mudarRecursos(agente.id, 'PV_TEMPORARIOS', Number(temporarios))).then((ok) => ok && setTemporarios(''))
        }}
      >
        <label className="ds-campo">
          <span>PV temporários</span>
          <input type="number" min={0} max={999} inputMode="numeric" required value={temporarios} onChange={(e) => setTemporarios(e.target.value)} />
        </label>
        <button type="submit" className="ds-botao ds-botao--contorno">
          Pôr
        </button>
      </form>
    </section>
  )
}

function CondicoesDoAgente({ contexto: { agente, catalogo, mudar } }: Props) {
  const [nova, setNova] = useState('')
  const tem = new Set(agente.condicoes.map((c) => c.codigo))
  return (
    <section className={`ds-folha ${dossie.folha}`} aria-labelledby="titulo-condicoes">
      <h2 id="titulo-condicoes" className={dossie.titulo}>
        Condições
      </h2>
      {agente.condicoes.length === 0 ? (
        <p>Nenhuma. Os testes já contam as que você aplicar.</p>
      ) : (
        <ul className={estilo.condicoes}>
          {agente.condicoes.map((c) => (
            <li key={c.codigo}>
              <div>
                <strong>{c.nome}</strong>
                <TextoDaRegra texto={c.descricao} doSistema recolher />
              </div>
              <button
                type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" aria-label={`Tirar ${c.nome}`}
                onClick={() => void mudar(() => agentes.removerCondicao(agente.id, c.codigo))}
              >
                Tirar
              </button>
            </li>
          ))}
        </ul>
      )}
      <form
        className={estilo.formulario}
        onSubmit={(e) => {
          e.preventDefault()
          void mudar(() => agentes.aplicarCondicao(agente.id, nova)).then((ok) => ok && setNova(''))
        }}
      >
        <label className="ds-campo">
          <span>Aplicar condição</span>
          <select value={nova} required onChange={(e) => setNova(e.target.value)}>
            <option value="">Escolha</option>
            {catalogo.condicoes.map((c) => (
              <option key={c.codigo} value={c.codigo}>
                {c.nome}
                {tem.has(c.codigo) && ' (de novo)'}
              </option>
            ))}
          </select>
        </label>
        <button type="submit" className="ds-botao ds-botao--contorno">
          Aplicar
        </button>
      </form>
      {nova && <TextoDaRegra texto={catalogo.condicoes.find((c) => c.codigo === nova)?.descricao} doSistema />}
    </section>
  )
}

const CONFORTOS: Record<Conforto, string> = {
  PRECARIO: 'Precário: metade', NORMAL: 'Normal', CONFORTAVEL: 'Confortável: o dobro', LUXUOSO: 'Luxuoso: o triplo',
}

function Descanso({ contexto: { agente, mudar } }: Props) {
  const [dormir, setDormir] = useState(true)
  const [relaxar, setRelaxar] = useState(true)
  const [conforto, setConforto] = useState<Conforto>('NORMAL')
  const [relaxando, setRelaxando] = useState(1)
  return (
    <section className={`ds-folha ${dossie.folha}`} aria-labelledby="titulo-descanso">
      <h2 id="titulo-descanso" className={dossie.titulo}>
        Entre as cenas
      </h2>
      <div className={estilo.marcas}>
        <label>
          <input type="checkbox" className="ds-marca" checked={dormir} onChange={(e) => setDormir(e.target.checked)} /> Dormir: Vida e Esforço
        </label>
        <label>
          <input type="checkbox" className="ds-marca" checked={relaxar} onChange={(e) => setRelaxar(e.target.checked)} /> Relaxar: Sanidade
        </label>
      </div>
      <label className="ds-campo">
        <span>Conforto do lugar</span>
        <select value={conforto} onChange={(e) => setConforto(e.target.value as Conforto)}>
          {Object.entries(CONFORTOS).map(([codigo, nome]) => (
            <option key={codigo} value={codigo}>
              {nome}
            </option>
          ))}
        </select>
      </label>
      {relaxar && <Passos rotulo="Quantos relaxam juntos, contando você" valor={relaxando} minimo={1} maximo={12} mudar={setRelaxando} />}
      <div className={estilo.botoes}>
        <button
          type="button" className="ds-botao" disabled={!dormir && !relaxar}
          onClick={() => void mudar(() => agentes.descansar(agente.id, {
            acoes: [...(dormir ? ['DORMIR' as const] : []), ...(relaxar ? ['RELAXAR' as const] : [])], conforto, relaxando,
          }))}
        >
          Descansar
        </button>
        <button type="button" className="ds-botao ds-botao--contorno" onClick={() => void mudar(() => agentes.mudarRecursos(agente.id, 'FIM_DA_CENA'))}>
          Só acabar a cena
        </button>
      </div>
      <p className="ds-rotulo">Ao acabar a cena, os PV temporários somem e a contagem de turnos na beira recomeça.</p>
    </section>
  )
}
