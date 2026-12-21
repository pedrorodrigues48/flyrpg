// Qual cor a barra de PV mostra.

/** Faixa de cor da barra: cheio, baixo (metade ou menos) e crítico (um quarto ou menos). */
export function faixaDoPv(atual: number, maximo: number): 'cheio' | 'baixo' | 'critico' {
  if (maximo <= 0 || atual <= maximo / 4) return 'critico'
  if (atual <= maximo / 2) return 'baixo'
  return 'cheio'
}
