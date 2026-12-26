import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { Conteudo, DadosDeTalento, Ficha, Nivel, OpcaoDeNivel, Personagem, SubidaDeNivel } from '../../api/tipos'
import { apiFalsa, quando } from '../../testes/apiFalsa'
import { ATRIBUTOS } from '../../util/formato'
import { NivelDoPersonagem } from './NivelDoPersonagem'

const PERSONAGEM = {
  id: 5, nome: 'Thorin', sistema: 'DND_5E', nivel: 3, classe: { codigo: 'guerreiro', nome: 'Guerreiro' }, nomeDasClasses: 'Guerreiro',
  classes: [{ codigo: 'guerreiro', nome: 'Guerreiro', nivel: 3 }],
} as Personagem
const VALORES = Object.fromEntries(ATRIBUTOS.map((a) => [a.codigo, { valor: 14, modificador: 2, teste: 2 }])) as Ficha['atributos']
const opcao = (codigo: string, nome: string, resto: Partial<OpcaoDeNivel>): OpcaoDeNivel => ({
  codigo, nome, dadoDeVida: 8, nivelNaClasse: 1, nova: true, daAumentoDeAtributo: false, ganhos: [], periciasAEscolher: 0, opcoesDePericia: [],
  motivos: [], ...resto,
})
const NIVEL: Nivel = {
  nivel: 3, avanco: 'MARCOS', xp: 0, xpDoProximo: 2700, podeSubir: true, podeDesfazer: true,
  opcoes: [
    opcao('guerreiro', 'Guerreiro', { dadoDeVida: 10, nivelNaClasse: 4, nova: false, daAumentoDeAtributo: true }),
    opcao('ladino', 'Ladino', { ganhos: ['Ataque Furtivo (1d6)'], periciasAEscolher: 1, opcoesDePericia: [{ codigo: 'FURTIVIDADE', nome: 'Furtividade' }] }),
    opcao('mago', 'Mago', { motivos: ['Mago pede INT 13'] }),
  ],
}
const SUBIDA: SubidaDeNivel = {
  personagem: PERSONAGEM, nivel: 4, pvDoDado: 6, pvGanhos: 8, pvMaximoAntes: 30, pvMaximoDepois: 38, bonusDeProficiencia: 2,
  proficienciaSubiu: false, ganhos: [],
}
const AGARRADOR: Conteudo<DadosDeTalento> = {
  id: 1, tipo: 'TALENTO', codigo: 'agarrador', nome: 'Agarrador', origem: 'SRD', fonte: 'SRD 5.1', efeitos: [],
  dados: { descricao: 'Você se vira agarrado.', minimos: { FORCA: 13 }, conjura: false, usos: null, ativavel: false, preRequisitos: 'FOR 13' },
}

const aoMudar = vi.fn()
async function abrir(nivel: Nivel, ...rotas: Parameters<typeof apiFalsa>) {
  const chamadas = apiFalsa(...rotas, quando('GET', '/personagens/5/nivel', { corpo: nivel }))
  render(
    <NivelDoPersonagem personagem={PERSONAGEM} atributos={VALORES} proximoNivel={{ nivel: 4, daAumentoDeAtributo: true, ganhos: [] }} aoMudar={aoMudar} />,
  )
  return { chamadas, subir: await screen.findByRole('button', { name: 'Subir para o nível 4' }) }
}
const enviado = (chamadas: ReturnType<typeof apiFalsa>, trecho: string) =>
  chamadas.find((c) => c.metodo !== 'GET' && c.url.includes(trecho))?.corpo

beforeEach(() => {
  aoMudar.mockReset()
  // O jsdom ainda não sabe abrir dialog
  HTMLDialogElement.prototype.showModal = function () { this.open = true }
  HTMLDialogElement.prototype.close = function () { this.open = false; this.dispatchEvent(new Event('close')) }
})
afterEach(() => vi.unstubAllGlobals())

describe('subir de nível', () => {
  it('entra em outra classe com a perícia que ela pede, e a proibida diz por quê', async () => {
    const { chamadas, subir } = await abrir(NIVEL, quando('POST', '/subir-de-nivel', { corpo: SUBIDA }))
    await userEvent.click(subir)
    const dialogo = within(screen.getByRole('dialog', { name: 'Subir para o nível 4' }))
    expect(dialogo.getByRole('option', { name: 'Mago (Mago pede INT 13)' })).toBeDisabled()

    await userEvent.selectOptions(dialogo.getByLabelText('Classe'), 'ladino')
    expect(dialogo.getByText('A classe dá: Ataque Furtivo (1d6).')).toBeInTheDocument()
    const confirmar = dialogo.getByRole('button', { name: 'Subir para o nível 4' })
    expect(confirmar).toBeDisabled()
    await userEvent.selectOptions(dialogo.getByLabelText('Perícia de Ladino'), 'FURTIVIDADE')
    await userEvent.click(confirmar)
    expect(enviado(chamadas, '/subir-de-nivel')).toEqual({ metodoDePv: 'MEDIA', classe: 'ladino', pericias: ['FURTIVIDADE'] })
    await userEvent.click(await screen.findByRole('button', { name: 'Voltar para a ficha' }))
    expect(aoMudar).toHaveBeenCalled()
  })

  it('escolhe um talento no lugar do aumento', async () => {
    const { chamadas, subir } = await abrir(
      NIVEL, quando('GET', '/conteudos?tipo=TALENTO', { corpo: [AGARRADOR] }), quando('POST', '/subir-de-nivel', { corpo: SUBIDA }),
    )
    await userEvent.click(subir)
    const dialogo = within(screen.getByRole('dialog', { name: 'Subir para o nível 4' }))
    await userEvent.click(dialogo.getByRole('radio', { name: 'Um talento' }))
    await userEvent.click(await dialogo.findByRole('button', { name: /^Agarrador/ }))
    await userEvent.click(dialogo.getByRole('button', { name: 'Escolher Agarrador' }))
    await userEvent.click(dialogo.getByRole('button', { name: 'Subir para o nível 4' }))
    expect(enviado(chamadas, '/subir-de-nivel')).toEqual({ metodoDePv: 'MEDIA', classe: 'guerreiro', talento: 'agarrador', pericias: [] })
  })

  it('criar um talento já escolhe ele', async () => {
    const meu = { ...AGARRADOR, id: 9, codigo: 'proprio-mira', nome: 'Mira Firme', origem: 'MEU' as const }
    const { chamadas, subir } = await abrir(
      NIVEL, quando('GET', '/conteudos?tipo=TALENTO', { corpo: [AGARRADOR] }), quando('POST', '/conteudos?tipo=TALENTO', { corpo: meu }),
    )
    await userEvent.click(subir)
    await userEvent.click(screen.getByRole('radio', { name: 'Um talento' }))
    await userEvent.type(await screen.findByLabelText('Buscar'), 'Mira Firme')
    await userEvent.click(screen.getByRole('button', { name: 'Criar "Mira Firme"' }))
    await userEvent.click(screen.getByRole('button', { name: 'Salvar talento' }))
    expect(await screen.findByText('Mira Firme', { selector: 'strong' })).toBeInTheDocument()
    expect(enviado(chamadas, '/conteudos')).toMatchObject({ nome: 'Mira Firme', dados: { conjura: false } })
  })
})

describe('experiência', () => {
  it('por XP mostra quanto falta e só deixa subir quando junta', async () => {
    const porXp: Nivel = { ...NIVEL, avanco: 'XP', xp: 2600, podeSubir: false }
    const { chamadas, subir } = await abrir(porXp, quando('POST', '/xp', { corpo: { ...porXp, xp: 2700, podeSubir: true } }))
    expect(subir).toBeDisabled()
    await userEvent.click(screen.getByRole('button', { name: '2.600 de 2.700 XP' }))
    await userEvent.type(screen.getByRole('spinbutton'), '100')
    await userEvent.click(screen.getByRole('button', { name: 'Somar XP' }))
    expect(enviado(chamadas, '/xp')).toEqual({ quantidade: 100 })
    expect(await screen.findByRole('button', { name: '2.700 de 2.700 XP' })).toBeInTheDocument()
    expect(subir).toBeEnabled()
  })

  it('desfazer pergunta antes', async () => {
    const confirmar = vi.fn().mockReturnValueOnce(false).mockReturnValueOnce(true)
    vi.stubGlobal('confirm', confirmar)
    const { chamadas } = await abrir(NIVEL, quando('POST', '/desfazer-nivel', { corpo: { ...NIVEL, nivel: 2 } }))
    await userEvent.click(screen.getByRole('button', { name: 'XP e nível' }))
    await userEvent.click(screen.getByRole('button', { name: 'Desfazer o nível 3' }))
    expect(chamadas.some((c) => c.url.includes('/desfazer-nivel'))).toBe(false)
    await userEvent.click(screen.getByRole('button', { name: 'Desfazer o nível 3' }))
    await vi.waitFor(() => expect(aoMudar).toHaveBeenCalled())
  })
})
