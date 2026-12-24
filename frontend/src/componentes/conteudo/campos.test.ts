import { describe, expect, it } from 'vitest'
import { camposDoItem, pedidoDe, rascunhoDe, rascunhoNovo } from './campos'
import { camposDaMagia } from './magias'
import { CAMPOS_DO_MONSTRO } from './monstros'

const ITEM = camposDoItem('KG')

describe('campos do conteúdo', () => {
  it('um item sem preço não manda o preço pela metade', () => {
    const pedido = pedidoDe(ITEM, rascunhoNovo(ITEM, 'Pedra lisa'))

    expect(pedido).toEqual({ nome: 'Pedra lisa', fonte: '', dados: { categoria: 'PROPRIO', pesoEmQuilos: 0 }, efeitos: [] })
  })

  it('os campos de um grupo vão juntos, como número', () => {
    const rascunho = rascunhoNovo(ITEM, 'Pedra lisa')
    rascunho.valores['preco.quantidade'] = '3'

    expect(pedidoDe(ITEM, rascunho).dados).toEqual({ categoria: 'PROPRIO', pesoEmQuilos: 0, preco: { quantidade: 3, moeda: 'PO' } })
  })

  it('duplicar um item mágico não perde nada do que ele faz', () => {
    const magico = { tipo: 'ARMA', raridade: 'INCOMUM', sintonia: { quem: 'por um mago', classes: ['mago'], raca: null }, bases: ['adaga'], variantes: [] }
    const efeitos = [{ tipo: 'CA' as const, alvo: null, valor: 1 }]
    const original = { nome: 'Arma', fonte: '', dados: { categoria: 'EQUIPAMENTO', pesoEmQuilos: 0, descricao: 'Brilha.', magico }, efeitos }
    const copia = pedidoDe(ITEM, rascunhoDe(ITEM, original, null))

    expect(copia.dados).toEqual({
      categoria: 'PROPRIO', pesoEmQuilos: 0, descricao: 'Brilha.',
      magico: { tipo: 'ARMA', raridade: 'INCOMUM', sintonia: { classes: ['mago'] }, bases: ['adaga'] },
    })
    expect(copia.efeitos).toEqual(efeitos)
  })

  it('uma armadura pede a CA; um escudo, não', () => {
    const rascunho = rascunhoNovo(ITEM, 'Casco')
    rascunho.valores.categoria = 'ARMADURA'
    expect(pedidoDe(ITEM, rascunho).dados.armadura).toEqual({ tipo: 'LEVE', caBase: 12, forcaMinima: 0, desvantagemEmFurtividade: false })
    rascunho.valores['armadura.tipo'] = 'ESCUDO'
    expect(pedidoDe(ITEM, rascunho).dados.armadura).toEqual({ tipo: 'ESCUDO' })
  })

  it('em libras, o peso vai em libras', () => {
    const campos = camposDoItem('LB')
    expect(pedidoDe(campos, rascunhoNovo(campos, 'Pedra')).dados).toEqual({ categoria: 'PROPRIO', pesoEmLibras: 0 })
  })

  it('duplicar copia os números e solta o id e a fonte; editar mantém os dois', () => {
    const lanterna = { nome: 'Lanterna', fonte: 'Caderno, p. 3', dados: { pesoEmQuilos: 1.5, preco: null } }

    expect(rascunhoDe(ITEM, lanterna, null, 'Lanterna (cópia)')).toMatchObject({
      id: null, valores: { nome: 'Lanterna (cópia)', fonte: '', pesoEmQuilos: '1.5', 'preco.quantidade': '', 'preco.moeda': 'PO' },
    })
    expect(rascunhoDe(ITEM, lanterna, 7)).toMatchObject({ id: 7, valores: { nome: 'Lanterna', fonte: 'Caderno, p. 3' } })
  })

  it('um monstro em branco já sai completo', () => {
    expect(pedidoDe(CAMPOS_DO_MONSTRO, rascunhoNovo(CAMPOS_DO_MONSTRO, 'Sapo')).dados).toMatchObject({
      tamanho: 'Médio', nd: '1/4', pv: 10, atributos: { forca: 10, destreza: 10, carisma: 10 },
    })
  })

  it('distância aparece em metros e é guardada em pés', () => {
    const magia = camposDaMagia()
    const bola = { nome: 'Bola', fonte: '', dados: { area: { forma: 'ESFERA', tamanho: 20 } } }
    const rascunho = rascunhoDe(magia, bola, 3)
    expect(rascunho.valores['area.tamanho']).toBe('6')
    rascunho.valores['area.tamanho'] = '7.5'
    expect(pedidoDe(magia, rascunho).dados).toMatchObject({ area: { forma: 'ESFERA', tamanho: 25 } })

    const sapo = pedidoDe(CAMPOS_DO_MONSTRO, rascunhoNovo(CAMPOS_DO_MONSTRO, 'Sapo'))
    expect(sapo.dados.deslocamento).toBe(30)
  })

  it('abrir e salvar sem mexer não muda nenhuma distância', () => {
    const arma = rascunhoNovo(ITEM, 'Dardo')
    Object.assign(arma.valores, { categoria: 'ARMA', 'arma.aDistancia': 'true' })
    for (let pes = 1; pes <= 5000; pes++) {
      const dados = { categoria: 'ARMA', arma: { aDistancia: true, alcance: pes } }
      const volta = pedidoDe(ITEM, rascunhoDe(ITEM, { nome: 'Dardo', fonte: '', dados }, 1)).dados as typeof dados
      if (volta.arma.alcance !== pes) expect(volta.arma.alcance).toBe(pes)
    }
  })

  it('nenhum formulário pergunta em pés', () => {
    const todos = [...ITEM, ...camposDaMagia(), ...CAMPOS_DO_MONSTRO]
    expect(todos.filter((c) => /pés|\bft\b/.test(c.rotulo))).toEqual([])
  })
})
