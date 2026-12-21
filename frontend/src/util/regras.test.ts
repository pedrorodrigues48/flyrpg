import { describe, expect, it } from 'vitest'
import { custoDoValor, modificador, pontosGastos } from './regras'

describe('compra de pontos', () => {
  it('custa 0 no 8 e 9 no 15, com o salto do 14 e do 15', () => {
    expect(custoDoValor(8)).toBe(0)
    expect(custoDoValor(13)).toBe(5)
    expect(custoDoValor(14)).toBe(7)
    expect(custoDoValor(15)).toBe(9)
  })

  it('recusa valores fora de 8 a 15', () => {
    expect(() => custoDoValor(16)).toThrow('vai de 8 a 15')
    expect(() => custoDoValor(7)).toThrow('vai de 8 a 15')
  })

  it('soma os 27 pontos de uma distribuição válida', () => {
    const atributos = { forca: 15, destreza: 14, constituicao: 13, inteligencia: 12, sabedoria: 10, carisma: 8 }
    expect(pontosGastos(atributos)).toBe(9 + 7 + 5 + 4 + 2 + 0)
  })
})

describe('modificador', () => {
  it('arredonda para baixo, inclusive nos ímpares abaixo de 10', () => {
    expect(modificador(10)).toBe(0)
    expect(modificador(11)).toBe(0)
    expect(modificador(9)).toBe(-1)
    expect(modificador(8)).toBe(-1)
    expect(modificador(15)).toBe(2)
  })
})
