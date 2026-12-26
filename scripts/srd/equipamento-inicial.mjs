// Com o que cada classe e o antecedente começam, e o que a pessoa escolhe entre (a) e (b).
import { fonte, gravar } from './comum.mjs'
import { codigosDosItens } from './itens.mjs'
import { CLASSES, nomeDaClasse } from './classes.mjs'

const GRUPOS = {
  'simple-weapons': ['uma arma simples', 'armas simples'],
  'simple-melee-weapons': ['uma arma simples corpo a corpo', 'armas simples corpo a corpo'],
  'martial-weapons': ['uma arma marcial', 'armas marciais'],
  'martial-melee-weapons': ['uma arma marcial corpo a corpo', 'armas marciais corpo a corpo'],
  'musical-instruments': ['um instrumento musical', 'instrumentos musicais'],
  'holy-symbols': ['um símbolo sagrado', 'símbolos sagrados'],
  'druidic-foci': ['um foco druídico', 'focos druídicos'],
  'arcane-foci': ['um foco arcano', 'focos arcanos'],
}

export function gerarEquipamentoInicial() {
  const codigos = codigosDosItens()
  const porIndex = Object.fromEntries(fonte('Equipment').map((e) => [e.index, e]))
  const categorias = Object.fromEntries(fonte('Equipment-Categories').map((c) => [c.index, c.equipment.map((e) => e.index)]))

  /** A fonte conta flecha por flecha; o catálogo vende o pacote de 20. */
  const contado = (index, quantidade) => {
    const pacote = quantidade / (porIndex[index].quantity ?? 1)
    if (!codigos[index] || !Number.isInteger(pacote)) throw new Error(`Não sei pôr ${quantidade} de ${index}`)
    return { codigo: codigos[index], quantidade: pacote }
  }

  function livre(escolher, categoria, texto) {
    // No Paladino a lista da fonte diz "arma simples", mas o texto do SRD diz "arma simples corpo a corpo"
    const certa = categoria === 'simple-weapons' && texto.includes('simple melee weapon') ? 'simple-melee-weapons' : categoria
    const [um, varios] = GRUPOS[certa]
    return { quantidade: escolher, nome: escolher === 1 ? um : `${escolher} ${varios}`, codigos: categorias[certa].map((i) => codigos[i]).sort() }
  }

  function opcao(o, texto) {
    const partes = o.option_type === 'multiple' ? o.items : [o]
    const pronta = { itens: [], livre: null, seSouberUsar: false }
    for (const parte of partes) {
      if (parte.option_type === 'choice') {
        pronta.livre = livre(parte.choice.choose, parte.choice.from.equipment_category.index, texto)
      } else if (parte.option_type === 'counted_reference') {
        pronta.itens.push(contado(parte.of.index, parte.count))
        if (parte.prerequisites?.length) pronta.seSouberUsar = true
      } else throw new Error(`Não conheço a opção ${parte.option_type}`)
    }
    return pronta
  }

  function escolha({ choose, desc = '', from }) {
    if (from.option_set_type === 'equipment_category') {
      return [{ itens: [], livre: livre(choose, from.equipment_category.index, desc), seSouberUsar: false }]
    }
    if (choose !== 1) throw new Error(`Escolha de ${choose}: ${desc}`)
    return from.options.map((o) => opcao(o, desc))
  }

  const dados = (e) => ({
    itens: e.starting_equipment.map((i) => contado(i.equipment.index, i.quantity)),
    po: e.starting_gold?.quantity ?? 0,
    escolhas: e.starting_equipment_options.map(escolha),
  })
  const [acolito] = fonte('Backgrounds')
  if (acolito.starting_gold.unit !== 'gp') throw new Error('O dinheiro do antecedente não está em po')
  gravar('equipamento-inicial', [
    ...fonte('Classes').map((c) => ({ codigo: CLASSES[c.index], nome: nomeDaClasse(CLASSES[c.index]), original: c.index, dados: dados(c) })),
    { codigo: 'acolito', nome: 'Acólito', original: acolito.index, dados: dados(acolito) },
  ])
}
