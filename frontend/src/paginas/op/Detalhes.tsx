import type { ArmaDoAgente, CatalogoDoOp, ItemDoAgente, OrigemDoAgente, PoderDoAgente, Ritual, TrilhaDoAgente } from '../../api/op'
import { armaEscrita, categoria, espacos, FORMAS, nomesDePericias } from './nomes'
import estilo from './Detalhes.module.css'

type Fato = [nome: string, valor: string | null | false | undefined]

export function Fatos({ fatos }: { fatos: Fato[] }) {
  return (
    <dl className={estilo.fatos}>
      {fatos.map(([nome, valor]) =>
        valor ? (
          <div key={nome}>
            <dt>{nome}</dt>
            <dd>{valor}</dd>
          </div>
        ) : null,
      )}
    </dl>
  )
}

export function DetalheDaOrigem({ origem, catalogo }: { origem: OrigemDoAgente; catalogo: CatalogoDoOp }) {
  return (
    <>
      {origem.descricao && <p>{origem.descricao}</p>}
      <Fatos fatos={[['Perícias', nomesDePericias(catalogo, origem.pericias)], [origem.poder?.nome ?? '', origem.poder?.descricao]]} />
    </>
  )
}

export function DetalheDoPoder({ poder }: { poder: PoderDoAgente }) {
  return (
    <>
      {poder.descricao && <p>{poder.descricao}</p>}
      <Fatos fatos={[['Pede', poder.requisito], ['Custa', poder.custo]]} />
    </>
  )
}

export function DetalheDaTrilha({ trilha }: { trilha: TrilhaDoAgente }) {
  return (
    <>
      {trilha.descricao && <p>{trilha.descricao}</p>}
      <Fatos fatos={trilha.habilidades.map((h): Fato => [`${h.nex}%: ${h.nome}${h.custo ? ` (${h.custo})` : ''}`, h.descricao])} />
    </>
  )
}

export function DetalheDoRitual({ ritual: r }: { ritual: Ritual }) {
  return (
    <>
      {r.descricao && <p>{r.descricao}</p>}
      <Fatos
        fatos={[
          ['Execução', r.execucao], ['Alcance', r.alcance], ['Alvo ou área', r.alvo], ['Duração', r.duracao], ['Resistência', r.resistencia],
          ['Dano', r.dano && `${r.dano.dados} de ${r.dano.tipo.toLowerCase()}`],
          [FORMAS.DISCENTE, r.discente !== null && `mais ${r.discente} PE`], [FORMAS.VERDADEIRO, r.verdadeiro !== null && `mais ${r.verdadeiro} PE`],
        ]}
      />
    </>
  )
}

const EMPUNHADURA = { LEVE: 'Leve', UMA_MAO: 'Uma mão', DUAS_MAOS: 'Duas mãos' }

export function DetalheDaArma({ arma, catalogo }: { arma: ArmaDoAgente; catalogo: CatalogoDoOp }) {
  return (
    <Fatos
      fatos={[
        ['Ataque', armaEscrita(arma)], ['Com as duas mãos', arma.danoComDuasMaos], ['Empunhadura', EMPUNHADURA[arma.empunhadura]],
        ['Quem sabe usar', catalogo.proficiencias.find((p) => p.codigo === arma.proficiencia)?.nome],
        ['Peso', `${espacos(arma.espacos)}, categoria ${categoria(arma.categoria)}`],
        ['Serve para', [arma.agil && 'atacar com Agilidade', arma.arremesso && 'arremessar'].filter(Boolean).join(' e ')],
        ['Munição', arma.municao],
      ]}
    />
  )
}

export function DetalheDoItem({ item }: { item: ItemDoAgente }) {
  return (
    <>
      {item.descricao && <p>{item.descricao}</p>}
      <Fatos fatos={[['Peso', `${espacos(item.espacos)}, categoria ${categoria(item.categoria)}`]]} />
    </>
  )
}
