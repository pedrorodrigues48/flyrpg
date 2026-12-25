import { expect, it } from 'vitest'
import { quandoVai } from './quando'

it('diz quando é a sessão do jeito que se fala', () => {
  const agora = new Date(2026, 2, 4, 22, 0) // quarta
  expect(quandoVai(new Date(2026, 2, 4, 23, 30), agora)).toBe('hoje às 23h30')
  expect(quandoVai(new Date(2026, 2, 5, 1, 0), agora)).toBe('amanhã às 1h')
  expect(quandoVai(new Date(2026, 2, 7, 19, 0), agora)).toBe('sábado às 19h')
  expect(quandoVai(new Date(2026, 2, 11, 19, 0), agora)).toBe('11 de março às 19h')
  expect(quandoVai(new Date(2027, 0, 9, 19, 0), agora)).toBe('9 de janeiro de 2027 às 19h')
})
