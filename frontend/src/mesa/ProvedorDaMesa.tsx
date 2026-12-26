import { useEffect, useMemo, useRef, useState, type ReactNode } from 'react'
import { tokenGuardado } from '../api/cliente'
import { ContextoDaMesa, enderecoDaMesa, type AvisoDaMesa, type Mesa, type Ouvinte, type Presente } from './contextoDaMesa'

const ESPERA_PARA_RECONECTAR_MS = 2000

/** Abre a conexão da mesa enquanto a tela da campanha está aberta e tenta de novo se ela cair. */
export function ProvedorDaMesa({ campanhaId, children }: { campanhaId: number; children: ReactNode }) {
  const [conectado, setConectado] = useState(false)
  const [presentes, setPresentes] = useState<Presente[]>([])
  const ouvintes = useRef(new Set<Ouvinte>())

  useEffect(() => {
    if (!tokenGuardado() || typeof WebSocket === 'undefined') return
    let vivo = true
    let conexao: WebSocket | null = null
    let espera: ReturnType<typeof setTimeout> | undefined

    function abrir() {
      // Lê de novo a cada vez: trocar a senha derruba a conexão e troca o token
      const token = tokenGuardado()
      if (!token) return
      const nova = new WebSocket(enderecoDaMesa(campanhaId, token))
      conexao = nova
      nova.onopen = () => {
        if (!vivo) return
        setConectado(true)
        // Pode ter mudado algo enquanto estava fora do ar
        ouvintes.current.forEach((o) => o({ tipo: 'reconectou', dados: null }))
      }
      nova.onmessage = (evento: MessageEvent<string>) => {
        let aviso: AvisoDaMesa
        try {
          aviso = JSON.parse(evento.data) as AvisoDaMesa
        } catch {
          return
        }
        if (aviso.tipo === 'presenca') setPresentes(aviso.dados as Presente[])
        else ouvintes.current.forEach((o) => o(aviso))
      }
      nova.onclose = () => {
        if (!vivo) return
        setConectado(false)
        setPresentes([])
        espera = setTimeout(abrir, ESPERA_PARA_RECONECTAR_MS)
      }
    }
    abrir()

    return () => {
      vivo = false
      clearTimeout(espera)
      conexao?.close()
    }
  }, [campanhaId])

  const mesa = useMemo<Mesa>(
    () => ({
      conectado,
      presentes,
      ouvir: (ouvinte) => {
        ouvintes.current.add(ouvinte)
        return () => ouvintes.current.delete(ouvinte)
      },
    }),
    [conectado, presentes],
  )

  return <ContextoDaMesa.Provider value={mesa}>{children}</ContextoDaMesa.Provider>
}
