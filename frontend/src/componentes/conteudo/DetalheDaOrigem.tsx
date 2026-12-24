import type { Conteudo, DadosDeAntecedente, DadosDeRaca } from '../../api/tipos'
import { metros, plural } from '../../util/formato'
import { TextoRico } from '../TextoRico'
import { efeitosEscritos } from './efeitos'
import estilo from './DetalheDaMagia.module.css'
import { bonusDaRaca, nomesDasPericias } from './origens'

type Fato = [nome: string, valor: string | false]

/** A raça inteira para ler. */
export function DetalheDaRaca({ raca }: { raca: Conteudo<DadosDeRaca> }) {
  const d = raca.dados
  return (
    <Detalhe
      descricao={d.descricao}
      fatos={[
        ['Atributos', bonusDaRaca(d)],
        ['Corpo', `${d.tamanho === 'PEQUENO' ? 'Pequeno' : 'Médio'}, deslocamento ${metros(d.deslocamento)}`],
        ['Perícias', [nomesDasPericias(d.pericias), d.periciasAEscolher > 0 && `${d.periciasAEscolher} à escolha`].filter(Boolean).join(', ')],
        ['Idiomas e ferramentas', d.ensina],
        ['PV', d.pvExtraPorNivel > 0 && `+${d.pvExtraPorNivel} por nível`],
        ['Treino com armas', d.armas.map((a) => a.replaceAll('-', ' ')).join(', ')],
        ['Combate', [d.semPenalidadeDeArmaduraPesada && 'armadura pesada não deixa lento', d.criticoExtra && 'um dado a mais no crítico corpo a corpo']
          .filter(Boolean).join(', ')],
        ['Na ficha', efeitosEscritos(raca.efeitos)],
        ['Usos', !!d.usos && usosEscritos(d.usos)],
      ]}
    />
  )
}

export function DetalheDoAntecedente({ antecedente }: { antecedente: Conteudo<DadosDeAntecedente> }) {
  const d = antecedente.dados
  return (
    <Detalhe
      descricao={d.descricao}
      fatos={[
        ['Perícias', nomesDasPericias(d.pericias)],
        ['Idiomas e ferramentas', d.ensina],
        ['Na ficha', efeitosEscritos(antecedente.efeitos)],
        ['Usos', !!d.usos && usosEscritos(d.usos)],
      ]}
    />
  )
}

const usosEscritos = (usos: { base: number; descanso: 'CURTO' | 'LONGO' }) =>
  `${plural(usos.base, 'vez', 'vezes')} por descanso ${usos.descanso === 'LONGO' ? 'longo' : 'curto ou longo'}`

function Detalhe({ fatos, descricao }: { fatos: Fato[]; descricao: string }) {
  return (
    <>
      <dl className={estilo.fatos}>
        {fatos.filter(([, valor]) => valor).map(([nome, valor]) => (
          <div key={nome}>
            <dt>{nome}</dt>
            <dd>{valor}</dd>
          </div>
        ))}
      </dl>
      {descricao && <TextoRico texto={descricao} />}
    </>
  )
}
