import { useState } from 'react'
import { estado as apiDoEstado } from '../../api/fly'
import type { Estado, FichaCompleta, Magias } from '../../api/tipos'
import { FormaDeEscudo, IconeDaClasse, IconeD20 } from '../../componentes/icones/Icones'
import { resistenciasEscritas } from '../../componentes/conteudo/efeitos'
import { useBandeja } from '../../dados/contexto'
import { classesENivel, metros, sinal } from '../../util/formato'
import { useAcao } from '../../util/usarDados'
import { ControleDePv } from './ControleDePv'
import estilo from './Hud.module.css'
import { Retrato } from './Retrato'
import { AvisoDeSalvamento } from './Salvamento'
import { NivelDoPersonagem } from './NivelDoPersonagem'

type Props = {
  ficha: FichaCompleta
  estado: Estado | undefined
  magias: Magias | undefined
  trocarEstado: (novo: Estado) => void
  recarregarMagias: () => void
  /** Depois de subir ou desfazer um nível: a ficha, o estado e as magias mudam. */
  aoMudarDeNivel: () => void
}

/**
 * O topo da ficha. Em cima: retrato, quem é o personagem e os recursos que se gastam.
 * Embaixo, uma faixa que gruda no topo da tela: PV (com os botões), CA, iniciativa,
 * deslocamento e condições ficam sempre à vista e a um clique.
 */
export function Hud({ ficha: completa, estado, magias, trocarEstado, recarregarMagias, aoMudarDeNivel }: Props) {
  const { personagem, ficha, proximoNivel } = completa
  const bandeja = useBandeja()
  const acao = useAcao()
  const [aviso, setAviso] = useState<string | null>(null)
  const pv = estado?.pv
  const espacos = magias?.espacos ?? []
  const caido = Boolean(pv?.caido && !pv.morto)

  /** Gastar a inspiração já deixa a bandeja em vantagem para a próxima rolagem. */
  async function mudarInspiracao(tem: boolean) {
    const novo = await acao.executar(() => apiDoEstado.inspiracao(personagem.id, tem))
    if (!novo) return
    trocarEstado(novo)
    if (!tem) bandeja.trocarModo('VANTAGEM')
    setAviso(tem ? 'Inspiração marcada.' : 'Inspiração usada: a bandeja está com vantagem.')
  }

  return (
    <>
      <header className={estilo.cabecalho}>
        <div className={estilo.quemE}>
          <Retrato key={personagem.id} id={personagem.id} sistema={personagem.sistema} nome={personagem.nome} classe={personagem.classe.codigo} selo={<IconeDaClasse classe={personagem.classe.codigo} titulo={personagem.classe.nome} />} />
          <div>
            <h1 className={estilo.nome}>{personagem.nome}</h1>
            <p className={estilo.quem}>
              {personagem.raca.nome}, {classesENivel(personagem)}, antecedente{' '}
              {personagem.antecedente.nome.toLowerCase()}
            </p>
            {/* Subir de nível fica junto do nome: é sobre quem o personagem é, não sobre a rodada */}
            <NivelDoPersonagem personagem={personagem} atributos={ficha.atributos} proximoNivel={proximoNivel} aoMudar={aoMudarDeNivel} />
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
                {estado.dadosDeVida.map((d) => (
                  <span key={d.faces} className={estilo.circulo}>
                    <span className="ds-numero">
                      {d.disponiveis}d{d.faces}
                    </span>
                    <Marcas total={d.total} cheias={d.disponiveis} rotulo="disponíveis" />
                  </span>
                ))}
              </dd>
            </div>
          )}
          {estado && (
            <div>
              <dt>Inspiração</dt>
              <dd>
                <button
                  type="button"
                  className={`ds-botao ds-botao--pequeno ${estado.inspiracao ? '' : 'ds-botao--contorno'}`}
                  title={estado.inspiracao ? 'A próxima rolagem de d20 fica com vantagem' : 'O mestre deu inspiração para você'}
                  disabled={acao.ocupado}
                  onClick={() => void mudarInspiracao(!estado.inspiracao)}
                >
                  {estado.inspiracao ? 'Usar: vantagem' : 'Ganhei'}
                </button>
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
                  <Espacos key={e.circulo} de={e} nome={`${e.circulo}º`} />
                ))}
                {magias?.pacto && <Espacos de={magias.pacto} nome={`${magias.pacto.circulo}º pacto`} />}
              </dd>
            </div>
          )}
        </dl>
      </header>

      <div className={`ds-folha ${estilo.vitais}`}>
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
            <dt>
              <span className={estilo.longo}>Iniciativa</span>
              <span className={estilo.curto}>Inic.</span>
            </dt>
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
            <dt>
              <span className={estilo.longo}>Deslocamento</span>
              <span className={estilo.curto}>Desloc.</span>
            </dt>
            <dd className={`ds-numero ${estilo.grande}`}>{metros(estado?.deslocamento ?? ficha.deslocamento)}</dd>
          </div>
          {/* Em tela estreita a bandeja fica embaixo da ficha: daqui se chega nela de qualquer ponto */}
          <div className={estilo.irParaOsDados}>
            <dt className="so-leitor">Bandeja</dt>
            <dd>
              <a href="#bandeja" className="ds-botao">
                Dados
              </a>
            </dd>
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

function Espacos({ de, nome }: { de: { maximo: number; disponiveis: number }; nome: string }) {
  return (
    <span className={estilo.circulo}>
      <span className="ds-numero">{nome}</span>
      <span className="so-leitor">
        {de.disponiveis} de {de.maximo} disponíveis
      </span>
      {Array.from({ length: de.maximo }, (_, i) => (
        <span key={i} className={estilo.gema} data-gasta={i >= de.disponiveis || undefined} aria-hidden="true" />
      ))}
    </span>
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
