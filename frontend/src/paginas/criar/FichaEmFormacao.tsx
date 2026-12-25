import type { Previa } from '../../api/tipos'
import { Emblema } from '../../componentes/Emblema'
import { ATRIBUTOS, infoDoAtributo, metros, PERICIAS, sinal } from '../../util/formato'
import estilo from './FichaEmFormacao.module.css'

type Props = { nome: string; raca?: string; classe?: { codigo: string; nome: string }; antecedente?: string; previa?: Previa }

/** A ficha com o que já dá para saber. Todo número vem da API. */
export function FichaEmFormacao({ nome, raca, classe, antecedente, previa }: Props) {
  const numeros = previa?.numeros
  return (
    <section className={estilo.ficha} aria-label="Como está ficando">
      <header className={estilo.quem}>
        {classe && <Emblema sistema="DND_5E" id={0} papel={classe.codigo} nome={nome} className={estilo.emblema} />}
        <div>
          <h3>{nome || 'Novo personagem'}</h3>
          <p className="ds-rotulo">{[raca, classe && `${classe.nome.toLowerCase()} de nível 1`, antecedente?.toLowerCase()].filter(Boolean).join(', ') || 'Escolha uma raça para começar.'}</p>
        </div>
      </header>

      <dl className={estilo.atributos}>
        {ATRIBUTOS.map(({ codigo, nome: atributo, sigla }) => {
          const pronto = previa?.atributos[codigo]
          const daRaca = previa?.bonusDaRaca[codigo]
          return (
            <div key={codigo}>
              <dt>
                <abbr title={atributo}>{sigla}</abbr>
              </dt>
              <dd key={`${pronto?.valor}${daRaca}`} data-novo={pronto || daRaca ? true : undefined}>
                <span className="ds-numero">{pronto ? sinal(pronto.modificador) : <Falta />}</span>
                <small>{pronto ? pronto.valor : daRaca ? `${sinal(daRaca)} da raça` : ''}</small>
              </dd>
            </div>
          )
        })}
      </dl>

      <dl className={estilo.numeros}>
        <Numero nome="PV" valor={numeros?.pvMaximo} />
        <Numero nome="CA sem armadura" valor={numeros?.classeDeArmadura} />
        <Numero nome="Iniciativa" valor={numeros && sinal(numeros.iniciativa)} />
        <Numero nome="Anda" valor={previa?.deslocamento != null ? metros(previa.deslocamento) : undefined} />
      </dl>

      {previa && (previa.salvaguardas.length > 0 || previa.pericias.length > 0) && (
        <dl className={estilo.linhas}>
          {previa.pericias.length > 0 && (
            <div>
              <dt>Perícias</dt>
              <dd>{previa.pericias.map((p) => `${PERICIAS[p.pericia].nome}${p.valor === null ? '' : ` ${sinal(p.valor)}`}`).join(', ')}</dd>
            </div>
          )}
          {previa.salvaguardas.length > 0 && (
            <div>
              <dt>Salvaguardas em que é bom</dt>
              <dd>{ATRIBUTOS.filter((a) => previa.salvaguardas.includes(a.codigo)).map((a) => infoDoAtributo(a.codigo).nome).join(' e ')}</dd>
            </div>
          )}
          {previa.ganhos.length > 0 && (
            <div>
              <dt>Ganha no nível 1</dt>
              <dd>{previa.ganhos.join(', ')}</dd>
            </div>
          )}
        </dl>
      )}
    </section>
  )
}

const Falta = () => (
  <>
    <span aria-hidden="true">?</span>
    <span className="so-leitor">falta escolher</span>
  </>
)

function Numero({ nome, valor }: { nome: string; valor?: number | string | null }) {
  return (
    <div>
      <dt>{nome}</dt>
      <dd key={valor} className="ds-numero" data-novo={valor == null ? undefined : true}>
        {valor ?? <Falta />}
      </dd>
    </div>
  )
}
