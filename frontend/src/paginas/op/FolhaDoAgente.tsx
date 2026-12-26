import { useState } from 'react'
import { agentes } from '../../api/op'
import { ApagarPersonagem } from '../personagem/ApagarPersonagem'
import { ArquivoDaFicha } from '../personagem/ArquivoDaFicha'
import { useDoAgente, type DoAgente } from './contexto'
import dossie from './Dossie.module.css'
import estilo from './FolhaDoAgente.module.css'
import { LinhaDeAtaque } from './LinhaDeAtaque'
import { ATRIBUTOS_DO_OP, emMetros, testeEscrito, TREINOS } from './nomes'
import { Pentagono } from './Pentagono'
import { useRolagens } from './usarRolagens'

/** A primeira aba: o que se usa o tempo todo, a um toque. */
export function FolhaDoAgente() {
  const contexto = useDoAgente()
  const { agente } = contexto
  const { ficha, escolhas } = agente
  const rolagens = useRolagens(contexto)

  return (
    <>
      <div className={dossie.folhas}>
        <div className={dossie.coluna}>
          <section className={`ds-folha ${dossie.folha}`} aria-labelledby="titulo-atributos">
            <h2 id="titulo-atributos" className={dossie.titulo}>
              Atributos
            </h2>
            <Pentagono
              atributos={escolhas.atributos} teste={(i) => testeEscrito(ficha.atributos[ATRIBUTOS_DO_OP[i]!.codigo])}
              aoRolar={(i) => void rolagens.atributo(ATRIBUTOS_DO_OP[i]!.codigo)}
            />
            <dl className={estilo.numeros}>
              <div>
                <dt>Defesa</dt>
                <dd>{ficha.defesa}</dd>
              </div>
              <div>
                <dt>Deslocamento</dt>
                <dd>{emMetros(ficha.deslocamento)}</dd>
              </div>
              <div>
                <dt>Esforço por turno</dt>
                <dd>{ficha.limiteDePe}</dd>
              </div>
            </dl>
          </section>

          <section className={`ds-folha ${dossie.folha}`} aria-labelledby="titulo-ataques">
            <h2 id="titulo-ataques" className={dossie.titulo}>
              Ataques
            </h2>
            <ul className={estilo.ataques}>
              {ficha.ataques.map((a, i) => (
                <LinhaDeAtaque
                  key={`${a.item}-${a.nome}`} ataque={a} catalogo={contexto.catalogo} atacar={() => void rolagens.atacar(i)}
                  resultado={rolagens.ultimoAtaque?.indice === i ? rolagens.ultimoAtaque : null}
                />
              ))}
            </ul>
          </section>
        </div>

        <Pericias contexto={contexto} rolar={(codigo, pe) => void rolagens.pericia(codigo, pe)} />
      </div>

      <div className={`ds-folha ${dossie.folha} ${estilo.guardar}`}>
        <ArquivoDaFicha id={agente.id} nome={agente.nome} exportar={agentes.exportar} duplicar={agentes.duplicar} />
        <ApagarPersonagem id={agente.id} nome={agente.nome} oQueSome="o agente inteiro, com o diário e a foto" />
      </div>
    </>
  )
}

function Pericias({ contexto, rolar }: { contexto: DoAgente; rolar: (pericia: string, pe: number) => void }) {
  const { agente, catalogo } = contexto
  const { peritas } = agente.escolhas
  const [pe, setPe] = useState(0)
  const doCatalogo = new Map(catalogo.pericias.map((p) => [p.codigo, p]))
  const linhas = [...agente.ficha.pericias].sort((a, b) => doCatalogo.get(a.pericia)!.nome.localeCompare(doCatalogo.get(b.pericia)!.nome, 'pt'))
  return (
    <section className={`ds-folha ${dossie.folha}`} aria-labelledby="titulo-pericias">
      <h2 id="titulo-pericias" className={dossie.titulo}>
        Perícias
      </h2>
      {peritas.length > 0 && agente.usosDaClasse.length > 0 && (
        <label className={`ds-campo ${estilo.perito}`}>
          <span>Perito, em {peritas.map((p) => doCatalogo.get(p)?.nome).join(' e ')}</span>
          <select value={pe} onChange={(e) => setPe(Number(e.target.value))}>
            <option value={0}>Não gastar</option>
            {agente.usosDaClasse.map((u) => (
              <option key={u.pe} value={u.pe}>
                {u.pe} PE, soma {u.dado}
              </option>
            ))}
          </select>
        </label>
      )}
      <ul className={`ds-lista ${estilo.pericias}`}>
        {linhas.map((p) => {
          const info = doCatalogo.get(p.pericia)!
          const perito = peritas.includes(p.pericia)
          return (
            <li key={p.pericia}>
              <button
                type="button"
                className={estilo.pericia}
                data-treino={p.treino}
                disabled={!p.podeUsar}
                title={p.podeUsar ? TREINOS[p.treino] : 'Só com treino'}
                onClick={() => {
                  rolar(p.pericia, perito ? pe : 0)
                  if (perito) setPe(0)
                }}
              >
                <span className={estilo.nomeDaPericia}>
                  {info.nome}
                  <small>
                    {info.siglaDoAtributo}
                    {p.treino !== 'DESTREINADO' && `, ${TREINOS[p.treino].toLowerCase()}`}
                    {perito && ', Perito'}
                  </small>
                </span>
                <span className={estilo.teste}>{p.podeUsar ? testeEscrito(p.teste) : 'só com treino'}</span>
                {p.teste.ficaOMenor && p.podeUsar && <span className="so-leitor">, fica o menor</span>}
              </button>
            </li>
          )
        })}
      </ul>
    </section>
  )
}
