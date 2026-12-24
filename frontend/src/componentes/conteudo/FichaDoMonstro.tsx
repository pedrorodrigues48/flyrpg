import type { DadosDeMonstro, Habilidade } from '../../api/tipos'
import { ATRIBUTOS, formatarNumero, sinal } from '../../util/formato'
import { TextoRico } from '../TextoRico'
import { daParaRolar, fatosDoMonstro, numerosDa } from './monstros'
import estilo from './FichaDoMonstro.module.css'

const SECOES: { onde: Habilidade['onde']; titulo: string }[] = [
  { onde: 'TRACO', titulo: 'Traços' },
  { onde: 'ACAO', titulo: 'Ações' },
  { onde: 'REACAO', titulo: 'Reações' },
  { onde: 'LENDARIA', titulo: 'Ações lendárias' },
]

type Props = {
  monstro: DadosDeMonstro
  /** Se vier, cada ação com dados ganha um botão de rolar. Recebe o lugar dela na ficha. */
  aoRolar?: (posicao: number) => void
  ocupado?: boolean
}

/** A ficha inteira do monstro, igual no bestiário, no compêndio e no rastreador. */
export function FichaDoMonstro({ monstro: m, aoRolar, ocupado }: Props) {
  // A posição é a da lista inteira: é por ela que a API sabe qual ação rolar
  const habilidades = (m.habilidades ?? []).map((h, posicao) => ({ ...h, posicao }))

  return (
    <div className={estilo.ficha}>
      <p className="ds-rotulo">{[m.tipo, m.tamanho, m.alinhamento].filter(Boolean).join(' · ')}</p>
      <dl className={estilo.destaques}>
        <div>
          <dd className="ds-numero">{m.classeDeArmadura}</dd>
          <dt className="ds-rotulo">CA</dt>
        </div>
        <div>
          <dd className="ds-numero">{m.pv}</dd>
          <dt className="ds-rotulo">PV {m.dadosDeVida && `(${m.dadosDeVida.replace('-', '−')})`}</dt>
        </div>
        <div>
          <dd className="ds-numero">{m.nd}</dd>
          <dt className="ds-rotulo">ND ({formatarNumero(m.xp)} XP)</dt>
        </div>
      </dl>
      <ul className={estilo.atributos} aria-label="Atributos">
        {ATRIBUTOS.map((a) => (
          <li key={a.codigo}>
            <span className="ds-rotulo">{a.sigla}</span>
            <span className="ds-numero">{m.atributos[a.chave]}</span>
            <span className="ds-rotulo">{sinal(Math.floor((m.atributos[a.chave] - 10) / 2))}</span>
          </li>
        ))}
      </ul>
      <dl className={estilo.fatos}>
        {fatosDoMonstro(m).map(([nome, valor]) => (
          <div key={nome}>
            <dt>{nome}</dt>
            <dd>{valor}</dd>
          </div>
        ))}
      </dl>

      {SECOES.map(({ onde, titulo }) => {
        const daqui = habilidades.filter((h) => h.onde === onde)
        if (daqui.length === 0) return null
        return (
          <section key={onde} className={estilo.secao} aria-label={titulo}>
            <h4>{titulo}</h4>
            {daqui.map((h) => (
              <div key={h.posicao} className={estilo.habilidade}>
                <TextoRico texto={`**${h.nome}${h.uso ? ` (${h.uso})` : ''}.** ${h.descricao}`} />
                {/* Quem criou o monstro pode não ter escrito os números no texto; os do SRD já estão lá */}
                {!aoRolar && !h.descricao && numerosDa(h) && <p>{numerosDa(h)}</p>}
                {aoRolar && daParaRolar(h) && (
                  <button
                    type="button"
                    className="ds-botao ds-botao--pequeno"
                    aria-label={`Rolar ${h.nome}`}
                    disabled={ocupado}
                    onClick={() => aoRolar(h.posicao)}
                  >
                    Rolar {numerosDa({ ...h, salvaguarda: null })}
                  </button>
                )}
              </div>
            ))}
          </section>
        )
      })}
      {m.acoes && <TextoRico texto={m.acoes} />}
      {m.descricao && (
        <section className={estilo.secao} aria-label="Descrição">
          <h4>Descrição</h4>
          <TextoRico texto={m.descricao} />
        </section>
      )}
    </div>
  )
}
