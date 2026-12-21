// Salvar automático: cada mudança vai direto pra API, e a página mostra um "Salvo" discreto.
import { useCallback, useMemo, useRef, useState, type ReactNode } from 'react'
import { ErroDaApi } from '../../api/cliente'
import { ContextoDoSalvamento, useSalvamento, type SituacaoDoSalvamento } from './contextoDoSalvamento'

export function ProvedorDoSalvamento({ children }: { children: ReactNode }) {
  const [situacao, setSituacao] = useState<SituacaoDoSalvamento>('parado')
  const [erro, setErro] = useState<string | null>(null)
  const fila = useRef<Promise<unknown>>(Promise.resolve())
  const pendentes = useRef(0)

  const salvar = useCallback(<T,>(gravar: () => Promise<T>): Promise<T | undefined> => {
    pendentes.current += 1
    setSituacao('salvando')
    setErro(null)
    const vez = fila.current.then(async () => {
      try {
        const resultado = await gravar()
        pendentes.current -= 1
        if (pendentes.current === 0) setSituacao('salvo')
        return resultado
      } catch (e) {
        pendentes.current -= 1
        setSituacao('erro')
        setErro(e instanceof ErroDaApi || (e instanceof Error && e.message) ? (e as Error).message : 'Não deu para salvar. Tente de novo.')
        return undefined
      }
    })
    fila.current = vez
    return vez
  }, [])

  const valor = useMemo(() => ({ situacao, erro, salvar }), [situacao, erro, salvar])
  return <ContextoDoSalvamento.Provider value={valor}>{children}</ContextoDoSalvamento.Provider>
}

/** O aviso discreto: "Salvando…", "Salvo" ou o erro em português. */
export function AvisoDeSalvamento({ className }: { className?: string }) {
  const { situacao, erro } = useSalvamento()
  const texto = situacao === 'salvando' ? 'Salvando…' : situacao === 'salvo' ? 'Salvo' : situacao === 'erro' ? erro : ''
  return (
    <p className={className} role="status" data-situacao={situacao}>
      {texto}
    </p>
  )
}
