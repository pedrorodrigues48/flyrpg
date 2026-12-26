import { readFileSync } from 'node:fs'
import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, describe, expect, it, vi } from 'vitest'
import type { CatalogoDoOp, Ritual } from '../../../api/op'
import type { TipoDoOp } from '../../../api/tipos'
import { pedidoDe, rascunhoDe } from '../../../componentes/conteudo/campos'
import { apiFalsa, quando } from '../../../testes/apiFalsa'
import { camposDoOp } from './camposDoOp'
import { CompendioDoOp } from './CompendioDoOp'
import { paraCopiar } from './copia'

const opcoes = (...codigos: string[]) => codigos.map((codigo) => ({ codigo, nome: codigo[0] + codigo.slice(1).toLowerCase() }))
const VELA: Ritual = {
  codigo: 'proprio-ritual-vela', nome: 'Vela Teimosa', elemento: 'MEDO', circulo: 1, execucao: 'Padrão', alcance: 'Curto', alvo: null, duracao: 'Cena',
  resistencia: null, dano: null, discente: 2, verdadeiro: null, descricao: 'A chama não apaga.',
}
const SOPRO: Ritual = { ...VELA, codigo: 'sopro', nome: 'Sopro', elemento: 'ENERGIA', discente: null }
const CATALOGO = {
  classes: opcoes('COMBATENTE', 'ESPECIALISTA', 'OCULTISTA'), pericias: opcoes('INICIATIVA', 'LUTA', 'PERCEPCAO', 'FORTITUDE', 'REFLEXOS', 'VONTADE'),
  condicoes: [], patentes: [], proficiencias: opcoes('ARMAS_SIMPLES'), efeitos: opcoes('PV', 'DEFESA', 'CARGA', 'PERICIA'), origens: [], poderes: [], trilhas: [],
  rituais: [VELA, SOPRO], armas: [], itens: [], ameacas: [], danos: opcoes('Corte', 'Perfuração', 'Balístico', 'Morte', 'CORTE', 'Sangue', 'Fogo', 'Impacto'),
  tamanhos: opcoes('MEDIO'), proprios: [{ codigo: VELA.codigo, id: 7, nome: VELA.nome, origem: 'MEU', fonte: 'Caderno, p. 3' }],
} as unknown as CatalogoDoOp

afterEach(() => vi.unstubAllGlobals())

async function abrir(...rotas: Parameters<typeof apiFalsa>) {
  const chamadas = apiFalsa(...rotas, quando('GET', '/op/catalogo', { corpo: CATALOGO }))
  render(<CompendioDoOp />)
  await userEvent.click(screen.getByRole('button', { name: 'Compêndio' }))
  await screen.findByRole('button', { name: /Vela Teimosa/ })
  return chamadas
}

describe('conteúdo próprio do OP', () => {
  it('só o que é meu dá para editar; o pronto dá para duplicar', async () => {
    await abrir()
    expect(screen.getByRole('button', { name: /Vela Teimosa/ })).toHaveTextContent('Meu')
    expect(screen.getByRole('button', { name: /Sopro/ })).not.toHaveTextContent('·')
    await userEvent.click(screen.getByRole('button', { name: /Vela Teimosa/ }))
    expect(screen.getByText('Fonte: Caderno, p. 3')).toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Editar' })).toBeInTheDocument()
    await userEvent.click(screen.getByRole('button', { name: /Sopro/ }))
    expect(screen.queryByRole('button', { name: 'Editar' })).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Duplicar' })).toBeInTheDocument()
  })

  it('edita no lugar, manda só o que foi preenchido e busca o catálogo de novo', async () => {
    const chamadas = await abrir(quando('PUT', '/conteudos/7', { corpo: { id: 7, codigo: VELA.codigo, nome: 'Vela Mansa' } }))
    await userEvent.click(screen.getByRole('button', { name: /Vela Teimosa/ }))
    await userEvent.click(screen.getByRole('button', { name: 'Editar' }))
    const nome = screen.getByLabelText('Nome')
    await userEvent.clear(nome)
    await userEvent.type(nome, 'Vela Mansa')
    await userEvent.click(screen.getByRole('button', { name: 'Salvar ritual' }))
    await screen.findByLabelText('Buscar')
    expect(chamadas.find((c) => c.metodo === 'PUT')?.corpo).toEqual({
      nome: 'Vela Mansa', fonte: 'Caderno, p. 3', efeitos: [],
      dados: { elemento: 'MEDO', circulo: 1, execucao: 'Padrão', alcance: 'Curto', duracao: 'Cena', descricao: 'A chama não apaga.', discente: 2 },
    })
    expect(chamadas.filter((c) => c.url.endsWith('/op/catalogo')).length).toBeGreaterThan(1)
  })

  it('monta uma ameaça com ataque e resistência', async () => {
    const chamadas = await abrir(quando('POST', '/conteudos', { status: 201, corpo: { id: 8, codigo: 'proprio-ameaca-vulto', nome: 'Vulto' } }))
    await userEvent.click(screen.getByRole('tab', { name: 'Ameaças' }))
    await userEvent.click(await screen.findByRole('button', { name: 'Criar ameaça' }))
    await userEvent.type(screen.getByLabelText('Nome'), 'Vulto')
    await userEvent.click(screen.getByRole('button', { name: 'Somar ação ou habilidade' }))
    await userEvent.type(screen.getByLabelText('Nome da ação'), 'Garra')
    await userEvent.selectOptions(screen.getByLabelText('É um ataque?'), 'Sim')
    await userEvent.type(screen.getByLabelText('Dano (opcional)'), '1d8')
    await userEvent.click(screen.getByText('Mais opções'))
    await userEvent.click(screen.getByRole('button', { name: 'Somar uma resistência' }))
    await userEvent.selectOptions(within(screen.getByRole('group', { name: 'Resistências' })).getByLabelText('Como'), 'É imune')
    await userEvent.click(screen.getByRole('button', { name: 'Salvar ameaça' }))
    await screen.findByLabelText('Buscar')
    const envio = chamadas.find((c) => c.metodo === 'POST')
    expect(envio?.url).toContain('tipo=AMEACA')
    expect((envio?.corpo as { dados: object }).dados).toMatchObject({
      pv: 10, defesa: 10, atributos: { agilidade: 1, vigor: 1 }, defesas: [{ classe: 'IMUNE', danos: ['CORTE'], valor: 0 }],
      acoes: [{ nome: 'Garra', dano: '1d8', ataque: { dados: 1, bonus: 0, margem: 20, multiplicador: 2 } }],
    })
  })

  it('a cópia deixa para trás o efeito que só uma habilidade pronta tem', () => {
    const copia = paraCopiar({ nome: 'X', efeitos: [{ tipo: 'PV', valor: 1 }, { tipo: 'SANIDADE_PELA_METADE', valor: 1 }] }, CATALOGO)
    expect(copia).toEqual({ nome: 'X', efeitos: [{ tipo: 'PV', valor: 1 }] })
  })
})

/** O modelo que a API entrega vai para o formulário e volta igual: nada se perde ao editar. */
describe.each(['ORIGEM', 'PODER', 'TRILHA', 'RITUAL', 'ARMA', 'EQUIPAMENTO', 'AMEACA'] as TipoDoOp[])('formulário de %s', (tipo) => {
  it('abre e salva sem mudar nada', () => {
    const modelo = JSON.parse(readFileSync(`../src/main/resources/modelos/${tipo.toLowerCase()}.json`, 'utf8')) as {
      conteudos: { nome: string; fonte?: string; dados: Record<string, unknown> }[]
    }
    const campos = camposDoOp(tipo, { ...CATALOGO, tamanhos: opcoes('MEDIO', 'GRANDE'), proficiencias: opcoes('ARMAS_SIMPLES', 'ARMAS_TATICAS', 'ARMAS_PESADAS') })
    for (const { nome, fonte = '', dados } of modelo.conteudos) {
      expect(semVazios(pedidoDe(campos, rascunhoDe(campos, { nome, fonte, dados }, 1)).dados)).toEqual(semVazios(dados))
    }
  })
})

/** Um campo vazio some do pedido, e a API lê o que falta como null, falso ou lista vazia. */
function semVazios(valor: unknown): unknown {
  if (Array.isArray(valor)) return valor.map(semVazios)
  if (valor === null || typeof valor !== 'object') return valor
  return Object.fromEntries(
    Object.entries(valor).filter(([, v]) => v !== null && v !== false && !(Array.isArray(v) && v.length === 0)).map(([k, v]) => [k, semVazios(v)]),
  )
}
