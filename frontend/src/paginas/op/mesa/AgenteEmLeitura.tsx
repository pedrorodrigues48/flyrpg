import type { ReactNode } from 'react'
import { useParams } from 'react-router'
import { mesaDoOp } from '../../../api/mesaDoOp'
import { Carregando } from '../../../componentes/Carregando'
import { Erro } from '../../../componentes/Erro'
import { useCarregar, useRepetir } from '../../../util/usarDados'
import folha from '../../campanha/Campanha.module.css'
import estilo from '../../campanha/FichaEmLeitura.module.css'
import { armaEscrita, ATRIBUTOS_DO_OP, categoria, ELEMENTOS, emMetros, nomeDaPericia, testeEscrito, TREINOS } from '../nomes'
import { useCatalogoDoOp } from '../usarCatalogo'

/** Enquanto o mestre olha, a pessoa continua jogando. */
const SEGUNDOS_ENTRE_BUSCAS = 5

/** O agente de um jogador visto pelo mestre: tudo calculado, nada editável. */
export function AgenteEmLeitura() {
  const parametros = useParams()
  const campanhaId = Number(parametros.id)
  const membroId = Number(parametros.membroId)
  const { dados: agente, erro, recarregar } = useCarregar(() => mesaDoOp.agente(campanhaId, membroId), `agente-${campanhaId}-${membroId}`)
  const { dados: catalogo, erro: semCatalogo } = useCatalogoDoOp()
  useRepetir(recarregar, SEGUNDOS_ENTRE_BUSCAS)

  if (!agente || !catalogo) return (erro ?? semCatalogo) ? <Erro erro={erro ?? semCatalogo} /> : <Carregando />
  const { ficha, escolhas } = agente
  const { recursos } = escolhas
  const patente = catalogo.patentes.find((p) => p.codigo === ficha.patente)?.nome
  const pericias = [...ficha.pericias].sort((a, b) => nomeDaPericia(catalogo, a.pericia).localeCompare(nomeDaPericia(catalogo, b.pericia), 'pt'))
  const destaques: [string, ReactNode][] = [
    ['PV', `${recursos.pv}/${ficha.maximos.pv}`], ['Sanidade', `${recursos.sanidade}/${ficha.maximos.sanidade}`], ['Esforço', `${recursos.pe}/${ficha.maximos.pe}`],
    ['Defesa', ficha.defesa], ['Esquiva', ficha.esquiva], ['Bloqueio', ficha.bloqueio], ['Deslocamento', emMetros(ficha.deslocamento)],
    ['DT dos rituais', agente.rituais.length > 0 ? ficha.dtDosRituais : null],
  ]

  return (
    <div className={folha.pagina}>
      <div className={folha.cabecalho}>
        <div>
          <h2>{agente.nome}</h2>
          <p className="ds-rotulo">{[agente.nomeDaClasse, agente.trilha, agente.origem, `NEX ${ficha.nex}%`, patente?.toLowerCase()].filter(Boolean).join(', ')}</p>
        </div>
        <span className="ds-etiqueta">Só leitura</span>
      </div>

      <section className={`ds-folha ${folha.folha}`} aria-label="Números principais">
        <dl className={estilo.destaques}>
          {destaques.map(([nome, valor]) => valor !== null && (
            <div key={nome} className={estilo.destaque}>
              <dd className="ds-numero">{valor}</dd>
              <dt className="ds-rotulo">{nome}</dt>
            </div>
          ))}
        </dl>
        {agente.condicoes.length > 0 && <p>Condições: {agente.condicoes.map((c) => c.nome.toLowerCase()).join(', ')}.</p>}
      </section>

      <div className={estilo.colunas}>
        <div className={folha.pilha}>
          <Parte id="atributos" titulo="Atributos">
            <ul className="ds-lista">
              {ATRIBUTOS_DO_OP.map((a) => (
                <li key={a.codigo} className={estilo.linha}>
                  <span>{a.nome}</span>
                  <span className="ds-numero">{escolhas.atributos[a.chave]}</span>
                </li>
              ))}
            </ul>
          </Parte>
          <Parte id="ataques" titulo="Ataques">
            <ul className="ds-lista">
              {ficha.ataques.map((a) => (
                <li key={`${a.item}-${a.nome}`} className={estilo.linha}>
                  <span>
                    {a.nome} <span className="ds-rotulo">{armaEscrita(a)}</span>
                  </span>
                  <span className="ds-numero">{testeEscrito(a.teste)}</span>
                </li>
              ))}
            </ul>
          </Parte>
          <Parte id="itens" titulo="Inventário">
            {agente.itens.length === 0 ? (
              <p>A mochila está vazia.</p>
            ) : (
              <ul className="ds-lista">
                {agente.itens.map(({ item }) => (
                  <li key={item.id} className={estilo.linha}>
                    <span>
                      {item.nome}
                      {item.quantidade > 1 && ` ×${item.quantidade}`}
                    </span>
                    <span className="ds-rotulo">Cat. {categoria(item.categoria)}</span>
                  </li>
                ))}
              </ul>
            )}
          </Parte>
        </div>
        <div className={folha.pilha}>
          <Parte id="pericias" titulo="Perícias">
            <ul className="ds-lista">
              {pericias.map((p) => (
                <li key={p.pericia} className={estilo.linha}>
                  <span>
                    {nomeDaPericia(catalogo, p.pericia)}
                    {p.treino !== 'DESTREINADO' && <span className="ds-rotulo"> {TREINOS[p.treino].toLowerCase()}</span>}
                  </span>
                  <span className="ds-numero">{p.podeUsar ? testeEscrito(p.teste) : '-'}</span>
                </li>
              ))}
            </ul>
          </Parte>
          <Parte id="poderes" titulo="Poderes">
            <ul className="ds-lista">
              {agente.habilidades.map((h, i) => (
                <li key={i} className={estilo.linha}>
                  <span>{h.nome}</span>
                  <span className="ds-rotulo">{h.custo ?? h.de}</span>
                </li>
              ))}
            </ul>
          </Parte>
          {agente.rituais.length > 0 && (
            <Parte id="rituais" titulo="Rituais">
              <ul className="ds-lista">
                {agente.rituais.map(({ ritual: r }) => (
                  <li key={r.codigo} className={estilo.linha}>
                    <span>{r.nome}</span>
                    <span className="ds-rotulo">
                      {r.circulo}º, {ELEMENTOS[r.elemento]}
                    </span>
                  </li>
                ))}
              </ul>
            </Parte>
          )}
        </div>
      </div>
    </div>
  )
}

function Parte({ id, titulo, children }: { id: string; titulo: string; children: ReactNode }) {
  return (
    <section className={`ds-folha ${folha.folha}`} aria-labelledby={id}>
      <h2 id={id} className="ds-titulo">
        {titulo}
      </h2>
      {children}
    </section>
  )
}
