import type { Conteudo, DadosDeTalento } from '../../api/tipos'
import { ATRIBUTOS } from '../../util/formato'
import type { Campo } from './campos'
import { TODOS_OS_EFEITOS } from './efeitos'
import { CAMPOS_DE_USOS } from './usos'
import type { Entrada } from './ListaDeConteudo'

export const CAMPOS_DO_TALENTO: Campo[] = [
  { chave: 'descricao', rotulo: 'O que faz', tipo: 'area', opcional: true, maximoDeLetras: 10000 },
  { chave: 'efeitos', rotulo: 'Efeitos', tipo: 'efeitos', efeitos: TODOS_OS_EFEITOS },
  ...ATRIBUTOS.map((a): Campo => ({
    chave: `minimos.${a.codigo}`, rotulo: `${a.sigla} mínima`, tipo: 'numero', opcional: true, min: 1, max: 20, mais: true, linha: 'atributos',
  })),
  {
    chave: 'conjura', rotulo: 'Quem pode pegar', tipo: 'simNao', padrao: 'false', mais: true,
    opcoes: [{ valor: 'false', nome: 'Qualquer um' }, { valor: 'true', nome: 'Só quem conjura uma magia' }],
  },
  ...CAMPOS_DE_USOS,
]

export function entradaDeTalento(t: Conteudo<DadosDeTalento>): Entrada<Conteudo<DadosDeTalento>> {
  return {
    chave: t.codigo, nome: t.nome, origem: t.origem, fonte: t.fonte, valor: t,
    resumo: t.dados.preRequisitos ? `pede ${t.dados.preRequisitos}` : 'sem pré-requisito',
  }
}
