import { describe, expect, it } from 'vitest'
import { dividir } from './tesouro'

describe('dividir moedas', () => {
  it('divide igual e manda o resto para os primeiros', () => {
    expect(dividir(100, 3)).toEqual([34, 33, 33])
    expect(dividir(90, 3)).toEqual([30, 30, 30])
    expect(dividir(2, 4)).toEqual([1, 1, 0, 0])
  })

  it('uma parte só leva tudo e zero moedas não dá nada a ninguém', () => {
    expect(dividir(57, 1)).toEqual([57])
    expect(dividir(0, 3)).toEqual([0, 0, 0])
  })
})
