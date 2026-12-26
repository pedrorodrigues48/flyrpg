import type { OrigemDoConteudo } from '../../api/tipos'

/** A etiqueta discreta de cada linha: "Meu", "Da campanha" ou o nome da fonte (SRD 5.1). Vazia: não há o que dizer. */
export function etiquetaDe(origem: OrigemDoConteudo, fonte: string): string {
  if (origem === 'MEU') return 'Meu'
  if (origem === 'CAMPANHA') return 'Da campanha'
  return fonte
}

export const FILTROS: { origem: OrigemDoConteudo; nome: string }[] = [
  { origem: 'SRD', nome: 'Prontos' },
  { origem: 'MEU', nome: 'Só os meus' },
  { origem: 'CAMPANHA', nome: 'Só da campanha' },
]
