import { createContext, useContext } from 'react'
import type { Conta } from '../api/tipos'

export type Sessao = {
  conta: Conta | null
  /** Enquanto confere se o token guardado ainda vale. */
  carregando: boolean
  /** Recado para a tela de entrar, como "sua sessão expirou". */
  aviso: string | null
  entrar: (email: string, senha: string) => Promise<void>
  cadastrar: (nome: string, email: string, senha: string) => Promise<void>
  sair: () => void
  /** Troca a senha e continua dentro; os outros aparelhos precisam entrar de novo. */
  trocarSenha: (atual: string, nova: string) => Promise<void>
  /** Depois disto não há mais conta: volta para a tela de entrar. */
  apagarConta: (senha: string) => Promise<void>
}

export const ContextoDaSessao = createContext<Sessao | null>(null)

export function useSessao(): Sessao {
  const sessao = useContext(ContextoDaSessao)
  if (!sessao) throw new Error('useSessao precisa estar dentro do ProvedorDeSessao')
  return sessao
}
