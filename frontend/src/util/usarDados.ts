// Dois ganchos (hooks) que todas as telas usam para falar com a API.
import { useEffect, useRef, useState } from 'react'
import { ErroDaApi } from '../api/cliente'
import { useConexao } from '../api/conexao'

export function comoErro(erro: unknown): ErroDaApi {
  if (erro instanceof ErroDaApi) return erro
  return new ErroDaApi(0, [erro instanceof Error ? erro.message : 'Algo deu errado'])
}

type Resultado<T> = { de: string; dados?: T; erro?: ErroDaApi }

/**
 * Carrega dados quando a tela abre e de novo sempre que a chave muda.
 * Enquanto recarrega, continua mostrando os dados antigos. Se a conexão caiu e voltou, busca de novo.
 */
export function useCarregar<T>(buscar: () => Promise<T>, chave: string | number) {
  const [versao, setVersao] = useState(0)
  const [resultado, setResultado] = useState<Resultado<T>>({ de: '' })
  const buscarAtual = useRef(buscar)
  const trocas = useRef(0)
  const { voltas } = useConexao()
  const alvo = `${chave}#${versao}.${voltas}`

  useEffect(() => {
    buscarAtual.current = buscar
  })

  useEffect(() => {
    let valeAinda = true
    // Se a tela trocou os dados enquanto a busca ia e voltava, o que chegou já é velho
    const antes = trocas.current
    buscarAtual.current().then(
      (dados) => valeAinda && trocas.current === antes && setResultado({ de: alvo, dados }),
      (erro: unknown) =>
        valeAinda &&
        trocas.current === antes &&
        // Uma falha ao buscar de novo não apaga o que já estava na tela
        setResultado((r) => ({ de: alvo, dados: r.de.startsWith(`${chave}#`) ? r.dados : undefined, erro: comoErro(erro) })),
    )
    return () => {
      valeAinda = false
    }
  }, [alvo, chave])

  return {
    dados: resultado.dados,
    erro: resultado.de === alvo ? resultado.erro : undefined,
    carregando: resultado.de !== alvo,
    recarregar: () => setVersao((v) => v + 1),
    trocar: (dados: T) => {
      trocas.current++
      setResultado({ de: alvo, dados })
    },
  }
}

/** Faz de novo de tempos em tempos, enquanto a tela está aberta. */
export function useRepetir(fazer: () => void, segundos: number) {
  const atual = useRef(fazer)
  useEffect(() => {
    atual.current = fazer
  })
  useEffect(() => {
    const relogio = setInterval(() => atual.current(), segundos * 1000)
    return () => clearInterval(relogio)
  }, [segundos])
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
