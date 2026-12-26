import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { CampanhaDoConteudo } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { DetalheDoTalento } from './DetalheDoTalento'
import { ListaComCriar } from './ListaComCriar'
import { CAMPOS_DO_TALENTO, entradaDeTalento } from './talentos'

const talento = (id: number, nome: string, origem: string) => ({
  id, tipo: 'TALENTO', codigo: `t${id}`, nome, origem, fonte: '', efeitos: [],
  dados: { descricao: 'Texto.', minimos: {}, conjura: false, usos: null, ativavel: false, danoExtra: null, preRequisitos: '' },
})
const TALENTOS = quando('GET', '/conteudos?tipo=TALENTO', {
  corpo: [talento(1, 'Agarrador', 'SRD'), talento(2, 'Pés de Convés', 'MEU'), talento(3, 'Da Bia', 'CAMPANHA')],
})
const MINA: CampanhaDoConteudo = { campanhaId: 5, campanha: 'A Mina', souMestre: false, situacao: null }
const FORTE: CampanhaDoConteudo = { campanhaId: 6, campanha: 'O Forte', souMestre: true, situacao: null }

function abrir() {
  render(
    <ListaComCriar
      tipo="TALENTO" singular="talento" campos={CAMPOS_DO_TALENTO} entrada={entradaDeTalento} detalhe={(t) => <DetalheDoTalento talento={t} />}
    />,
  )
}
const linha = (nome: RegExp) => screen.findByRole('button', { name: nome })
const arquivo = (texto: string) => new File([texto], 'talentos.json', { type: 'application/json' })

afterEach(() => vi.unstubAllGlobals())

describe('liberar para a campanha', () => {
  it('só o que é meu dá para liberar, exportar e apagar', async () => {
    apiFalsa(TALENTOS)
    abrir()

    for (const [nome, meu] of [[/^Agarrador/, false], [/^Da Bia/, false], [/^Pés de Convés/, true]] as const) {
      await userEvent.click(await linha(nome))
      expect(screen.getByRole('button', { name: 'Duplicar' })).toBeInTheDocument()
      for (const acao of ['Liberar para a campanha', 'Exportar', 'Editar', 'Apagar']) {
        expect(screen.queryAllByRole('button', { name: acao })).toHaveLength(meu ? 1 : 0)
      }
    }
  })

  it('o jogador pede e depois pode desistir; na mesa dele, o mestre libera na hora', async () => {
    const chamadas = apiFalsa(
      TALENTOS,
      quando('GET', '/conteudos/2/campanhas', { corpo: [MINA, FORTE] }),
      quando('PUT', '/conteudos/2/campanhas/5', { corpo: [{ ...MINA, situacao: 'PENDENTE' }, FORTE] }),
      quando('PUT', '/conteudos/2/campanhas/6', { corpo: [{ ...MINA, situacao: 'PENDENTE' }, { ...FORTE, situacao: 'APROVADO' }] }),
      quando('DELETE', '/conteudos/2/campanhas/5', { corpo: [MINA, FORTE] }),
    )
    abrir()
    await userEvent.click(await linha(/^Pés de Convés/))
    await userEvent.click(screen.getByRole('button', { name: 'Liberar para a campanha' }))

    await userEvent.click(await screen.findByRole('button', { name: 'Pedir: A Mina' }))
    expect(await screen.findByText('Esperando o mestre aprovar')).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Liberar: O Forte' }))
    expect(await screen.findByRole('button', { name: 'Tirar: O Forte' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: 'Desistir: A Mina' }))
    expect(await screen.findByRole('button', { name: 'Pedir: A Mina' })).toBeInTheDocument()

    expect(chamadas.filter((c) => c.metodo !== 'GET').map((c) => c.metodo)).toEqual(['PUT', 'PUT', 'DELETE'])
  })

  it('sem campanha, diz o que fazer', async () => {
    apiFalsa(TALENTOS, quando('GET', '/conteudos/2/campanhas', { corpo: [] }))
    abrir()
    await userEvent.click(await linha(/^Pés de Convés/))
    await userEvent.click(screen.getByRole('button', { name: 'Liberar para a campanha' }))

    expect(await screen.findByText(/ainda não está em nenhuma campanha/)).toBeInTheDocument()
  })
})

describe('importar e exportar', () => {
  it('manda o arquivo como está, conta o que entrou e carrega a lista de novo', async () => {
    const enviado: string[] = []
    const chamadas = apiFalsa(TALENTOS, (url, init) => {
      if (init.method !== 'POST' || !url.endsWith('/conteudos/importacao?tipo=TALENTO')) return undefined
      enviado.push(String(init.body))
      return { status: 201, corpo: { criados: [{ id: 9, nome: 'Vigia' }, { id: 10, nome: 'Mergulho' }], jaTinha: ['Pés de Convés'] } }
    })
    abrir()
    await linha(/^Agarrador/)

    await userEvent.upload(screen.getByLabelText('Arquivo de talento para importar'), arquivo('{ "conteudos": [] }'))

    expect(await screen.findByText(/Entraram 2: Vigia, Mergulho\. Já estava na sua lista e ficou como era: Pés de Convés\./)).toBeInTheDocument()
    expect(enviado).toEqual(['{ "conteudos": [] }'])
    await vi.waitFor(() => expect(chamadas.filter((c) => c.url.endsWith('/conteudos?tipo=TALENTO'))).toHaveLength(2))
  })

  it('com erro no arquivo, mostra cada um e avisa que nada entrou', async () => {
    apiFalsa(TALENTOS, quando('POST', '/conteudos/importacao?tipo=TALENTO', {
      status: 422, corpo: { title: 'Regra quebrada', erros: ['1º (Vigia): Dê um nome', '2º: O campo "x" não existe'] },
    }))
    abrir()
    await linha(/^Agarrador/)

    await userEvent.upload(screen.getByLabelText('Arquivo de talento para importar'), arquivo('[]'))

    const alerta = await screen.findByRole('alert')
    expect(within(alerta).getAllByRole('listitem').map((l) => l.textContent)).toEqual(['1º (Vigia): Dê um nome', '2º: O campo "x" não existe'])
    expect(screen.getByText(/Nada entrou/)).toBeInTheDocument()
  })

  it('baixa o modelo com o nome certo, e sem nada meu não baixa arquivo vazio', async () => {
    const baixados: string[] = []
    vi.stubGlobal('URL', Object.assign(URL, { createObjectURL: () => 'blob:x', revokeObjectURL: () => undefined }))
    const clicar = vi.spyOn(HTMLAnchorElement.prototype, 'click').mockImplementation(function (this: HTMLAnchorElement) {
      baixados.push(this.download)
    })
    const vazio = { formato: 'flyrpg-conteudo', versao: 1, conteudos: [] }
    apiFalsa(
      TALENTOS, quando('GET', '/conteudos/modelo?tipo=TALENTO', { corpo: vazio }),
      quando('GET', '/conteudos/exportacao?tipo=TALENTO', { corpo: vazio }),
      quando('GET', '/conteudos/2/exportacao', { corpo: vazio }),
    )
    abrir()
    await userEvent.click(await linha(/^Pés de Convés/))
    await userEvent.click(screen.getByRole('button', { name: 'Exportar' }))
    await userEvent.click(screen.getByText('Importar e exportar'))
    await userEvent.click(screen.getByRole('button', { name: 'Baixar modelo' }))
    await vi.waitFor(() => expect(baixados).toEqual(['pes-de-conves.json', 'modelo-talento.json']))

    await userEvent.click(screen.getByRole('button', { name: 'Exportar os meus' }))
    expect(await screen.findByText('Você ainda não criou nada nesta lista.')).toBeInTheDocument()
    expect(baixados).toHaveLength(2)
    clicar.mockRestore()
  })
})
