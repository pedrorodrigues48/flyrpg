import { describe, expect, it } from 'vitest'
import type { DadosDeMagia } from '../../api/tipos'
import { pedidoDe, rascunhoDe, rascunhoNovo } from './campos'
import { camposDaMagia } from './magias'

const CAMPOS = camposDaMagia('mago')

describe('campos da magia', () => {
  it('uma magia sem dados nem salvaguarda não manda pedaços vazios', () => {
    const { dados } = pedidoDe(CAMPOS, rascunhoNovo(CAMPOS, 'Luz'))
    expect(dados).toMatchObject({ circulo: 1, classes: ['mago'], ritual: false })
    for (const chave of ['rolagens', 'salvaguarda', 'area', 'projeteis', 'ataque']) expect(dados).not.toHaveProperty(chave)
  })

  it('duplicar e salvar não perde nada, nem a segunda rolagem', () => {
    const dados: DadosDeMagia = {
      circulo: 5, escola: 'EVOCACAO', concentracao: false, ritual: false, classes: ['clerigo'], tempo: '1 ação', alcance: '18 m',
      duracao: 'Instantânea', componentes: 'V, S, M', material: 'Enxofre.', descricao: 'Uma coluna.', emCirculosMaiores: 'Mais 1d6.',
      ataque: 'A_DISTANCIA', salvaguarda: { atributo: 'DESTREZA', aoPassar: 'NADA' }, area: { forma: 'CILINDRO', tamanho: 10 }, rolaDepois: true,
      rolagens: [
        { oQue: 'DANO', dados: '4d6', aMais: '1d6', aCada: 2, somaAtributo: false, tipo: 'FOGO' },
        { oQue: 'DANO', dados: '4d6', aMais: '1d8', aCada: 1, somaAtributo: true, tipo: 'RADIANTE' },
      ],
      projeteis: { base: 3, aMais: 1 },
    }
    expect(pedidoDe(CAMPOS, rascunhoDe(CAMPOS, { nome: 'Coluna', fonte: '', dados }, null)).dados).toEqual(dados)
  })
})
