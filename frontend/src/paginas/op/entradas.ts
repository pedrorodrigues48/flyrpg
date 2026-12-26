// Cada coisa do catálogo como uma linha de lista.
import type { ArmaDoAgente, CatalogoDoOp, ItemDoAgente, OrigemDoAgente, PoderDoAgente, Ritual, TrilhaDoAgente } from '../../api/op'
import type { Entrada } from '../../componentes/conteudo/ListaDeConteudo'
import { armaEscrita, categoria, ELEMENTOS, espacos, nomesDePericias, TIPOS_DE_ITEM } from './nomes'

const FONTE = 'Do catálogo'

function linha<T extends { codigo: string; nome: string }>(valor: T, resumo: string, mais?: Pick<Entrada<T>, 'destaque' | 'grupo'>): Entrada<T> {
  return { chave: valor.codigo, nome: valor.nome, origem: 'SRD', fonte: FONTE, resumo, valor, ...mais }
}

export const entradaDeOrigem = (catalogo: CatalogoDoOp) => (o: OrigemDoAgente) => linha(o, nomesDePericias(catalogo, o.pericias) || 'sem perícias')
export const entradaDeTrilha = (t: TrilhaDoAgente) => linha(t, t.descricao)
export const entradaDePoder = (p: PoderDoAgente) =>
  linha(p, p.requisito ? `Pede ${p.requisito}` : 'Sem requisito', { destaque: p.custo ?? undefined, grupo: p.de[0] })
export const entradaDeRitual = (r: Ritual) =>
  linha(r, `${ELEMENTOS[r.elemento]}, ${r.execucao.toLowerCase()}`, { destaque: `${r.circulo}º`, grupo: r.elemento })
export const entradaDeArma = (a: ArmaDoAgente) => linha(a, armaEscrita(a), { destaque: `Cat. ${categoria(a.categoria)}`, grupo: TIPOS_DE_ITEM.ARMA })
export const entradaDeItem = (i: ItemDoAgente) => linha(i, espacos(i.espacos), { destaque: `Cat. ${categoria(i.categoria)}`, grupo: TIPOS_DE_ITEM[i.tipo] })
