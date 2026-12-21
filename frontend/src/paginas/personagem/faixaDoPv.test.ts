import { describe, expect, it } from 'vitest'
import { faixaDoPv } from './faixaDoPv'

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
