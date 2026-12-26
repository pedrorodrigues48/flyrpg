import { describe, expect, it } from 'vitest'
import { API_FORA_DO_AR, erroDaResposta } from './cliente'

describe('erroDaResposta', () => {
  it('usa a lista de erros da regra do jogo (422)', () => {
    const erro = erroDaResposta(422, { title: 'Regra do jogo', erros: ['Guerreiro não conjura magias'] })
    expect(erro.mensagens).toEqual(['Guerreiro não conjura magias'])
  })

  it('guarda os campos inválidos (400) para mostrar perto de cada campo', () => {
    const erro = erroDaResposta(400, { title: 'Dados inválidos', campos: { email: 'E-mail inválido' } })
    expect(erro.campos.email).toBe('E-mail inválido')
    expect(erro.mensagens).toEqual(['E-mail inválido'])
  })

  it('usa o detail quando não há lista', () => {
    expect(erroDaResposta(401, { detail: 'E-mail ou senha errados' }).mensagens).toEqual(['E-mail ou senha errados'])
  })

  it('um erro interno vira uma frase em português, sem o texto do servidor', () => {
    const erro = erroDaResposta(500, { status: 500, error: 'Internal Server Error' })
    expect(erro.mensagens[0]).toMatch(/^Algo deu errado no FlyRPG/)
  })

  it('avisa que a API está fora do ar quando o proxy responde sem JSON', () => {
    expect(erroDaResposta(502, null).mensagens).toEqual([API_FORA_DO_AR])
  })
})
