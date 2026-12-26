import type { Campo } from './campos'

const temUsos = (v: Record<string, string>) => !!v['usos.base']

/** Um contador que volta no descanso, igual para talentos, raças e antecedentes. */
export const CAMPOS_DE_USOS: Campo[] = [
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
