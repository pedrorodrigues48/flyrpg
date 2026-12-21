import { useRef, useState } from 'react'
import { useNavigate } from 'react-router'
import { personagens } from '../../api/fly'
import type { Bonus, Pericia } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { IconeD20 } from '../../componentes/icones/Icones'
import { useBandeja } from '../../dados/contexto'
import { ATRIBUTOS, PERICIAS, infoDoAtributo, sinal } from '../../util/formato'
import { useAcao } from '../../util/usarDados'
import { useDoPersonagem } from './contexto'
import estilo from './Ficha.module.css'
import secoes from './Secoes.module.css'
import { SubirDeNivel } from './SubirDeNivel'

/** As perícias em ordem alfabética, como na ficha de papel, cada uma com a sigla do seu atributo. */
const PERICIAS_EM_ORDEM = (Object.keys(PERICIAS) as Pericia[]).sort((a, b) => PERICIAS[a].nome.localeCompare(PERICIAS[b].nome, 'pt'))

/** Os atributos em volta do hexágono, a partir do topo, no sentido do relógio. */
const ANGULOS = [-90, -30, 30, 90, 150, 210]

export function Ficha() {
  const { id, ficha: completa, recarregarFicha, recarregarEstado, recarregarMagias } = useDoPersonagem()
  const { ficha, personagem, proximoNivel } = completa
  const bandeja = useBandeja()

  function rolar(bonus: number, descricao: string) {
    void bandeja.rolar(`1d20${bonus < 0 ? '-' : '+'}${Math.abs(bonus)}`, descricao)
  }

  return (
    <div className={`ds-pergaminho ${estilo.folha}`}>
      <div className={estilo.grade}>
        <div className={estilo.coluna}>
          <section aria-labelledby="titulo-salvaguardas">
            <h2 id="titulo-salvaguardas" className={`ds-titulo ${estilo.tituloDaLista}`}>
              Salvaguardas
            </h2>
            <ul className="ds-lista">
              {ATRIBUTOS.map((a) => (
                <Linha
                  key={a.codigo}
                  nome={a.nome}
                  bonus={ficha.salvaguardas[a.codigo]}
                  aoRolar={() => rolar(ficha.salvaguardas[a.codigo].valor, `Salvaguarda de ${a.nome}`)}
                />
              ))}
            </ul>
          </section>

          <section className={estilo.nivel} aria-labelledby="titulo-nivel">
            <h2 id="titulo-nivel" className="ds-titulo">
              Nível {personagem.nivel}
            </h2>
            {proximoNivel ? (
              <>
                <p>
                  No nível {proximoNivel.nivel}:{' '}
                  {proximoNivel.ganhos.length ? proximoNivel.ganhos.join(', ') : 'mais pontos de vida'}.
                </p>
                <SubirDeNivel
                  id={id}
                  proximoNivel={proximoNivel}
                  atributos={ficha.atributos}
                  aoSubir={() => {
                    recarregarFicha()
                    recarregarEstado()
                    recarregarMagias()
                  }}
                />
              </>
            ) : (
              <p>Nível máximo. Não há mais para onde subir.</p>
            )}
          </section>

          {ficha.desvantagemEmFurtividade && (
            <p className={estilo.nota}>A armadura vestida dá desvantagem em Furtividade.</p>
          )}
        </div>

        <section className={estilo.roda} aria-labelledby="titulo-atributos">
          <h2 id="titulo-atributos" className="so-leitor">
            Atributos
          </h2>
          <svg className={estilo.hexagono} viewBox="0 0 100 100" preserveAspectRatio="none" aria-hidden="true">
            <polygon points={ANGULOS.map((g) => `${ponto(g).x},${ponto(g).y}`).join(' ')} />
          </svg>
          <div className={estilo.centro}>
            <span className={estilo.rotuloDoCentro}>Proficiência</span>
            <span className="ds-numero">{sinal(ficha.bonusDeProficiencia)}</span>
          </div>
          {ATRIBUTOS.map((a, i) => {
            const valor = ficha.atributos[a.codigo]
            const { x, y } = ponto(ANGULOS[i]!)
            return (
              <button
                key={a.codigo}
                type="button"
                className={`ds-atributo ${estilo.atributo}`}
                style={{ left: `${x}%`, top: `${y}%` }}
                onClick={() => rolar(valor.modificador, `Teste de ${a.nome}`)}
              >
                <span className="ds-atributo__nome">{a.nome}</span>
                <span className="ds-atributo__modificador">{sinal(valor.modificador)}</span>
                <span className="ds-atributo__valor">
                  <span className="so-leitor">valor </span>
                  {valor.valor}
                </span>
              </button>
            )
          })}
        </section>

        <section aria-labelledby="titulo-pericias">
          <h2 id="titulo-pericias" className={`ds-titulo ${estilo.tituloDaLista}`}>
            Perícias
          </h2>
          <ul className="ds-lista">
            {PERICIAS_EM_ORDEM.map((p) => (
              <Linha
                key={p}
                nome={PERICIAS[p].nome}
                sigla={infoDoAtributo(PERICIAS[p].atributo).sigla}
                bonus={ficha.pericias[p]}
                aoRolar={() => rolar(ficha.pericias[p].valor, PERICIAS[p].nome)}
              />
            ))}
          </ul>
          <p className={estilo.legenda}>
            <span className="ds-bonus__marca" data-proficiente aria-hidden="true" /> proficiente
            <span className="ds-bonus__marca" data-proficiente data-especialista aria-hidden="true" /> especialista
          </p>
        </section>
      </div>

      <ApagarPersonagem id={id} nome={personagem.nome} />
    </div>
  )
}

/** Onde fica cada vértice do hexágono, em % da roda. */
function ponto(graus: number) {
  const r = (graus * Math.PI) / 180
  return { x: 50 + 38 * Math.cos(r), y: 50 + 39 * Math.sin(r) }
}

function Linha({ nome, sigla, bonus, aoRolar }: { nome: string; sigla?: string; bonus: Bonus; aoRolar: () => void }) {
  return (
    <li>
      <button type="button" className="ds-bonus" data-proficiente={bonus.proficiente || undefined} onClick={aoRolar}>
        <span
          className="ds-bonus__marca"
          aria-hidden="true"
          data-proficiente={bonus.proficiente || undefined}
          data-especialista={bonus.especialista || undefined}
        />
        <span className="ds-bonus__nome">
          {nome}
          {bonus.especialista ? (
            <span className="so-leitor"> (especialista)</span>
          ) : (
            bonus.proficiente && <span className="so-leitor"> (proficiente)</span>
          )}
        </span>
        <span className="ds-bonus__atributo">{sigla}</span>
        <span className="ds-bonus__valor">{sinal(bonus.valor)}</span>
        <IconeD20 className="ds-bonus__dado" />
      </button>
    </li>
  )
}

function ApagarPersonagem({ id, nome }: { id: number; nome: string }) {
  const dialogo = useRef<HTMLDialogElement>(null)
  const navegar = useNavigate()
  const acao = useAcao()
  const [confirmacao, setConfirmacao] = useState('')

  async function apagar() {
    const ok = await acao.executar(async () => {
      await personagens.apagar(id)
      return true
    })
    if (ok) navegar('/', { replace: true })
  }

  return (
    <section className={estilo.rodape} aria-labelledby="titulo-apagar">
      <h2 id="titulo-apagar" className="so-leitor">
        Apagar
      </h2>
      <p className="ds-rotulo">Apagar tira a ficha, o inventário, as magias e o diário. Não dá para desfazer.</p>
      <button type="button" className="ds-botao ds-botao--perigo ds-botao--pequeno" onClick={() => dialogo.current?.showModal()}>
        Apagar {nome}
      </button>
      <dialog ref={dialogo} aria-labelledby="titulo-confirmar-apagar">
        <form method="dialog" className={secoes.secao} onSubmit={(e) => e.preventDefault()}>
          <h2 id="titulo-confirmar-apagar">Apagar {nome}?</h2>
          <label className="ds-campo">
            <span>Escreva o nome do personagem para confirmar</span>
            <input value={confirmacao} onChange={(e) => setConfirmacao(e.target.value)} autoComplete="off" />
          </label>
          <Erro erro={acao.erro} />
          <div className={secoes.acoes}>
            <button type="button" className="ds-botao ds-botao--contorno" onClick={() => dialogo.current?.close()}>
              Cancelar
            </button>
            <button
              type="button"
              className="ds-botao"
              disabled={confirmacao.trim() !== nome || acao.ocupado}
              onClick={() => void apagar()}
            >
              Apagar para sempre
            </button>
          </div>
        </form>
      </dialog>
    </section>
  )
}
