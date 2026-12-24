import type { DadosDeItem, Efeito } from '../../api/tipos'
import { formatarNumero, metros, plural } from '../../util/formato'
import { TextoRico } from '../TextoRico'
import estilo from './DetalheDaMagia.module.css'
import { efeitosEscritos } from './efeitos'
import { armaduraEscrita, RARIDADES, recargaEscrita, resumoDaArma, sintoniaEscrita, TIPOS_MAGICOS } from './itens'

type Props = {
  item: Pick<DadosDeItem, 'arma' | 'armadura' | 'magico' | 'transporte' | 'conteudo' | 'descricao'>
  efeitos: Efeito[]
  /** O nome de cada item pelo código, para dizer o que vem no pacote. */
  nomes?: Map<string, string>
}

/** O item inteiro para ler: os números em cima e a descrição embaixo. */
export function DetalheDoItem({ item: d, efeitos, nomes }: Props) {
  const t = d.transporte
  const fatos: [string, string | null | undefined | false][] = [
    ['Tipo', d.magico && [d.magico.tipo && TIPOS_MAGICOS[d.magico.tipo], RARIDADES[d.magico.raridade].toLowerCase()].filter(Boolean).join(', ')],
    ['Sintonia', d.magico?.sintonia && sintoniaEscrita(d.magico.sintonia)],
    ['Cura', d.magico?.cura],
    ['Cargas', d.magico?.cargas && `${d.magico.cargas.total}, ${recargaEscrita(d.magico.cargas.recarga)}`],
    ['Na ficha', efeitosEscritos(efeitos)],
    ['Armadura', d.armadura && armaduraEscrita(d.armadura)],
    ['Velocidade', !!t && (t.deslocamentoEmPes ? metros(t.deslocamentoEmPes) : !!t.milhasPorHora && `${formatarNumero(t.milhasPorHora * 1.6)} km/h`)],
    ['Carga', !!t?.cargaEmLibras && `${formatarNumero(t.cargaEmLibras / 2)} kg`],
  ]
  const comValor = fatos.filter(([, valor]) => valor)
  return (
    <div className={estilo.detalhe}>
      {comValor.length > 0 && (
        <dl className={estilo.fatos}>
          {comValor.map(([nome, valor]) => (
            <div key={nome}>
              <dt>{nome}</dt>
              <dd>{valor}</dd>
            </div>
          ))}
        </dl>
      )}
      {d.arma && <p>{resumoDaArma(d.arma)}</p>}
      {!!d.conteudo?.length && nomes && (
        <p>Vem com: {d.conteudo.map((c) => `${c.quantidade > 1 ? `${c.quantidade}× ` : ''}${nomes.get(c.codigo) ?? c.codigo}`).join(', ')}.</p>
      )}
      {!!d.magico?.variantes?.length && nomes && (
        <p>
          {plural(d.magico.variantes.length, 'versão', 'versões')}: {d.magico.variantes.map((v) => nomes.get(v) ?? v).join(', ')}.
        </p>
      )}
      {d.descricao && <TextoRico texto={d.descricao} />}
    </div>
  )
}
