import { Link, useParams } from 'react-router'
import { campanhas } from '../../api/fly'
import type { Bonus, Pericia } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { temaDoSistema, useTema } from '../../tema/tema'
import { ATRIBUTOS, PERICIAS, sinal } from '../../util/formato'
import { useCarregar } from '../../util/usarDados'
import folha from './Campanha.module.css'
import estilo from './FichaEmLeitura.module.css'

const PERICIAS_EM_ORDEM = (Object.keys(PERICIAS) as Pericia[]).sort((a, b) =>
  PERICIAS[a].nome.localeCompare(PERICIAS[b].nome, 'pt'),
)

/** A ficha de um jogador vista pelo mestre: tudo calculado, nada editável. */
export function FichaEmLeitura() {
  const parametros = useParams()
  const campanhaId = Number(parametros.id)
  const membroId = Number(parametros.membroId)
  const dados = useCarregar(() => campanhas.fichaDoMembro(campanhaId, membroId), `ficha-${campanhaId}-${membroId}`)
  useTema(temaDoSistema(dados.dados?.personagem.sistema))

  if (!dados.dados) return dados.erro ? <Erro erro={dados.erro} /> : <Carregando />
  const { personagem, ficha } = dados.dados

  return (
    <div className={folha.pagina}>
      <div className={folha.cabecalho}>
        <div>
          <h1>{personagem.nome}</h1>
          <p className="ds-rotulo">
            {personagem.raca.nome}, {personagem.classe.nome.toLowerCase()} {personagem.nivel} · {personagem.antecedente.nome}
          </p>
        </div>
        <span className="ds-etiqueta">Só leitura</span>
      </div>
      <Link to={`/campanhas/${campanhaId}`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
        Voltar à campanha
      </Link>

      <section className={`ds-folha ${folha.folha}`} aria-label="Números principais">
        <dl className={estilo.destaques}>
          <Destaque nome="CA" valor={ficha.classeDeArmadura} />
          <Destaque nome="Iniciativa" valor={sinal(ficha.iniciativa)} />
          <Destaque nome="Deslocamento" valor={`${ficha.deslocamento} m`} />
          <Destaque nome="PV máx." valor={ficha.pvMaximo} />
          <Destaque nome="Proficiência" valor={sinal(ficha.bonusDeProficiencia)} />
          <Destaque nome="Percepção passiva" valor={ficha.percepcaoPassiva} />
        </dl>
      </section>

      <div className={estilo.colunas}>
        <section className={`ds-folha ${folha.folha}`} aria-labelledby="atributos">
          <h2 id="atributos" className="ds-titulo">
            Atributos e salvaguardas
          </h2>
          <ul className="ds-lista">
            {ATRIBUTOS.map((a) => (
              <LinhaDeBonus
                key={a.codigo}
                nome={`${a.nome} ${ficha.atributos[a.codigo].valor} (${sinal(ficha.atributos[a.codigo].modificador)})`}
                nota="salvaguarda"
                bonus={ficha.salvaguardas[a.codigo]}
              />
            ))}
          </ul>
        </section>

        <section className={`ds-folha ${folha.folha}`} aria-labelledby="pericias">
          <h2 id="pericias" className="ds-titulo">
            Perícias
          </h2>
          <ul className="ds-lista">
            {PERICIAS_EM_ORDEM.map((p) => (
              <LinhaDeBonus key={p} nome={PERICIAS[p].nome} bonus={ficha.pericias[p]} />
            ))}
          </ul>
        </section>
      </div>
    </div>
  )
}

function Destaque({ nome, valor }: { nome: string; valor: string | number }) {
  return (
    <div className={estilo.destaque}>
      <dd className="ds-numero">{valor}</dd>
      <dt className="ds-rotulo">{nome}</dt>
    </div>
  )
}

function LinhaDeBonus({ nome, nota, bonus }: { nome: string; nota?: string; bonus: Bonus }) {
  const marca = bonus.especialista ? 'especialista' : bonus.proficiente ? 'proficiente' : null
  return (
    <li className={estilo.linha}>
      <span>
        {nome}
        {nota && <span className="ds-rotulo"> · {nota}</span>}
      </span>
      {marca && <span className="ds-etiqueta">{marca}</span>}
      <span className="ds-numero">{sinal(bonus.valor)}</span>
    </li>
  )
}
