// Raças e antecedentes: o que o formulário pergunta e como aparecem na lista.
import type { Atributo, Conteudo, DadosDeAntecedente, DadosDeRaca, Opcao, Pericia } from '../../api/tipos'
import { ATRIBUTOS, infoDoAtributo, metros, PERICIAS, sinal } from '../../util/formato'
import { distancia, type Campo } from './campos'
import { TODOS_OS_EFEITOS } from './efeitos'
import type { Entrada } from './ListaDeConteudo'
import { CAMPOS_DE_USOS } from './usos'

const comoOpcoes = (lista: Opcao[]) => lista.map((o) => ({ valor: o.codigo, nome: o.nome }))
const DE_PERICIA = Object.entries(PERICIAS)
  .map(([valor, p]) => ({ valor, nome: p.nome }))
  .sort((a, b) => a.nome.localeCompare(b.nome, 'pt'))

const DESCRICAO: Campo = { chave: 'descricao', rotulo: 'O que faz (opcional)', tipo: 'area', opcional: true, maximoDeLetras: 10000 }
const EFEITOS: Campo = { chave: 'efeitos', rotulo: 'Efeitos', tipo: 'efeitos', efeitos: TODOS_OS_EFEITOS }

const saberes = (idiomas: Opcao[], ferramentas: Opcao[], padrao: string): Campo[] => [
  { chave: 'saberes.idiomas', rotulo: 'Idiomas', tipo: 'marcas', opcional: true, mais: true, padrao, opcoes: comoOpcoes(idiomas) },
  { chave: 'saberes.idiomasAEscolher', rotulo: 'Idiomas à escolha', tipo: 'numero', padrao: '0', min: 0, max: 5, mais: true, linha: 'escolhas' },
  { chave: 'saberes.ferramentasAEscolher', rotulo: 'Ferramentas à escolha', tipo: 'numero', padrao: '0', min: 0, max: 5, mais: true, linha: 'escolhas' },
  { chave: 'saberes.ferramentas', rotulo: 'Ferramentas', tipo: 'marcas', opcional: true, mais: true, opcoes: comoOpcoes(ferramentas) },
  { chave: 'saberes.opcoesDeFerramenta', rotulo: '', tipo: 'oculto', opcional: true },
]

const quantas = (chave: string, rotulo: string, max: number, linha: string): Campo => ({
  chave, rotulo, tipo: 'numero', padrao: '0', min: 0, max, mais: true, linha,
})

export function camposDaRaca(idiomas: Opcao[], ferramentas: Opcao[]): Campo[] {
  return [
    {
      chave: 'tamanho', rotulo: 'Tamanho', tipo: 'selecao', padrao: 'MEDIO', linha: 'corpo',
      opcoes: [{ valor: 'MEDIO', nome: 'Médio' }, { valor: 'PEQUENO', nome: 'Pequeno' }],
    },
    { ...distancia('deslocamento', 'Deslocamento', 120, 0), padrao: '9', linha: 'corpo' },
    ...ATRIBUTOS.map((a): Campo => ({
      chave: `bonusDeAtributo.${a.codigo}`, rotulo: `Bônus em ${a.sigla}`, tipo: 'numero', opcional: true, min: -2, max: 4, linha: 'bonus',
    })),
    DESCRICAO,
    EFEITOS,
    quantas('atributosAEscolher', 'Atributos à escolha para +1', 6, 'mais'),
    quantas('pvExtraPorNivel', 'PV a mais por nível', 5, 'mais'),
    { chave: 'atributosProibidosNaEscolha', rotulo: '', tipo: 'oculto', opcional: true },
    { chave: 'pericias', rotulo: 'Perícias que já vêm', tipo: 'marcas', opcional: true, mais: true, opcoes: DE_PERICIA },
    quantas('periciasAEscolher', 'Perícias à escolha', 4, 'pericias'),
    ...saberes(idiomas, ferramentas, 'comum'),
    {
      chave: 'semPenalidadeDeArmaduraPesada', rotulo: 'Armadura pesada', tipo: 'simNao', padrao: 'false', mais: true, linha: 'combate',
      opcoes: [{ valor: 'false', nome: 'Pode deixar lento' }, { valor: 'true', nome: 'Nunca deixa lento' }],
    },
    {
      chave: 'criticoExtra', rotulo: 'Crítico corpo a corpo', tipo: 'simNao', padrao: 'false', mais: true, linha: 'combate',
      opcoes: [{ valor: 'false', nome: 'Normal' }, { valor: 'true', nome: 'Um dado a mais' }],
    },
    { chave: 'armas', rotulo: '', tipo: 'oculto', opcional: true },
    ...CAMPOS_DE_USOS,
  ]
}

export function camposDoAntecedente(idiomas: Opcao[], ferramentas: Opcao[]): Campo[] {
  return [
    { chave: 'pericias', rotulo: 'Perícias', tipo: 'marcas', opcional: true, opcoes: DE_PERICIA },
    DESCRICAO,
    { ...EFEITOS, mais: true },
    ...saberes(idiomas, ferramentas, ''),
    ...CAMPOS_DE_USOS,
  ]
}

export function bonusDaRaca(raca: Pick<DadosDeRaca, 'bonusDeAtributo' | 'atributosAEscolher'>): string {
  const partes = Object.entries(raca.bonusDeAtributo).map(
    ([atributo, valor]) => `${sinal(valor)} ${infoDoAtributo(atributo as Atributo).nome}`,
  )
  if (raca.atributosAEscolher) partes.push(`+1 em ${raca.atributosAEscolher} à escolha`)
  return partes.join(', ')
}

export const nomesDasPericias = (pericias: Pericia[]) => pericias.map((p) => PERICIAS[p].nome).join(', ')

export function entradaDeRaca(r: Conteudo<DadosDeRaca>): Entrada<Conteudo<DadosDeRaca>> {
  return {
    chave: r.codigo, nome: r.nome, origem: r.origem, fonte: r.fonte, valor: r,
    resumo: bonusDaRaca(r.dados) || 'sem bônus de atributo', destaque: metros(r.dados.deslocamento),
  }
}

export function entradaDeAntecedente(a: Conteudo<DadosDeAntecedente>): Entrada<Conteudo<DadosDeAntecedente>> {
  return {
    chave: a.codigo, nome: a.nome, origem: a.origem, fonte: a.fonte, valor: a,
    resumo: nomesDasPericias(a.dados.pericias) || 'sem perícias',
  }
}
