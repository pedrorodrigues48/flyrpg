import type { Conteudo, DadosDeTalento } from '../../api/tipos'
import { ATRIBUTOS } from '../../util/formato'
import type { Campo } from './campos'
import { TODOS_OS_EFEITOS } from './efeitos'
import type { Entrada } from './ListaDeConteudo'

const temUsos = (v: Record<string, string>) => !!v['usos.base']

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
  { chave: 'usos.base', rotulo: 'Usos (opcional)', tipo: 'numero', opcional: true, levaOGrupo: true, min: 1, max: 20, mais: true, linha: 'usos' },
  {
    chave: 'usos.descanso', rotulo: 'Voltam no descanso', tipo: 'selecao', padrao: 'LONGO', mais: true, linha: 'usos', quando: temUsos,
    opcoes: [{ valor: 'LONGO', nome: 'Longo' }, { valor: 'CURTO', nome: 'Curto ou longo' }],
  },
  { chave: 'usos.vezesONivel', rotulo: '', tipo: 'oculto', padrao: '0', quando: temUsos },
  {
    chave: 'ativavel', rotulo: 'Os efeitos valem', tipo: 'simNao', padrao: 'false', mais: true, linha: 'usos', quando: temUsos,
    opcoes: [{ valor: 'false', nome: 'Sempre' }, { valor: 'true', nome: 'Só depois de usar' }],
  },
]

export function entradaDeTalento(t: Conteudo<DadosDeTalento>): Entrada<Conteudo<DadosDeTalento>> {
  return {
    chave: t.codigo, nome: t.nome, origem: t.origem, fonte: t.fonte, valor: t,
    resumo: t.dados.preRequisitos ? `pede ${t.dados.preRequisitos}` : 'sem pré-requisito',
  }
}
