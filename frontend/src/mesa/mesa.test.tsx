import { act, render, screen } from '@testing-library/react'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { guardarToken } from '../api/cliente'
import { enderecoDaMesa, useAoVivo } from './contextoDaMesa'
import { NaMesaAgora } from './NaMesaAgora'
import { ProvedorDaMesa } from './ProvedorDaMesa'

class SocketFalso {
  static todos: SocketFalso[] = []
  onopen: (() => void) | null = null
  onclose: (() => void) | null = null
  onmessage: ((e: { data: string }) => void) | null = null
  fechado = false
  constructor(public url: string) {
    SocketFalso.todos.push(this)
  }
  close() {
    this.fechado = true
  }
  receber(tipo: string, dados: unknown = {}) {
    this.onmessage?.({ data: JSON.stringify({ tipo, dados }) })
  }
}

function Ouvinte({ aoAvisar }: { aoAvisar: () => void }) {
  useAoVivo(['rolagem'], aoAvisar)
  return null
}

function socket(i: number): SocketFalso {
  const s = SocketFalso.todos[i]
  if (!s) throw new Error(`sem socket ${i}`)
  return s
}

describe('mesa ao vivo', () => {
  beforeEach(() => {
    SocketFalso.todos = []
    vi.stubGlobal('WebSocket', SocketFalso)
    guardarToken('abc')
  })
  afterEach(() => {
    vi.unstubAllGlobals()
    vi.useRealTimers()
  })

  it('monta o endereço com a campanha e o token', () => {
    expect(enderecoDaMesa(3, 'a b', { protocol: 'http:', host: 'x:1' } as Location)).toBe(
      'ws://x:1/ws/mesa?campanha=3&token=a%20b',
    )
    expect(enderecoDaMesa(3, 't', { protocol: 'https:', host: 'x' } as Location)).toBe('wss://x/ws/mesa?campanha=3&token=t')
  })

  it('mostra quem está na mesa depois de conectar', () => {
    render(
      <ProvedorDaMesa campanhaId={3}>
        <NaMesaAgora />
      </ProvedorDaMesa>,
    )
    expect(screen.getByText(/desconectada/i)).toBeInTheDocument()
    const aberto = socket(0)
    expect(aberto.url).toContain('campanha=3')
    act(() => {
      aberto.onopen?.()
      aberto.receber('presenca', [
        { nome: 'Ana', mestre: true },
        { nome: 'Pedro', mestre: false },
      ])
    })
    expect(screen.getByText('Na mesa agora')).toBeInTheDocument()
    expect(screen.getByText('Ana (mestre)')).toBeInTheDocument()
    expect(screen.getByText('Pedro')).toBeInTheDocument()
  })

  it('avisa só quem escuta aquele tipo', () => {
    const aoAvisar = vi.fn()
    render(
      <ProvedorDaMesa campanhaId={3}>
        <Ouvinte aoAvisar={aoAvisar} />
      </ProvedorDaMesa>,
    )
    const aberto = socket(0)
    act(() => aberto.receber('chat'))
    expect(aoAvisar).not.toHaveBeenCalled()
    act(() => aberto.receber('rolagem'))
    expect(aoAvisar).toHaveBeenCalledTimes(1)
  })

  it('reconecta depois de cair e fecha ao sair da tela', () => {
    vi.useFakeTimers()
    const { unmount } = render(<ProvedorDaMesa campanhaId={3}>{null}</ProvedorDaMesa>)
    act(() => socket(0).onclose?.())
    act(() => {
      vi.advanceTimersByTime(2100)
    })
    expect(SocketFalso.todos).toHaveLength(2)
    unmount()
    expect(socket(1).fechado).toBe(true)
  })
})
