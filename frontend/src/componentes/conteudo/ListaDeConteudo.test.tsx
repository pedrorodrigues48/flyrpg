import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { useState } from 'react'
import { describe, expect, it, vi } from 'vitest'
import type { OrigemDoConteudo } from '../../api/tipos'
import { ListaDeConteudo, type Entrada } from './ListaDeConteudo'

const entrada = (nome: string, origem: OrigemDoConteudo, fonte = ''): Entrada<string> => ({
  chave: nome, nome, origem, fonte, resumo: 'Equipamento', valor: nome,
})
const TOCHA = entrada('Tocha', 'SRD', 'SRD 5.1')
const LANTERNA = entrada('Lanterna do Faroleiro', 'MEU', 'Caderno')
const SINO = entrada('Sino Rachado', 'CAMPANHA')

function Tela({ entradas, aoCriar, porVez }: { entradas: Entrada<string>[]; aoCriar?: (n: string) => void; porVez?: number }) {
  const [busca, setBusca] = useState('')
  const [aberta, setAberta] = useState<string | null>(null)
  return (
    <ListaDeConteudo
      singular="item" entradas={entradas} busca={busca} aoBuscar={setBusca} aberta={aberta} aoAbrir={setAberta}
      aoCriar={aoCriar} porVez={porVez} detalhe={(v) => <p>Detalhe de {v}</p>}
    />
  )
}

describe('lista de conteúdo', () => {
  it('mostra SRD e próprio juntos, cada um com a etiqueta', () => {
    render(<Tela entradas={[TOCHA, LANTERNA, SINO]} />)

    expect(screen.getByRole('button', { name: /Tocha.*SRD 5\.1/ })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /Lanterna.*Meu/ })).toBeInTheDocument()
    expect(screen.getByRole('button', { name: /Sino.*Da campanha/ })).toBeInTheDocument()
  })

  it('filtra pela origem, e o filtro só aparece quando há o que separar', async () => {
    const { rerender } = render(<Tela entradas={[TOCHA, LANTERNA]} />)
    await userEvent.selectOptions(screen.getByLabelText('De onde'), 'Só os meus')
    expect(screen.queryByRole('button', { name: /Tocha/ })).not.toBeInTheDocument()

    rerender(<Tela entradas={[TOCHA]} />)
    expect(screen.queryByLabelText('De onde')).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: /Tocha/ })).toBeInTheDocument()
  })

  it('sem resultado, oferece criar o que foi digitado', async () => {
    const aoCriar = vi.fn()
    render(<Tela entradas={[TOCHA]} aoCriar={aoCriar} />)

    await userEvent.type(screen.getByLabelText('Buscar'), 'Concha Azul ')
    await userEvent.click(screen.getByRole('button', { name: 'Criar "Concha Azul"' }))

    expect(aoCriar).toHaveBeenCalledWith('Concha Azul')
  })

  it('sem "criar", só avisa que não achou', async () => {
    render(<Tela entradas={[TOCHA]} />)
    await userEvent.type(screen.getByLabelText('Buscar'), 'xyz')
    expect(screen.getByRole('status')).toHaveTextContent('Nada com "xyz".')
    expect(screen.queryByRole('button', { name: /Criar/ })).not.toBeInTheDocument()
  })

  it('abre o detalhe embaixo da linha e mostra o resto aos poucos', async () => {
    render(<Tela entradas={[TOCHA, LANTERNA, SINO]} porVez={2} />)
    await userEvent.click(screen.getByRole('button', { name: /Tocha/ }))
    expect(screen.getByText('Detalhe de Tocha')).toBeInTheDocument()

    expect(screen.queryByRole('button', { name: /Sino/ })).not.toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Mostrar mais (1)' }))
    expect(screen.getByRole('button', { name: /Sino/ })).toBeInTheDocument()
  })
})
