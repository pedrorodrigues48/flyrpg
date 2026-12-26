import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { ConteudoDaMesa } from './ConteudoDaMesa'

const talento = (id: number, nome: string, situacao: string, dono: string, origem: string) => ({
  situacao, dono, mudancas: [] as { campo: string; antes: string; depois: string }[],
  conteudo: {
    id, tipo: 'TALENTO', codigo: `t${id}`, nome, origem, fonte: '', efeitos: [],
    dados: { descricao: `Texto de ${nome}.`, minimos: {}, conjura: false, usos: null, ativavel: false, danoExtra: null, preRequisitos: '' },
  },
})
const CAMPANHA = quando('GET', '/campanhas/3', { corpo: { id: 3, nome: 'A Mina', descricao: '', sistema: 'DND_5E', meuPapel: 'MESTRE', membros: [] } })
const PEDIDO = talento(8, 'Vigia', 'PENDENTE', 'Pedro', 'CAMPANHA')
const MEU = talento(9, 'Mergulho', 'APROVADO', 'Ana', 'MEU')

function abrir() {
  render(
    <MemoryRouter initialEntries={['/campanhas/3/conteudo']}>
      <Routes>
        <Route path="/campanhas/:id/conteudo" element={<ConteudoDaMesa />} />
      </Routes>
    </MemoryRouter>,
  )
}

afterEach(() => vi.unstubAllGlobals())

describe('conteúdo da campanha', () => {
  it('o mestre lê o pedido inteiro e aprova', async () => {
    const chamadas = apiFalsa(
      CAMPANHA, quando('GET', '/campanhas/3/conteudos', { corpo: [PEDIDO, MEU] }),
      quando('PUT', '/campanhas/3/conteudos/8', { corpo: [{ ...PEDIDO, situacao: 'APROVADO' }, MEU] }),
    )
    abrir()
    const pedidos = await screen.findByRole('region', { name: 'Esperando você' })
    expect(within(pedidos).getByText('Talento · de Pedro')).toBeInTheDocument()
    await userEvent.click(within(pedidos).getByRole('button', { name: 'Ler Vigia' }))
    expect(within(pedidos).getByText('Texto de Vigia.')).toBeInTheDocument()

    await userEvent.click(within(pedidos).getByRole('button', { name: 'Aprovar Vigia' }))

    const naMesa = screen.getByRole('region', { name: 'Na mesa' })
    expect(await within(naMesa).findByRole('button', { name: 'Tirar Vigia' })).toBeInTheDocument()
    expect(within(naMesa).getByText('Talento · seu')).toBeInTheDocument()
    expect(within(pedidos).getByText(/Nenhum pedido/)).toBeInTheDocument()
    expect(chamadas.filter((c) => c.metodo === 'PUT')).toHaveLength(1)
  })

  it('mostra o que mudou depois da aprovação, e manter tira o aviso', async () => {
    const editado = { ...PEDIDO, situacao: 'APROVADO', mudancas: [{ campo: 'Efeitos › CA › Valor', antes: '1', depois: '5' }] }
    apiFalsa(
      CAMPANHA, quando('GET', '/campanhas/3/conteudos', { corpo: [editado, MEU] }),
      quando('PUT', '/campanhas/3/conteudos/8', { corpo: [{ ...editado, mudancas: [] }, MEU] }),
    )
    abrir()

    const editados = await screen.findByRole('region', { name: 'Editado depois da aprovação' })
    expect(within(editados).getByText('Efeitos › CA › Valor')).toBeInTheDocument()
    expect(within(editados).getByText('1').tagName).toBe('DEL')
    expect(within(editados).getByText('5').tagName).toBe('INS')
    await userEvent.click(within(editados).getByRole('button', { name: 'Manter Vigia' }))

    expect(await within(screen.getByRole('region', { name: 'Na mesa' })).findByText('Vigia')).toBeInTheDocument()
    expect(screen.queryByRole('region', { name: 'Editado depois da aprovação' })).not.toBeInTheDocument()
  })

  it('recusar tira da lista, e tirar da mesa pergunta antes', async () => {
    const chamadas = apiFalsa(
      CAMPANHA, quando('GET', '/campanhas/3/conteudos', { corpo: [PEDIDO, MEU] }),
      quando('DELETE', '/campanhas/3/conteudos/8', { corpo: [MEU] }),
    )
    const perguntar = vi.fn(() => false)
    vi.stubGlobal('confirm', perguntar)
    abrir()

    await userEvent.click(await screen.findByRole('button', { name: 'Recusar Vigia' }))
    expect(await screen.findByText(/Nenhum pedido/)).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Tirar Mergulho' }))

    expect(perguntar).toHaveBeenCalledOnce()
    expect(chamadas.filter((c) => c.metodo === 'DELETE')).toHaveLength(1)
  })
})
