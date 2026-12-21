// Dois ganchos (hooks) que todas as telas usam para falar com a API.
import { useEffect, useRef, useState } from 'react'
import { ErroDaApi } from '../api/cliente'

export function comoErro(erro: unknown): ErroDaApi {
  if (erro instanceof ErroDaApi) return erro
  return new ErroDaApi(0, [erro instanceof Error ? erro.message : 'Algo deu errado'])
}

type Resultado<T> = { de: string; dados?: T; erro?: ErroDaApi }

/**
 * Carrega dados quando a tela abre e de novo sempre que a chave muda.
 * Enquanto recarrega, continua mostrando os dados antigos.
 */
export function useCarregar<T>(buscar: () => Promise<T>, chave: string | number) {
  const [versao, setVersao] = useState(0)
  const [resultado, setResultado] = useState<Resultado<T>>({ de: '' })
  const buscarAtual = useRef(buscar)
  const alvo = `${chave}#${versao}`

  useEffect(() => {
    buscarAtual.current = buscar
  })

  useEffect(() => {
    let valeAinda = true
    buscarAtual.current().then(
      (dados) => valeAinda && setResultado({ de: alvo, dados }),
      (erro: unknown) => valeAinda && setResultado({ de: alvo, erro: comoErro(erro) }),
    )
    return () => {
      valeAinda = false
    }
  }, [alvo])

  return {
    dados: resultado.dados,
    erro: resultado.de === alvo ? resultado.erro : undefined,
    carregando: resultado.de !== alvo,
    recarregar: () => setVersao((v) => v + 1),
    trocar: (dados: T) => setResultado({ de: alvo, dados }),
  }
}

/** Executa uma ação (salvar, rolar, apagar) guardando se está ocupada e o erro, se houver. */
export function useAcao() {
  const [ocupado, setOcupado] = useState(false)
  const [erro, setErro] = useState<ErroDaApi | null>(null)

  async function executar<T>(acao: () => Promise<T>): Promise<T | undefined> {
    setOcupado(true)
    setErro(null)
    try {
      return await acao()
    } catch (e) {
      setErro(comoErro(e))
      return undefined
    } finally {
      setOcupado(false)
    }
  }

  return { ocupado, erro, executar, limparErro: () => setErro(null) }
}
