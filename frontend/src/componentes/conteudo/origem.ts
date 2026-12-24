import type { OrigemDoConteudo } from '../../api/tipos'

/** A etiqueta discreta de cada linha: "Meu", "Da campanha" ou o nome da fonte (SRD 5.1). */
export function etiquetaDe(origem: OrigemDoConteudo, fonte: string): string {
  if (origem === 'MEU') return 'Meu'
  if (origem === 'CAMPANHA') return 'Da campanha'
  return fonte || 'SRD'
}

export const FILTROS: { origem: OrigemDoConteudo; nome: string }[] = [
  { origem: 'SRD', nome: 'Só do SRD' },
  { origem: 'MEU', nome: 'Só os meus' },
  { origem: 'CAMPANHA', nome: 'Só da campanha' },
]
