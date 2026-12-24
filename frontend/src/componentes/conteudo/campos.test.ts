import { describe, expect, it } from 'vitest'
import { camposDoItem, pedidoDe, rascunhoDe, rascunhoNovo } from './campos'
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
})
