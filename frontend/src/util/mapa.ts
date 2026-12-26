/** As letras que aparecem na ficha do mapa. */
export function iniciais(nome: string): string {
  const partes = nome.trim().split(/\s+/).filter(Boolean)
  if (partes.length === 0) return '?'
  if (partes.length === 1) return partes[0]!.slice(0, 2)
  return (partes[0]![0]! + partes[1]![0]!).toUpperCase()
}

export type Casa = { x: number; y: number }

/** Na grade do 5e, andar na diagonal custa o mesmo que andar reto. */
export function casasEntre(a: Casa, b: Casa): number {
  return Math.max(Math.abs(a.x - b.x), Math.abs(a.y - b.y))
}
