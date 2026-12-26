import { useEffect } from 'react'
import { contas } from '../api/fly'
import { useConexao } from '../api/conexao'
import estilo from './SemConexao.module.css'

const SEGUNDOS_ENTRE_TENTATIVAS = 10

/** A faixa que aparece quando a API para de responder, e que fica tentando de novo. */
export function SemConexao() {
  const { caiu, guardadoEm } = useConexao()

  useEffect(() => {
    if (!caiu) return
    const tentar = () => void contas.eu().catch(() => undefined)
    const relogio = setInterval(tentar, SEGUNDOS_ENTRE_TENTATIVAS * 1000)
    window.addEventListener('online', tentar)
    return () => {
      clearInterval(relogio)
      window.removeEventListener('online', tentar)
    }
  }, [caiu])

  if (!caiu) return null
  return (
    <p className={`aviso ${estilo.faixa}`} role="status">
      {guardadoEm
        ? `Sem conexão. Esta é a cópia guardada neste aparelho em ${quando(guardadoEm)}: dá para ler, mas nada do que você mudar vale.`
        : 'Sem conexão com o FlyRPG. Tentando de novo…'}
    </p>
  )
}

const quando = (dia: Date) => dia.toLocaleString('pt-BR', { day: '2-digit', month: '2-digit', hour: '2-digit', minute: '2-digit' })
