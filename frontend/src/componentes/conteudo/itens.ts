import type {
  Arma, ArmaduraDoItem, Conteudo, DadosDeItem, GrupoDeItem, Preco, Raridade, Sintonia, TipoDeArmadura, TipoMagico, UnidadeDePeso,
} from '../../api/tipos'
import { CATEGORIAS, danoEscrito, formatarNumero, metros, PROPRIEDADES } from '../../util/formato'
import type { Entrada } from './ListaDeConteudo'

export const GRUPOS: Record<GrupoDeItem, string> = {
  ARMA: 'Armas', ARMADURA: 'Armaduras e escudos', MUNICAO: 'Munição', AVENTURA: 'Aventura', PACOTE: 'Pacotes', FERRAMENTA: 'Ferramentas',
  FOCO: 'Focos de conjuração', INSTRUMENTO: 'Instrumentos', JOGO: 'Jogos', MONTARIA: 'Montarias', VEICULO: 'Veículos e arreios',
  EMBARCACAO: 'Embarcações', MAGICO: 'Itens mágicos',
}

export const RARIDADES: Record<Raridade, string> = {
  COMUM: 'Comum', INCOMUM: 'Incomum', RARO: 'Raro', MUITO_RARO: 'Muito raro', LENDARIO: 'Lendário', ARTEFATO: 'Artefato', VARIA: 'Raridade varia',
}

export const TIPOS_MAGICOS: Record<TipoMagico, string> = {
  ANEL: 'Anel', ARMA: 'Arma', ARMADURA: 'Armadura', BASTAO: 'Bastão', CAJADO: 'Cajado', MARAVILHOSO: 'Item maravilhoso', MUNICAO: 'Munição',
  PERGAMINHO: 'Pergaminho', POCAO: 'Poção', VARINHA: 'Varinha',
}

export const TIPOS_DE_ARMADURA: Record<TipoDeArmadura, string> = { LEVE: 'Leve', MEDIA: 'Média', PESADA: 'Pesada', ESCUDO: 'Escudo' }

export const sintoniaEscrita = (s: Sintonia) => `Pede sintonia${s.quem ? ` ${s.quem}` : ''}`

/** "Média, CA 14 + DES (até +2), desvantagem em Furtividade". */
export function armaduraEscrita(a: ArmaduraDoItem): string {
  if (a.tipo === 'ESCUDO') return 'Escudo, +2 na CA'
  return [
    TIPOS_DE_ARMADURA[a.tipo],
    `CA ${a.caBase}${{ LEVE: ' + DES', MEDIA: ' + DES (até +2)', PESADA: '' }[a.tipo]}`,
    a.forcaMinima > 0 && `FOR ${a.forcaMinima}`,
    a.desvantagemEmFurtividade && 'desvantagem em Furtividade',
  ]
    .filter(Boolean)
    .join(', ')
}

/** Uma família de itens é só para ler: quem entra no inventário é uma das versões dela. */
export const ehFamilia = (d: DadosDeItem) => !!d.magico?.variantes?.length

export const pesoDe = (d: DadosDeItem, unidade: UnidadeDePeso) =>
  unidade === 'KG' ? `${formatarNumero(d.pesoEmQuilos)} kg` : `${formatarNumero(d.pesoEmLibras)} lb`

export const precoDe = (preco: Preco) => `${formatarNumero(preco.quantidade)} ${preco.moeda}`

/** "Marcial. Versátil (1d10). Alcance 6 m, até 18 m com desvantagem." */
export function resumoDaArma(a: Arma): string {
  const propriedades = a.propriedades.map((p) => (p === 'VERSATIL' ? `${PROPRIEDADES[p]} (${a.danoVersatil})` : PROPRIEDADES[p]))
  return [
    a.categoria === 'SIMPLES' ? 'Arma simples' : 'Arma marcial',
    propriedades.join(', '),
    a.alcance && `Alcance ${metros(a.alcance)}${a.alcanceLongo ? `, até ${metros(a.alcanceLongo)} com desvantagem` : ''}`,
    a.especial?.replace(/\.$/, ''),
  ]
    .filter(Boolean)
    .map((t) => `${t}.`)
    .join(' ')
}

export function entradaDeItem(item: Conteudo<DadosDeItem>, unidade: UnidadeDePeso): Entrada<Conteudo<DadosDeItem>> {
  return {
    chave: item.codigo,
    nome: item.nome,
    origem: item.origem,
    fonte: item.fonte,
    resumo: [
      item.dados.magico
        ? [TIPOS_MAGICOS[item.dados.magico.tipo ?? 'MARAVILHOSO'], RARIDADES[item.dados.magico.raridade].toLowerCase()].join(', ')
        : CATEGORIAS[item.dados.categoria],
      item.dados.armadura && armaduraEscrita(item.dados.armadura).split(', ')[1],
      item.dados.arma?.dano && danoEscrito(item.dados.arma.dano, item.dados.arma.tipoDeDano),
      // O SRD não diz o peso da maioria dos itens mágicos
      (item.dados.pesoEmLibras > 0 || !item.dados.magico) && pesoDe(item.dados, unidade),
    ]
      .filter(Boolean)
      .join(' · '),
    grupo: item.dados.grupo ?? undefined,
    destaque: item.dados.preco ? precoDe(item.dados.preco) : undefined,
    valor: item,
  }
}

/** Quando as cargas voltam: "1d6+1" vem dos dados do item. */
export function recargaEscrita(recarga: string | null): string {
  if (recarga === null) return 'não voltam sozinhas'
  return recarga === 'TODAS' ? 'todas voltam ao amanhecer' : `${recarga} voltam ao amanhecer`
}
