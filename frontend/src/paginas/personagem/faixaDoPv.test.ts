import { describe, expect, it } from 'vitest'
import { faixaDoPv, vidaNaFicha } from './faixaDoPv'

describe('faixaDoPv', () => {
  it('acima da metade é cheio', () => {
    expect(faixaDoPv(9, 17)).toBe('cheio')
  })

  it('metade ou menos é baixo', () => {
    expect(faixaDoPv(8, 16)).toBe('baixo')
    expect(faixaDoPv(5, 17)).toBe('baixo')
  })

  it('um quarto ou menos é crítico', () => {
    expect(faixaDoPv(4, 16)).toBe('critico')
    expect(faixaDoPv(0, 17)).toBe('critico')
  })
})

describe('a vida na ficha inteira', () => {
  const pv = (atual: number, caido = false, morto = false) => vidaNaFicha({ atual, maximo: 20, caido, morto })
  it('só muda com pouca vida, e cair vale mais que a faixa', () => {
    expect(vidaNaFicha(undefined)).toBeUndefined()
    expect(pv(20)).toBeUndefined()
    expect(pv(10)).toBe('baixo')
    expect(pv(5)).toBe('critico')
    expect(pv(0, true)).toBe('caido')
    expect(pv(0, false, true)).toBe('caido')
  })
})
