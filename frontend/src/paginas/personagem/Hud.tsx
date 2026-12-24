import { useState } from 'react'
import type { Estado, FichaCompleta, Magias } from '../../api/tipos'
import { FormaDeEscudo, IconeD20 } from '../../componentes/icones/Icones'
import { resistenciasEscritas } from '../../componentes/conteudo/efeitos'
import { useBandeja } from '../../dados/contexto'
import { metros, sinal } from '../../util/formato'
import { ControleDePv } from './ControleDePv'
import estilo from './Hud.module.css'
import { Retrato } from './Retrato'
import { AvisoDeSalvamento } from './Salvamento'
import { SubirDeNivel } from './SubirDeNivel'

type Props = {
  ficha: FichaCompleta
  estado: Estado | undefined
  magias: Magias | undefined
  trocarEstado: (novo: Estado) => void
  recarregarMagias: () => void
  /** Depois de subir de nível: a ficha, o estado e as magias mudam. */
  aoSubirDeNivel: () => void
}

/**
 * O topo da ficha. Em cima: retrato, quem é o personagem e os recursos que se gastam.
 * Embaixo, uma faixa que gruda no topo da tela: PV (com os botões), CA, iniciativa,
 * deslocamento e condições ficam sempre à vista e a um clique.
 */
export function Hud({ ficha: completa, estado, magias, trocarEstado, recarregarMagias, aoSubirDeNivel }: Props) {
  const { personagem, ficha, proximoNivel } = completa
  const bandeja = useBandeja()
  const [aviso, setAviso] = useState<string | null>(null)
  const pv = estado?.pv
  const espacos = magias?.espacos ?? []
  const caido = Boolean(pv?.caido && !pv.morto)

  return (
    <>
      <header className={estilo.cabecalho}>
        <div className={estilo.quemE}>
          <Retrato key={personagem.id} id={personagem.id} nome={personagem.nome} classe={personagem.classe} />
          <div>
            <h1 className={estilo.nome}>{personagem.nome}</h1>
            <p className={estilo.quem}>
              {personagem.raca.nome}, {personagem.classe.nome.toLowerCase()} de nível {personagem.nivel}, antecedente{' '}
              {personagem.antecedente.nome.toLowerCase()}
            </p>
            {/* Subir de nível fica junto do nome: é sobre quem o personagem é, não sobre a rodada */}
            <div className={estilo.nivel}>
              {proximoNivel ? (
                <>
                  <SubirDeNivel
                    id={personagem.id}
                    proximoNivel={proximoNivel}
                    atributos={ficha.atributos}
                    aoSubir={aoSubirDeNivel}
                  />
                  <p className={estilo.ganhos}>
                    No nível {proximoNivel.nivel}:{' '}
                    {proximoNivel.ganhos.length ? proximoNivel.ganhos.join(', ') : 'mais pontos de vida'}.
                  </p>
                </>
              ) : (
                <p className={estilo.ganhos}>Nível máximo. Não há mais para onde subir.</p>
              )}
            </div>
          </div>
        </div>

        <dl className={estilo.recursos}>
          <div>
            <dt>Percepção passiva</dt>
            <dd className="ds-numero">{ficha.percepcaoPassiva}</dd>
          </div>
          {estado && (
            <div>
              <dt>Dados de vida</dt>
              <dd className={estilo.contadores}>
                <span className="ds-numero">
                  {estado.dadosDeVida.disponiveis}d{estado.dadosDeVida.faces}
                </span>
                <Marcas total={estado.dadosDeVida.total} cheias={estado.dadosDeVida.disponiveis} rotulo="disponíveis" />
              </dd>
            </div>
          )}
          {ficha.resistencias?.length > 0 && (
            <div>
              <dt>Resistências</dt>
              <dd>{resistenciasEscritas(ficha.resistencias)}</dd>
            </div>
          )}
          {espacos.length > 0 && (
            <div>
              <dt>Espaços de magia{magias?.dePacto ? ' (pacto)' : ''}</dt>
              <dd className={estilo.contadores}>
                {espacos.map((e) => (
                  <span key={e.circulo} className={estilo.circulo}>
                    <span className="ds-numero">{e.circulo}º</span>
                    <span className="so-leitor">
                      {e.disponiveis} de {e.maximo} disponíveis
                    </span>
                    {Array.from({ length: e.maximo }, (_, i) => (
                      <span key={i} className={estilo.gema} data-gasta={i >= e.disponiveis || undefined} aria-hidden="true" />
                    ))}
                  </span>
                ))}
              </dd>
            </div>
          )}
        </dl>
      </header>

      <div className={estilo.vitais}>
        <div className={estilo.pv}>
          {pv ? (
            <ControleDePv
              id={personagem.id}
              pv={pv}
              trocarEstado={(novo) => {
                setAviso(null)
                trocarEstado(novo)
              }}
              anunciar={setAviso}
              aoPerderConcentracao={recarregarMagias}
            />
          ) : (
            <p className={estilo.carregandoPv}>Pontos de vida: {personagem.pvAtual}</p>
          )}
          {(pv?.morto || caido) && pv && (
            <p className={estilo.morte}>
              {pv.morto ? 'Morto' : pv.estavel ? 'Caído, estável' : 'Caído: testes contra a morte'}
              {caido && !pv.estavel && (
                <>
                  <Marcas total={3} cheias={pv.sucessosContraMorte} rotulo="sucessos" />
                  <Marcas total={3} cheias={pv.falhasContraMorte} rotulo="falhas" perigo />
                </>
              )}
            </p>
          )}
        </div>

        <dl className={estilo.numeros}>
          <div className={estilo.ca}>
            <dt>
              <span className={estilo.longo}>Classe de Armadura</span>
              <span className={estilo.curto}>CA</span>
            </dt>
            <dd className={estilo.escudo}>
              <FormaDeEscudo className={estilo.formaDoEscudo} />
              <span className="ds-numero">{ficha.classeDeArmadura}</span>
            </dd>
          </div>
          <div>
            <dt>Iniciativa</dt>
            <dd>
              <button
                type="button"
                className={estilo.rolavel}
                onClick={() => void bandeja.rolar(`1d20${ficha.iniciativa < 0 ? '-' : '+'}${Math.abs(ficha.iniciativa)}`, 'Iniciativa')}
              >
                <span className="ds-numero">{sinal(ficha.iniciativa)}</span>
                <IconeD20 className={estilo.dado} />
                <span className="so-leitor">: rolar iniciativa</span>
              </button>
            </dd>
          </div>
          <div>
            <dt>Deslocamento</dt>
            <dd className={`ds-numero ${estilo.grande}`}>{metros(estado?.deslocamento ?? ficha.deslocamento)}</dd>
          </div>
        </dl>

        <div className={estilo.lado}>
          {estado && (estado.condicoes.length > 0 || estado.exaustao > 0) && (
            <p className={estilo.condicoes}>
              <span className="so-leitor">Condições: </span>
              {estado.condicoes.map((c) => (
                <span key={c.codigo} className="ds-etiqueta">
                  {c.nome}
                </span>
              ))}
              {estado.exaustao > 0 && <span className="ds-etiqueta">Exaustão {estado.exaustao}</span>}
            </p>
          )}
          {aviso && (
            <p className={estilo.aviso} role="status">
              {aviso}
            </p>
          )}
          <AvisoDeSalvamento className={estilo.salvo} />
        </div>
      </div>
    </>
  )
}

function Marcas(props: { total: number; cheias: number; rotulo: string; perigo?: boolean }) {
  return (
    <span className={estilo.marcas} data-perigo={props.perigo || undefined}>
      <span className="so-leitor">
        {props.cheias} {props.rotulo} de {props.total}
      </span>
      {Array.from({ length: props.total }, (_, i) => (
        <span key={i} className={estilo.marca} data-cheia={i < props.cheias || undefined} aria-hidden="true" />
      ))}
    </span>
  )
}
