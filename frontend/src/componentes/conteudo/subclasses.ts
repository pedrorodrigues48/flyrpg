import type { Classe, Conteudo, DadosDeSubclasse, RegraDeCaracteristica } from '../../api/tipos'
import type { Campo } from './campos'
import type { Entrada } from './ListaDeConteudo'

export function camposDaSubclasse(classe: string, nivel: number): Campo[] {
  return [
    // A classe vem de onde a pessoa está: não precisa perguntar
    { chave: 'classe', rotulo: '', tipo: 'oculto', padrao: JSON.stringify(classe) },
    { chave: 'descricao', rotulo: 'Descrição (opcional)', tipo: 'area', opcional: true, maximoDeLetras: 10000 },
    { chave: 'caracteristicas', rotulo: 'Características', tipo: 'caracteristicas', padrao: JSON.stringify([caracteristicaNova(nivel)]) },
    { chave: 'magias', rotulo: 'Magias que ela dá', tipo: 'magiasPorNivel', opcional: true, mais: true, min: nivel },
    { chave: 'soNaLista', rotulo: '', tipo: 'oculto', opcional: true },
  ]
}

/** No compêndio, fora de um personagem, a classe é uma pergunta. */
export function camposDaSubclasseDe(classes: Classe[]): Campo[] {
  const [, ...resto] = camposDaSubclasse('', 3)
  return [
    { chave: 'classe', rotulo: 'Classe', tipo: 'selecao', padrao: classes[0]!.codigo, opcoes: classes.map((c) => ({ valor: c.codigo, nome: c.nome })) },
    ...resto,
  ]
}

export function caracteristicaNova(nivel: number): RegraDeCaracteristica {
  return { codigo: null, nome: '', nivel, descricao: '', efeitos: [], usos: null, danoExtra: null }
}

export function entradaDeSubclasse(s: Conteudo<DadosDeSubclasse>): Entrada<Conteudo<DadosDeSubclasse>> {
  return {
    chave: s.codigo, nome: s.nome, origem: s.origem, fonte: s.fonte, valor: s, grupo: s.dados.classe,
    resumo: s.dados.caracteristicas.map((c) => c.nome).slice(0, 3).join(', '),
  }
}
