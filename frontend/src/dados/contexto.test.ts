import { describe, expect, it } from 'vitest'
import { modoPara } from './contexto'

describe('modoPara', () => {
  it('mantém vantagem e desvantagem num d20 sozinho, com bônus', () => {
    expect(modoPara('1d20+5', 'VANTAGEM')).toBe('VANTAGEM')
    expect(modoPara('d20 - 1', 'DESVANTAGEM')).toBe('DESVANTAGEM')
  })

  it('volta para normal em qualquer outra expressão', () => {
    expect(modoPara('2d6+3', 'VANTAGEM')).toBe('NORMAL')
    expect(modoPara('2d20', 'VANTAGEM')).toBe('NORMAL')
    expect(modoPara('1d20+1d4', 'VANTAGEM')).toBe('NORMAL')
  })
})
