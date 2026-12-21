import type { Estado, FichaCompleta, Magias } from '../../api/tipos'
import { metros, sinal } from '../../util/formato'
import estilo from './Hud.module.css'

type Props = { ficha: FichaCompleta; estado: Estado | undefined; magias: Magias | undefined }

/**
 * O topo da ficha. Em cima, quem é o personagem e os recursos que se gastam (dados de vida, espaços).
 * Embaixo, uma faixa que gruda no topo da tela ao rolar: PV, CA, iniciativa e condições ficam sempre à vista.
 */
export function Hud({ ficha: { personagem, ficha }, estado, magias }: Props) {
  const pv = estado?.pv
  const atual = pv?.atual ?? personagem.pvAtual
  const espacos = magias?.espacos ?? []
  const caido = Boolean(pv?.caido && !pv.morto)

  return (
    <>
      <header className={estilo.cabecalho}>
        <div>
          <h1 className={estilo.nome}>{personagem.nome}</h1>
          <p className={estilo.quem}>
            {personagem.raca.nome}, {personagem.classe.nome.toLowerCase()} de nível {personagem.nivel}, antecedente{' '}
            {personagem.antecedente.nome.toLowerCase()}
          </p>
        </div>

        <dl className={estilo.recursos}>
          <div>
            <dt>Deslocamento</dt>
            <dd className="ds-numero">{metros(estado?.deslocamento ?? ficha.deslocamento)}</dd>
          </div>
          <div>
            <dt>Proficiência</dt>
            <dd className="ds-numero">{sinal(ficha.bonusDeProficiencia)}</dd>
          </div>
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
          {espacos.length > 0 && (
            <div>
              <dt>Espaços de magia{magias?.dePacto ? ' (pacto)' : ''}</dt>
              <dd className={estilo.contadores}>
                {espacos.map((e) => (
                  <span key={e.circulo} className={estilo.circulo}>
                    <span className={estilo.rotuloDoCirculo}>{e.circulo}º</span>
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

      <div className={estilo.vitais} data-caido={pv?.caido || pv?.morto || undefined}>
        <dl className={estilo.numeros}>
          <div className={estilo.pv}>
            <dt>Pontos de vida</dt>
            <dd className={estilo.valorDePv}>
              <span className={`ds-numero ${estilo.grande}`}>{atual}</span>
              <span className={estilo.maximo}>/{ficha.pvMaximo}</span>
              {pv && pv.temporarios > 0 && <span className={estilo.temporarios}>+{pv.temporarios} temporários</span>}
            </dd>
            <dd className={estilo.barra} aria-hidden="true">
              <span style={{ width: `${ficha.pvMaximo > 0 ? Math.min(100, (Math.max(0, atual) / ficha.pvMaximo) * 100) : 0}%` }} />
            </dd>
          </div>

          {(pv?.morto || caido) && pv && (
            <div className={estilo.morte}>
              <dt>{pv.morto ? 'Morto' : pv.estavel ? 'Caído, estável' : 'Caído: testes contra a morte'}</dt>
              {caido && !pv.estavel && (
                <dd className={estilo.contadores}>
                  <Marcas total={3} cheias={pv.sucessosContraMorte} rotulo="sucessos" />
                  <Marcas total={3} cheias={pv.falhasContraMorte} rotulo="falhas" perigo />
                </dd>
              )}
            </div>
          )}

          <div>
            <dt>
              <span className={estilo.longo}>Classe de Armadura</span>
              <span className={estilo.curto}>CA</span>
            </dt>
            <dd className={`ds-numero ${estilo.grande}`}>{ficha.classeDeArmadura}</dd>
          </div>
          <div>
            <dt>Iniciativa</dt>
            <dd className={`ds-numero ${estilo.grande}`}>{sinal(ficha.iniciativa)}</dd>
          </div>
        </dl>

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
