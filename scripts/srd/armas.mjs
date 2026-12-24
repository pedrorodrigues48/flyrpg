import { conferir, fonte, gravar, preco, TIPOS_DE_DANO, traducao } from './comum.mjs'

const PROPRIEDADES = {
  finesse: 'ACUIDADE', reach: 'ALCANCE', thrown: 'ARREMESSO', 'two-handed': 'DUAS_MAOS', special: 'ESPECIAL', light: 'LEVE',
  ammunition: 'MUNICAO', heavy: 'PESADA', loading: 'RECARGA', versatile: 'VERSATIL',
}

/** Os números de uma arma da fonte, sem a regra especial, que é texto traduzido. */
export function dadosDaArma(arma) {
  // O alcance que conta é o do disparo ou do arremesso; corpo a corpo sai da propriedade ALCANCE
  const alcance = arma.weapon_range === 'Ranged' ? arma.range : arma.throw_range
  return {
    categoria: arma.weapon_category === 'Simple' ? 'SIMPLES' : 'MARCIAL',
    aDistancia: arma.weapon_range === 'Ranged',
    dano: arma.damage?.damage_dice ?? null,
    danoVersatil: arma.two_handed_damage?.damage_dice ?? null,
    tipoDeDano: arma.damage ? TIPOS_DE_DANO[arma.damage.damage_type.index] : null,
    // "monk" não é propriedade no SRD: a regra do Monge está no código
    propriedades: arma.properties.filter((p) => p.index !== 'monk').map((p) => PROPRIEDADES[p.index]).sort(),
    alcance: alcance?.normal ?? null,
    alcanceLongo: alcance?.long ?? null,
    especial: null,
  }
}

export function gerarArmas() {
  const armas = fonte('Equipment').filter((e) => e.equipment_category.index === 'weapon')
  const emPortugues = traducao('armas')
  conferir('armas', armas, emPortugues)

  gravar('armas', armas.map((arma) => {
    const { codigo, nome, especial } = emPortugues[arma.index]
    return {
      codigo,
      nome,
      original: arma.index,
      dados: {
        categoria: 'ARMA',
        grupo: 'ARMA',
        pesoEmLibras: arma.weight ?? 0,
        preco: preco(arma.cost),
        arma: { ...dadosDaArma(arma), especial: especial ?? null },
      },
    }
  }))
}
