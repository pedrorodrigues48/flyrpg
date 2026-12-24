import { useEffect, useState, type ReactNode } from 'react'
import { CHAVE_DO_TOKEN, guardarToken, SESSAO_EXPIRADA, tokenGuardado } from '../api/cliente'
import { contas } from '../api/fly'
import type { Conta } from '../api/tipos'
import { comoErro } from '../util/usarDados'
import { ContextoDaSessao } from './contexto'

/** Guarda quem está logado. O token fica no localStorage e vale 8 horas. */
export function ProvedorDeSessao({ children }: { children: ReactNode }) {
  const [conta, setConta] = useState<Conta | null>(null)
  const [carregando, setCarregando] = useState(() => tokenGuardado() !== null)
  const [aviso, setAviso] = useState<string | null>(null)

  useEffect(() => {
    if (!tokenGuardado()) {
      // Confere de novo ao abrir: sem login, nenhuma ficha fica no aparelho
      guardarToken(null)
      return
    }
    contas
      .eu()
      .then(setConta, (e: unknown) => {
        // Só esquece o login se a API disser que ele venceu; se ela estiver fora do ar, mantém.
        const erro = comoErro(e)
        if (erro.status === 401) guardarToken(null)
        else setAviso(erro.mensagens.join(' '))
      })
      .finally(() => setCarregando(false))
  }, [])

  useEffect(() => {
    function expirou() {
      guardarToken(null)
      setConta(null)
      setAviso('Sua sessão expirou. Entre de novo para continuar.')
    }
    window.addEventListener(SESSAO_EXPIRADA, expirou)
    return () => window.removeEventListener(SESSAO_EXPIRADA, expirou)
  }, [])

  useEffect(() => {
    // Saiu em outra aba deste navegador: sai aqui também
    function mudouEmOutraAba(evento: StorageEvent) {
      if (evento.key === CHAVE_DO_TOKEN && !evento.newValue) setConta(null)
    }
    window.addEventListener('storage', mudouEmOutraAba)
    return () => window.removeEventListener('storage', mudouEmOutraAba)
  }, [])

  async function entrar(email: string, senha: string) {
    const acesso = await contas.entrar(email, senha)
    guardarToken(acesso.token)
    setConta(await contas.eu())
    setAviso(null)
  }

  async function cadastrar(nome: string, email: string, senha: string) {
    await contas.cadastrar(nome, email, senha)
    await entrar(email, senha)
  }

  function sair() {
    guardarToken(null)
    setConta(null)
  }

  async function trocarSenha(atual: string, nova: string) {
    const acesso = await contas.trocarSenha(atual, nova)
    guardarToken(acesso.token)
  }

  async function apagarConta(senha: string) {
    await contas.apagar(senha)
    sair()
    setAviso('Sua conta foi apagada.')
  }

  return (
    <ContextoDaSessao.Provider value={{ conta, carregando, aviso, entrar, cadastrar, sair, trocarSenha, apagarConta }}>
      {children}
    </ContextoDaSessao.Provider>
  )
}
