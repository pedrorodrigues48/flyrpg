import type { ArmaDoAgente, CatalogoDoOp, ItemDoAgente, OrigemDoAgente, PoderDoAgente, Ritual, TrilhaDoAgente } from '../../api/op'
import type { ReactNode } from 'react'
import { armaEscrita, categoria, ehDoSistema, espacos, FORMAS, nomesDePericias } from './nomes'
import { TextoDaRegra } from './TextoDaRegra'
import estilo from './Detalhes.module.css'

type Fato = [nome: string, valor: ReactNode]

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
      <TextoDaRegra texto={origem.descricao} doSistema={ehDoSistema(origem.codigo)} />
      <Fatos fatos={[['Perícias', nomesDePericias(catalogo, origem.pericias)], [
        origem.poder?.nome ?? '', origem.poder && <TextoDaRegra texto={origem.poder.descricao} doSistema={ehDoSistema(origem.codigo)} />,
      ]]} />
    </>
  )
}

export function DetalheDoPoder({ poder }: { poder: PoderDoAgente }) {
  return (
    <>
      <TextoDaRegra texto={poder.descricao} doSistema={ehDoSistema(poder.codigo)} />
      <Fatos fatos={[['Pede', poder.requisito], ['Custa', poder.custo]]} />
    </>
  )
}

export function DetalheDaTrilha({ trilha }: { trilha: TrilhaDoAgente }) {
  return (
    <>
      <TextoDaRegra texto={trilha.descricao} doSistema={ehDoSistema(trilha.codigo)} />
      <Fatos fatos={trilha.habilidades.map((h): Fato => [
        `${h.nex}%: ${h.nome}${h.custo ? ` (${h.custo})` : ''}`, <TextoDaRegra key={h.nex} texto={h.descricao} doSistema={ehDoSistema(trilha.codigo)} />,
      ])} />
    </>
  )
}

export function DetalheDoRitual({ ritual: r }: { ritual: Ritual }) {
  return (
    <>
      <TextoDaRegra texto={r.descricao} doSistema={ehDoSistema(r.codigo)} />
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
      <TextoDaRegra texto={item.descricao} doSistema={ehDoSistema(item.codigo)} />
      <Fatos fatos={[['Peso', `${espacos(item.espacos)}, categoria ${categoria(item.categoria)}`]]} />
    </>
  )
}
