// Qual cor a barra de PV mostra.

/** Como a ficha inteira mostra a vida: a borda muda com pouca vida e a cor apaga quando o personagem cai. */
export function vidaNaFicha(pv: { atual: number; maximo: number; caido: boolean; morto: boolean } | undefined) {
  if (!pv) return undefined
  if (pv.morto || pv.caido) return 'caido'
  const faixa = faixaDoPv(pv.atual, pv.maximo)
  return faixa === 'cheio' ? undefined : faixa
}

/** Faixa de cor da barra: cheio, baixo (metade ou menos) e crítico (um quarto ou menos). */
export function faixaDoPv(atual: number, maximo: number): 'cheio' | 'baixo' | 'critico' {
  if (maximo <= 0 || atual <= maximo / 4) return 'critico'
  if (atual <= maximo / 2) return 'baixo'
  return 'cheio'
}
