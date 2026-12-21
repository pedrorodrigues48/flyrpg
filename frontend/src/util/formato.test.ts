import { describe, expect, it } from 'vitest'
import { metros, PERICIAS, periciasDo, plural, sinal } from './formato'

describe('formato', () => {
  it('mostra o sinal em todo bônus, com o menos tipográfico', () => {
    expect(sinal(3)).toBe('+3')
    expect(sinal(0)).toBe('+0')
    expect(sinal(-1)).toBe('−1')
  })

  it('converte pés em metros como nos livros em português', () => {
    expect(metros(30)).toBe('9 m')
    expect(metros(25)).toBe('7,5 m')
  })

  it('tem as 18 perícias do SRD, e a Destreza agrupa três delas', () => {
    expect(Object.keys(PERICIAS)).toHaveLength(18)
    expect(periciasDo('DESTREZA')).toEqual(['ACROBACIA', 'FURTIVIDADE', 'PRESTIDIGITACAO'])
  })

  it('escreve singular e plural', () => {
    expect(plural(1, 'magia', 'magias')).toBe('1 magia')
    expect(plural(3, 'magia', 'magias')).toBe('3 magias')
  })
})
