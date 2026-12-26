import type { AcaoDaAmeaca, Ameaca, CatalogoDoOp } from '../../api/op'
import { sinal } from '../../util/formato'
import { Fatos } from './Detalhes'
import { ATRIBUTOS_DO_OP, ELEMENTOS, emMetros, nomeDaPericia, TIPOS_DE_AMEACA } from './nomes'
import estilo from './DetalheDaAmeaca.module.css'

const COMO = { RESISTENTE: 'Resiste', IMUNE: 'Imune', VULNERAVEL: 'Vulnerável' }

type Props = {
  ameaca: Ameaca
  catalogo: CatalogoDoOp
  /** Se vier, cada ação com dados ganha um botão de rolar. Recebe o lugar dela na ficha. */
  aoRolar?: (posicao: number) => void
  ocupado?: boolean
}

/** A ficha da ameaça, só para quem mestra. */
export function DetalheDaAmeaca({ ameaca: a, catalogo, aoRolar, ocupado }: Props) {
  const nomeDoDano = (codigo: string) => (catalogo.danos.find((d) => d.codigo === codigo)?.nome ?? codigo).toLowerCase()
  const defesas = (classe: keyof typeof COMO) =>
    a.defesas.filter((d) => d.classe === classe).map((d) => `${d.danos.map(nomeDoDano).join(', ')}${classe === 'RESISTENTE' ? ` ${d.valor}` : ''}`).join('; ')
  return (
    <div className={estilo.ameaca}>
      <p>
        {TIPOS_DE_AMEACA[a.tipo]}
        {a.elemento && ` de ${ELEMENTOS[a.elemento]}`}, tamanho {catalogo.tamanhos.find((t) => t.codigo === a.tamanho)?.nome.toLowerCase()}
      </p>
      <dl className={estilo.numeros}>
        {[['VD', a.vd], ['Defesa', a.defesa], ['PV', a.pv], ['Anda', emMetros(a.deslocamento)]].map(([nome, valor]) => (
          <div key={nome}>
            <dt>{nome}</dt>
            <dd>{valor}</dd>
          </div>
        ))}
      </dl>
      <dl className={estilo.numeros} aria-label="Atributos">
        {ATRIBUTOS_DO_OP.map((x) => (
          <div key={x.codigo}>
            <dt>
              <abbr title={x.nome}>{x.sigla}</abbr>
            </dt>
            <dd>{a.atributos[x.chave]}</dd>
          </div>
        ))}
      </dl>
      <Fatos
        fatos={[
          ['Perícias', Object.entries(a.pericias).map(([p, bonus]) => `${nomeDaPericia(catalogo, p)} ${sinal(bonus)}`).join(', ')],
          [COMO.RESISTENTE, defesas('RESISTENTE')], [COMO.IMUNE, defesas('IMUNE')], [COMO.VULNERAVEL, defesas('VULNERAVEL')],
          ['Ao ver', a.presenca && `Vontade DT ${a.presenca.dt} ou perde ${a.presenca.dano} de Sanidade${a.presenca.nexImune ? `; NEX ${a.presenca.nexImune}% não se abala` : ''}`],
        ]}
      />
      {a.acoes.length > 0 && (
        <ul className={estilo.acoes}>
          {a.acoes.map((acao, i) => (
            <li key={i}>
              <strong>{acao.nome}</strong>
              {acao.execucao && ` (${acao.execucao.toLowerCase()})`}
              {oQueRola(acao, nomeDoDano)}
              {acao.descricao && <span className={estilo.texto}>{acao.descricao}</span>}
              {aoRolar && (acao.ataque || acao.dano) && (
                <button type="button" className="ds-botao ds-botao--pequeno" aria-label={`Rolar ${acao.nome}`} disabled={ocupado} onClick={() => aoRolar(i)}>
                  Rolar
                </button>
              )}
            </li>
          ))}
        </ul>
      )}
      {a.descricao && <p className={estilo.texto}>{a.descricao}</p>}
    </div>
  )
}

function oQueRola({ ataque, dano, tipoDeDano }: AcaoDaAmeaca, nomeDoDano: (codigo: string) => string) {
  const partes = [
    ataque && `${ataque.dados}d20${ataque.bonus ? sinal(ataque.bonus) : ''}${ataque.margem < 20 || ataque.multiplicador > 2 ? `, crítico ${ataque.margem}/x${ataque.multiplicador}` : ''}`,
    dano && `${dano}${tipoDeDano ? ` de ${nomeDoDano(tipoDeDano)}` : ''}`,
  ].filter(Boolean)
  return partes.length > 0 && `: ${partes.join(', ')}`
}
