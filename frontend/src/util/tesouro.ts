/** Divide as moedas em partes iguais; o que sobra vai, uma moeda por vez, para os primeiros. */
export function dividir(total: number, partes: number): number[] {
  const base = Math.floor(total / partes)
  const resto = total % partes
  return Array.from({ length: partes }, (_, i) => base + (i < resto ? 1 : 0))
}
