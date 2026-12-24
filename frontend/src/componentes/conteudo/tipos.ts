import type { QualquerConteudo } from '../../api/tipos'

export const NOME_DO_TIPO: Record<QualquerConteudo['tipo'], string> = {
  ITEM: 'Item', MAGIA: 'Magia', MONSTRO: 'Monstro', SUBCLASSE: 'Subclasse', RACA: 'Raça', ANTECEDENTE: 'Antecedente', TALENTO: 'Talento',
}
