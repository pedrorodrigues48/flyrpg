import type { TextoDeMagia } from '../../api/tipos'
import { TextoRico } from '../TextoRico'
import { areaEscrita, circuloEscrito, ESCOLAS, salvaguardaEscrita } from './magias'
import { QUEM_CONJURA } from './quemConjura'
import estilo from './DetalheDaMagia.module.css'

/** A magia inteira para ler: os fatos em cima e a descrição embaixo. */
export function DetalheDaMagia({ magia: m, classes }: { magia: TextoDeMagia; classes?: string[] }) {
  const fatos: [string, string | null | undefined][] = [
    ['Tipo', `${circuloEscrito(m.circulo)}, ${ESCOLAS[m.escola].toLowerCase()}`],
    ['Tempo', [m.tempo, m.ritual && 'ritual'].filter(Boolean).join(' ou ')],
    ['Alcance', m.alcance],
    ['Área', m.area && areaEscrita(m.area)],
    ['Duração', m.duracao],
    ['Componentes', m.componentes],
    ['Ataque', m.ataque && (m.ataque === 'A_DISTANCIA' ? 'À distância' : 'Corpo a corpo')],
    ['Salvaguarda', m.salvaguarda && salvaguardaEscrita(m.salvaguarda)],
    ['Classes', classes?.map((c) => QUEM_CONJURA[c] ?? c).sort((a, b) => a.localeCompare(b, 'pt-BR')).join(', ')],
  ]
  return (
    <div className={estilo.detalhe}>
      <dl className={estilo.fatos}>
        {fatos.filter(([, valor]) => valor).map(([nome, valor]) => (
          <div key={nome}>
            <dt>{nome}</dt>
            <dd>{valor}</dd>
          </div>
        ))}
      </dl>
      {m.material && <p>Material: {m.material}</p>}
      <TextoRico texto={m.descricao} />
      {m.emCirculosMaiores && <TextoRico texto={`**${m.circulo === 0 ? 'Em níveis maiores' : 'Em círculos maiores'}.** ${m.emCirculosMaiores}`} />}
    </div>
  )
}
