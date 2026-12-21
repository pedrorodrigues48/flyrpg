/** Do mais fraco ao mais forte, como a tabela do SRD. */
export const NDS = ['0', '1/8', '1/4', '1/2', ...Array.from({ length: 30 }, (_, i) => String(i + 1))]

/** Tira acento e caixa para a busca achar "urso" em "Urso-Pardo" e "carnical" em "Carniçal". */
export function normalizar(texto: string): string {
  return texto.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase()
}
