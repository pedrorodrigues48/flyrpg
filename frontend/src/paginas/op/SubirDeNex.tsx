import { useEffect, useRef, useState } from 'react'
import { agentes, type Agente, type AtributoDoOp, type Elemento, type PedidoDeNex } from '../../api/op'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { useAcao, useCarregar } from '../../util/usarDados'
import type { DoAgente } from './contexto'
import { DetalheDaTrilha, DetalheDoPoder, DetalheDoRitual } from './Detalhes'
import { entradaDePoder, entradaDeRitual, entradaDeTrilha } from './entradas'
import { Escolher } from './Escolher'
import { MarcarPericias } from './MarcarPericias'
import { ATRIBUTOS_DO_OP, ehDoSistema, ELEMENTOS } from './nomes'
import { TextoDaRegra } from './TextoDaRegra'
import { useAoMudarCatalogo } from './usarCatalogo'
import estilo from './SubirDeNex.module.css'

const PEDE_PARANORMAL = 'transcender'
const APRENDER_RITUAL = 'aprender-ritual'

/** O que o próximo passo pede, num lugar só. A API confere e devolve a ficha nova. */
export function SubirDeNex({ agente, catalogo, mudar, fechar }: DoAgente & { fechar: () => void }) {
  const dialogo = useRef<HTMLDialogElement>(null)
  const opcoes = useCarregar(() => agentes.opcoesDoNex(agente.id), `nex-${agente.id}-${agente.ficha.nex}`)
  useAoMudarCatalogo(opcoes.recarregar)
  const acao = useAcao()
  const [pedido, setPedido] = useState<PedidoDeNex>({})
  const [outraTrilha, setOutraTrilha] = useState(false)
  // O passo de quando a janela abriu: depois de subir, o do agente já é outro
  const [passo] = useState(agente.proximoNex!)
  const [subiu, setSubiu] = useState<{ antes: Agente; depois: Agente } | null>(null)
  const marcar = (parte: PedidoDeNex) => setPedido((p) => ({ ...p, ...parte }))

  useEffect(() => dialogo.current?.showModal(), [])

  async function subir() {
    const depois = await acao.executar(() => agentes.subirDeNex(agente.id, pedido))
    if (!depois) return
    setSubiu({ antes: agente, depois })
    void mudar(() => Promise.resolve(depois))
  }

  const { ganhos } = passo
  const versatil = ganhos.includes('VERSATILIDADE')
  const comPoder = ganhos.includes('PODER') || (versatil && !outraTrilha)
  const comParanormal = comPoder && pedido.poder === PEDE_PARANORMAL
  const daClasse = catalogo.trilhas.filter((t) => t.classe === agente.escolhas.classe)
  const pede = opcoes.dados?.poderes[(comParanormal ? pedido.poderParanormal : pedido.poder) ?? '']?.pede ?? null
  const rituais = passo.rituais + (comParanormal && pedido.poderParanormal === APRENDER_RITUAL ? 1 : 0)
  const treinadas = Object.keys(agente.escolhas.treinos)

  const oQueFalta = (codigo: string) => {
    const falta = opcoes.dados?.poderes[codigo]?.falta ?? []
    return falta.length > 0 ? `Ainda não dá: ${falta.join(', ')}.` : undefined
  }

  return (
    <dialog ref={dialogo} className={estilo.janela} aria-labelledby="titulo-nex" onClose={fechar}>
      {subiu ? (
        <Subiu {...subiu} fechar={() => dialogo.current?.close()} />
      ) : (
        <div className={estilo.partes}>
          <h2 id="titulo-nex">Subir para NEX {passo.nex}%</h2>
          {!opcoes.dados ? (
            opcoes.erro ? <Erro erro={opcoes.erro} /> : <Carregando />
          ) : (
            <>
              {passo.podeAumentarAtributo && (
                <label className="ds-campo">
                  <span>Atributo que aumenta em 1</span>
                  <select value={pedido.atributo ?? ''} onChange={(e) => marcar({ atributo: (e.target.value || undefined) as AtributoDoOp | undefined, periciaNova: undefined })}>
                    <option value="">Escolha</option>
                    {ATRIBUTOS_DO_OP.map((a) => (
                      <option key={a.codigo} value={a.codigo}>
                        {a.nome} ({agente.escolhas.atributos[a.chave]})
                      </option>
                    ))}
                  </select>
                </label>
              )}
              {pedido.atributo === 'INTELECTO' && (
                <label className="ds-campo">
                  <span>Perícia nova, pelo Intelecto</span>
                  <select value={pedido.periciaNova ?? ''} onChange={(e) => marcar({ periciaNova: e.target.value || undefined })}>
                    <option value="">Escolha</option>
                    {catalogo.pericias.filter((p) => !treinadas.includes(p.codigo)).map((p) => (
                      <option key={p.codigo} value={p.codigo}>
                        {p.nome}
                      </option>
                    ))}
                  </select>
                </label>
              )}

              {passo.escolheTrilha && (
                <Escolher
                  titulo="Trilha" tipo="TRILHA" catalogo={catalogo} padroes={{ classe: agente.escolhas.classe }} itens={daClasse} entrada={entradaDeTrilha} detalhe={(t) => <DetalheDaTrilha trilha={t} />}
                  escolhidos={pedido.trilha ? [pedido.trilha] : []} mudar={([trilha]) => marcar({ trilha })}
                />
              )}
              {ganhos.includes('TRILHA') && !passo.escolheTrilha && <GanhoDaTrilha agente={agente} catalogo={catalogo} nex={passo.nex} />}

              {ganhos.includes('GRAU') && passo.graus > 0 && (
                <MarcarPericias
                  titulo="Perícias que sobem de grau" catalogo={catalogo} limite={passo.graus} marcadas={pedido.pericias ?? []}
                  opcoes={opcoes.dados.periciasQueSobem.filter((p) => treinadas.includes(p))} mudar={(pericias) => marcar({ pericias })}
                />
              )}

              {versatil && (
                <fieldset className={estilo.ou}>
                  <legend>Versatilidade</legend>
                  <label>
                    <input type="radio" name="versatil" checked={!outraTrilha} onChange={() => { setOutraTrilha(false); marcar({ trilha: undefined }) }} /> Um poder
                  </label>
                  <label>
                    <input type="radio" name="versatil" checked={outraTrilha} onChange={() => { setOutraTrilha(true); marcar({ poder: undefined, poderParanormal: undefined, escolhaDoPoder: undefined }) }} /> O
                    começo de outra trilha
                  </label>
                </fieldset>
              )}
              {versatil && outraTrilha && (
                <Escolher
                  titulo="Outra trilha" tipo="TRILHA" catalogo={catalogo} padroes={{ classe: agente.escolhas.classe }} itens={daClasse.filter((t) => t.codigo !== agente.escolhas.trilha)}
                  entrada={entradaDeTrilha} detalhe={(t) => <DetalheDaTrilha trilha={t} />}
                  escolhidos={pedido.trilha ? [pedido.trilha] : []} mudar={([trilha]) => marcar({ trilha })}
                />
              )}

              {comPoder && (
                <Escolher
                  titulo="Poder" tipo="PODER" catalogo={catalogo} padroes={{ tipo: 'CLASSE', de: agente.escolhas.classe }} entrada={entradaDePoder} detalhe={(p) => <DetalheDoPoder poder={p} />}
                  itens={catalogo.poderes.filter((p) => p.tipo === 'CLASSE' && opcoes.dados!.poderes[p.codigo])} impedimento={(p) => oQueFalta(p.codigo)}
                  escolhidos={pedido.poder ? [pedido.poder] : []}
                  mudar={([poder]) => marcar({ poder, poderParanormal: undefined, escolhaDoPoder: undefined, pericias: ganhos.includes('GRAU') ? pedido.pericias : undefined })}
                />
              )}
              {comParanormal && (
                <Escolher
                  titulo="Poder paranormal" tipo="PODER" catalogo={catalogo} padroes={{ tipo: 'PARANORMAL' }} entrada={entradaDePoder} detalhe={(p) => <DetalheDoPoder poder={p} />}
                  itens={catalogo.poderes.filter((p) => p.tipo === 'PARANORMAL')} impedimento={(p) => oQueFalta(p.codigo)}
                  grupos={ELEMENTOS} nomeDosGrupos="Elemento"
                  escolhidos={pedido.poderParanormal ? [pedido.poderParanormal] : []}
                  mudar={([poderParanormal]) => marcar({ poderParanormal, escolhaDoPoder: undefined })}
                />
              )}
              {pede === 'ELEMENTO' && (
                <label className="ds-campo">
                  <span>Elemento do poder</span>
                  <select value={pedido.escolhaDoPoder ?? ''} onChange={(e) => marcar({ escolhaDoPoder: e.target.value || undefined })}>
                    <option value="">Escolha</option>
                    {(Object.keys(ELEMENTOS) as Elemento[]).filter((e) => e !== 'MEDO').map((e) => (
                      <option key={e} value={e}>
                        {ELEMENTOS[e]}
                      </option>
                    ))}
                  </select>
                </label>
              )}
              {pede === 'RITUAL' && (
                <label className="ds-campo">
                  <span>Ritual do poder</span>
                  <select value={pedido.escolhaDoPoder ?? ''} onChange={(e) => marcar({ escolhaDoPoder: e.target.value || undefined })}>
                    <option value="">Escolha</option>
                    {agente.rituais.map(({ ritual }) => (
                      <option key={ritual.codigo} value={ritual.codigo}>
                        {ritual.nome}
                      </option>
                    ))}
                  </select>
                </label>
              )}
              {pede === 'PERICIAS' && (
                <MarcarPericias
                  titulo="Perícias do treinamento" catalogo={catalogo} limite={2} marcadas={pedido.pericias ?? []} opcoes={opcoes.dados.periciasQueSobem}
                  mudar={(pericias) => marcar({ pericias })}
                />
              )}

              {rituais > 0 && (
                <Escolher
                  titulo={rituais > 1 ? 'Rituais novos' : 'Ritual novo'} tipo="RITUAL" catalogo={catalogo} limite={rituais} entrada={entradaDeRitual}
                  detalhe={(r) => <DetalheDoRitual ritual={r} />} grupos={ELEMENTOS} nomeDosGrupos="Elemento"
                  itens={catalogo.rituais.filter((r) => r.circulo <= opcoes.dados!.circulo && !agente.escolhas.rituais.includes(r.codigo))}
                  escolhidos={pedido.rituais ?? []} mudar={(novos) => marcar({ rituais: novos })}
                />
              )}
              {ganhos.length === 0 && rituais === 0 && <p>Neste passo sobem os máximos, sem nada para escolher.</p>}
            </>
          )}

          <Erro erro={acao.erro} />
          <div className={estilo.acoes}>
            <button type="button" className="ds-botao ds-botao--contorno" onClick={() => dialogo.current?.close()}>
              Cancelar
            </button>
            <button type="button" className="ds-botao" disabled={!opcoes.dados || acao.ocupado} onClick={() => void subir()}>
              {acao.ocupado ? 'Subindo…' : `Subir para ${passo.nex}%`}
            </button>
          </div>
        </div>
      )}
    </dialog>
  )
}

/** No 40%, 65% e 99% a trilha já está escolhida: só conta o que ela dá. */
function GanhoDaTrilha({ agente, catalogo, nex }: Pick<DoAgente, 'agente' | 'catalogo'> & { nex: number }) {
  const habilidade = catalogo.trilhas.find((t) => t.codigo === agente.escolhas.trilha)?.habilidades.find((h) => h.nex === nex)
  if (!habilidade) return null
  return (
    <div>
      <p>
        {agente.trilha} dá <strong>{habilidade.nome}</strong>.
      </p>
      <TextoDaRegra texto={habilidade.descricao} doSistema={ehDoSistema(agente.escolhas.trilha)} />
    </div>
  )
}

function Subiu({ antes, depois, fechar }: { antes: Agente; depois: Agente; fechar: () => void }) {
  const numeros: [string, number, number][] = [
    ['Vida', antes.ficha.maximos.pv, depois.ficha.maximos.pv],
    ['Sanidade', antes.ficha.maximos.sanidade, depois.ficha.maximos.sanidade],
    ['Esforço', antes.ficha.maximos.pe, depois.ficha.maximos.pe],
    ['Esforço por turno', antes.ficha.limiteDePe, depois.ficha.limiteDePe],
    ['Defesa', antes.ficha.defesa, depois.ficha.defesa],
  ]
  const jaTinha = new Set(antes.habilidades.map((h) => h.nome))
  const novas = depois.habilidades.filter((h) => !jaTinha.has(h.nome))
  return (
    <div className={estilo.partes}>
      <h2 id="titulo-nex">NEX {depois.ficha.nex}%</h2>
      <dl className={estilo.mudou}>
        {numeros.filter(([, a, d]) => a !== d).map(([nome, a, d]) => (
          <div key={nome}>
            <dt>{nome}</dt>
            <dd>
              de {a} para <strong>{d}</strong>
            </dd>
          </div>
        ))}
      </dl>
      {novas.length > 0 && (
        <p>
          Novo: <strong>{novas.map((h) => h.nome).join(', ')}</strong>.
        </p>
      )}
      <div className={estilo.acoes}>
        <button type="button" className="ds-botao" autoFocus onClick={fechar}>
          Voltar para a ficha
        </button>
      </div>
    </div>
  )
}
