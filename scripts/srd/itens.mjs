import { readFileSync } from 'node:fs'
import { conferir, fonte, gravar, magiasEmPortugues, preco, slug, traducao } from './comum.mjs'
import { ARMA_DIFERENTE, ARMAS_DO_TEXTO, BASE_DA_PROFICIENCIA, EFEITOS, PESOS, TAMBEM_E_ARMA } from './itens-do-texto.mjs'
import { dadosDaArma } from './armas.mjs'
import { nomesDeMonstros } from './monstros.mjs'

// ---------- Ler o português (o formato está no README desta pasta) ----------

const ler = (arquivo) => readFileSync(new URL(`traducao/itens/${arquivo}.md`, import.meta.url), 'utf8').replace(/\r/g, '')

/** { index: { nome, codigo, linhas } }, com as cópias ("= outro 1-3 | de → para") já trocadas pelo texto. */
function lerTraducao(...arquivos) {
  const blocos = arquivos.flatMap((a) => ler(a).split(/^## /m).slice(1))
  const itens = {}
  for (const bloco of blocos) {
    const [titulo, ...linhas] = bloco.trimEnd().split('\n')
    const [index, nome, codigo] = titulo.split(' · ')
    if (itens[index]) throw new Error(`${index}: traduzido duas vezes`)
    itens[index] = { nome, codigo: codigo ?? slug(nome), linhas }
  }
  const prontas = {}
  const linhasDe = (index) => {
    if (!itens[index]) throw new Error(`Não achei "${index}" para copiar`)
    return prontas[index] ??= itens[index].linhas.flatMap((l) => l.startsWith('= ') ? copiar(l.slice(2)) : [l])
  }
  const copiar = (pedido) => {
    const [de, trocas] = pedido.split(' | ')
    const [index, trecho] = de.trim().split(' ')
    const [inicio, fim = inicio] = trecho?.split('-').map(Number) ?? [1, Infinity]
    let copia = linhasDe(index).slice(inicio - 1, fim).join('\n')
    for (const troca of trocas?.split(' ; ') ?? []) {
      const [antes, depois] = troca.split(' → ')
      if (!copia.includes(antes)) throw new Error(`${pedido}: não achei "${antes}"`)
      copia = copia.replaceAll(antes, depois)
    }
    return copia.split('\n')
  }
  return Object.fromEntries(Object.entries(itens).map(([index, item]) => [index, { ...item, linhas: linhasDe(index) }]))
}

// ---------- Conferir contra o inglês ----------

const todos = (texto, exp) => [...texto.matchAll(exp)].map((m) => m[1])
const emOrdem = (lista) => [...lista].sort().join(' ')
const decimal = (n) => String(Math.round(n * 10) / 10).replace('.', ',')

/** Para o script se um parágrafo, um dado, uma CD ou uma distância do inglês não estiver no português. */
function mesmoQueAFonte(index, linhas, originais) {
  const contadas = linhas.filter((l) => !l.startsWith('+'))
  if (contadas.length !== originais.length) {
    throw new Error(`${index}: ${contadas.length} linhas em português e ${originais.length} em inglês`)
  }
  const [portugues, ingles] = [linhas.join('\n'), originais.join('\n')]
  const dados = /(\d+d\d+(?: [+-] \d+)?)/g
  if (emOrdem(todos(portugues, dados)) !== emOrdem(todos(ingles, dados))) throw new Error(`${index}: os dados não batem`)
  if (emOrdem(todos(portugues, /CD (\d+)/g)) !== emOrdem(todos(ingles, /DC (?:of )?(\d+)/g))) {
    throw new Error(`${index}: as CDs não batem`)
  }
  for (const pes of todos(ingles, /(?<!d)\b(\d+)[- ](?:feet|foot|ft)\b/g).map(Number)) {
    const metros = decimal(pes * 0.3)
    if (!portugues.includes(`${metros} m`) && !portugues.includes(`${pes * 30} cm`) && !portugues.includes(`${metros} ×`)
      && !portugues.includes(`${metros} a `)) {
      throw new Error(`${index}: não achei ${pes} pés (${metros} m) no português`)
    }
  }
}

const magias = magiasEmPortugues()
const monstros = nomesDeMonstros()

function descricao(index, linhas, originais) {
  mesmoQueAFonte(index, linhas, originais)
  const nome = (catalogo, chave) => catalogo[chave]?.nome ?? catalogo[chave] ?? (() => { throw new Error(`${index}: não conheço "${chave}"`) })()
  return linhas.filter((l) => l !== '~').map((l) => l.replace(/^\+/, '')).join('\n')
    .replace(/\[([a-z-]+)\]/g, (_, m) => nome(magias, m))
    .replace(/\{([a-z-]+)\}/g, (_, m) => nome(monstros, m)) || null
}

// ---------- Equipamento ----------

const TIPOS_DE_ARMADURA = { Light: 'LEVE', Medium: 'MEDIA', Heavy: 'PESADA', Shield: 'ESCUDO' }
const GRUPOS = {
  ammunition: 'MUNICAO', 'arcane-foci': 'FOCO', 'druidic-foci': 'FOCO', 'holy-symbols': 'FOCO', 'equipment-packs': 'PACOTE',
  kits: 'FERRAMENTA', 'standard-gear': 'AVENTURA', 'Artisan\'s Tools': 'FERRAMENTA', 'Gaming Sets': 'JOGO',
  'Musical Instrument': 'INSTRUMENTO', 'Other Tools': 'FERRAMENTA', 'Mounts and Other Animals': 'MONTARIA',
  'Tack, Harness, and Drawn Vehicles': 'VEICULO', 'Waterborne Vehicles': 'EMBARCACAO',
}
/** Na fonte são kits, mas ninguém tem proficiência neles: são equipamento comum. */
const KITS_COMUNS = ['climbers-kit', 'healers-kit', 'mess-kit']

const valoresDaArmadura = (a) => ({
  tipo: TIPOS_DE_ARMADURA[a.armor_category],
  caBase: a.armor_class.base,
  forcaMinima: a.str_minimum,
  desvantagemEmFurtividade: a.stealth_disadvantage,
})

function categoriaDo(e) {
  if (e.equipment_category.index === 'armor') return 'ARMADURA'
  return e.gear_category?.index === 'ammunition' ? 'MUNICAO' : 'EQUIPAMENTO'
}

function grupoDo(e) {
  if (e.equipment_category.index === 'armor' || KITS_COMUNS.includes(e.index)) return e.armor_category ? 'ARMADURA' : 'AVENTURA'
  const grupo = GRUPOS[e.gear_category?.index ?? e.tool_category ?? e.vehicle_category]
  if (!grupo) throw new Error(`${e.index}: não sei em que grupo entra`)
  return grupo
}

/** Os animais e barcos têm deslocamento e carga, que a fonte guarda em campos à parte. */
function transporte({ index, speed, capacity }) {
  if (!speed) return null
  const emPes = speed.unit === 'ft/round'
  if (!emPes && speed.unit !== 'mph') throw new Error(`${index}: não conheço a velocidade em ${speed.unit}`)
  return {
    deslocamentoEmPes: emPes ? speed.quantity : null,
    milhasPorHora: emPes ? null : speed.quantity,
    cargaEmLibras: capacity ? Number(capacity.replace(/ lb\.$/, '').replace(',', '')) : null,
  }
}

function gerarEquipamentos(emPortugues, codigos) {
  const itens = fonte('Equipment').filter((e) => e.equipment_category.index !== 'weapon')
  conferir('equipamentos', itens, emPortugues)
  const peso = Object.fromEntries(itens.map((e) => [e.index, e.weight ?? 0]))

  gravar('equipamentos', itens.map((e) => ({
    codigo: emPortugues[e.index].codigo,
    nome: emPortugues[e.index].nome,
    original: e.index,
    dados: {
      categoria: categoriaDo(e),
      grupo: grupoDo(e),
      // O pacote pesa a soma do que tem dentro: a fonte não dá o peso dele
      pesoEmLibras: e.contents?.length ? e.contents.reduce((t, c) => t + peso[c.item.index] * c.quantity, 0) : e.weight ?? 0,
      preco: preco(e.cost),
      descricao: descricao(e.index, emPortugues[e.index].linhas, (e.desc ?? []).filter(Boolean)),
      armadura: e.armor_category ? valoresDaArmadura(e) : null,
      conteudo: (e.contents ?? []).map((c) => ({ codigo: codigos[c.item.index], quantidade: c.quantity })),
      transporte: transporte(e),
    },
  })))
}

// ---------- Itens mágicos ----------

const RARIDADES = {
  Common: 'COMUM', Uncommon: 'INCOMUM', Rare: 'RARO', 'Very Rare': 'MUITO_RARO', Legendary: 'LENDARIO', Artifact: 'ARTEFATO', Varies: 'VARIA',
}
const TIPOS = {
  ammunition: 'MUNICAO', armor: 'ARMADURA', weapon: 'ARMA', 'wondrous-items': 'MARAVILHOSO', potion: 'POCAO', ring: 'ANEL', rod: 'BASTAO',
  scroll: 'PERGAMINHO', staff: 'CAJADO', wand: 'VARINHA',
}
const CLASSES = {
  bard: 'bardo', warlock: 'bruxo', cleric: 'clerigo', druid: 'druida', sorcerer: 'feiticeiro', wizard: 'mago', paladin: 'paladino', ranger: 'patrulheiro',
}
const OUTRAS_SINTONIAS = {
  'by a dwarf': { quem: 'por um anão', raca: 'anao' },
  'by a spellcaster': { quem: 'por um conjurador', classes: Object.values(CLASSES).sort() },
  'by a creature of good alignment': { quem: 'por uma criatura de alinhamento bom' },
  'by a creature of evil alignment': { quem: 'por uma criatura de alinhamento mau' },
  'outdoors at night': { quem: 'ao ar livre, à noite' },
}

/** "(requires attunement by a bard, cleric, or druid)" → quem pode; null se o item não pede sintonia. */
function sintonia(index, cabecalho) {
  const [, resto] = /\(requires attunement ?([^)]*)\)/.exec(cabecalho) ?? []
  if (resto === undefined) return null
  if (!resto) return { quem: null, classes: [], raca: null }
  if (OUTRAS_SINTONIAS[resto]) return { classes: [], raca: null, ...OUTRAS_SINTONIAS[resto] }
  const nomes = resto.replace(/^by an? /, '').split(/, or |, | or /)
  const classes = nomes.map((n) => CLASSES[n])
  if (classes.includes(undefined)) throw new Error(`${index}: não sei quem é "${resto}"`)
  const quem = quemPode(classes)
  return { quem, classes: classes.sort(), raca: null }
}
const COM_ACENTO = { clerigo: 'clérigo' }
function quemPode(classes) {
  const nomes = classes.map((c) => COM_ACENTO[c] ?? c).sort((a, b) => a.localeCompare(b, 'pt'))
  return `por um ${nomes.length === 1 ? nomes[0] : `${nomes.slice(0, -1).join(', ')} ou ${nomes.at(-1)}`}`
}

const equipamento = fonte('Equipment')
const armasDaFonte = equipamento.filter((e) => e.equipment_category.index === 'weapon')
const armaduras = equipamento.filter((e) => e.equipment_category.index === 'armor')

/** Em quais armas ou armaduras comuns o item mágico pode ser feito, pelo cabeçalho da fonte. */
function bases(item) {
  if (TAMBEM_E_ARMA[item.index]) return [TAMBEM_E_ARMA[item.index]]
  const [, tipo, qual] = /^(Weapon|Armor) \(([^)]+)\)/.exec(item.desc[0]) ?? []
  if (!tipo || item.equipment_category.index === 'ammunition' || qual === 'any ammunition' || qual === 'arrow') return []
  if (tipo === 'Weapon') {
    if (qual === 'any') return armasDaFonte.map((a) => a.index)
    return ARMAS_DO_TEXTO[qual] ?? [armasDaFonte.find((a) => a.index === qual).index]
  }
  if (qual === 'shield') return ['shield']
  const pesos = ['light', 'medium', 'heavy'].filter((p) => new RegExp(`\\b${p}\\b`).test(qual))
  if (!pesos.length) {
    return [armaduras.find((a) => a.name.toLowerCase().replace(/ armor$/, '') === qual).index]
  }
  return armaduras.filter((a) => pesos.includes(a.armor_category.toLowerCase()))
    .filter((a) => !(qual.includes('not hide') && a.index === 'hide-armor'))
    // Mitral é metal: a fonte diz "medium or heavy, but not hide" só no adamante, mas gibão de peles é couro
    .filter((a) => !(item.index === 'mithral-armor' && a.index === 'hide-armor'))
    .map((a) => a.index)
}

const CATEGORIAS = { ammunition: 'MUNICAO', armor: 'ARMADURA', weapon: 'ARMA' }

/** Preço e peso que o site já usava na poção de cura; a fonte não traz nenhum dos dois. */
const POCAO_DE_CURA = { pesoEmLibras: 0.5, preco: { quantidade: 50, moeda: 'PO' } }

function gerarMagicos(emPortugues, codigos) {
  const itens = fonte('Magic-Items')
  conferir('itens mágicos', itens, emPortugues)
  const porIndex = Object.fromEntries(equipamento.map((e) => [e.index, e]))
  for (const index of [...Object.keys(EFEITOS), ...Object.keys(PESOS)]) {
    if (!emPortugues[index]) throw new Error(`itens-do-texto: "${index}" não existe na fonte`)
  }

  gravar('itens-magicos', itens.map((item) => {
    const { nome, codigo, linhas } = emPortugues[item.index]
    const [cabecalho, ...texto] = item.desc
    const familia = item.variants.length > 0
    const feitoEm = familia ? [] : bases(item)
    const unica = feitoEm.length === 1 ? porIndex[feitoEm[0]] : null
    const arma = unica?.weapon_category ? (ARMA_DIFERENTE[item.index] ?? ((a) => a))(dadosDaArma(unica)) : null
    const categoria = familia ? 'EQUIPAMENTO' : arma ? 'ARMA' : CATEGORIAS[item.equipment_category.index] ?? 'EQUIPAMENTO'
    const comum = item.index === 'potion-of-healing-common' ? POCAO_DE_CURA : {}
    return {
      codigo,
      nome,
      original: item.index,
      dados: {
        // Arma que pede uma base só vira arma quando a base é escolhida
        categoria: categoria === 'ARMA' && !arma ? 'EQUIPAMENTO' : categoria === 'ARMADURA' && !unica ? 'EQUIPAMENTO' : categoria,
        grupo: 'MAGICO',
        pesoEmLibras: PESOS[item.index] ?? unica?.weight ?? 0,
        preco: null,
        ...comum,
        descricao: descricao(item.index, linhas, texto),
        arma,
        armadura: unica?.armor_category ? valoresDaArmadura(unica) : null,
        magico: {
          tipo: TIPOS[item.equipment_category.index],
          raridade: RARIDADES[item.rarity.name],
          sintonia: sintonia(item.index, cabecalho),
          base: BASE_DA_PROFICIENCIA[item.index] ?? (feitoEm.length === 1 ? codigos[feitoEm[0]] : null),
          bases: feitoEm.length > 1 ? feitoEm.map((b) => codigos[b]).sort() : [],
          variantes: item.variants.map((v) => emPortugues[v.index].codigo),
          semPenalidades: item.index === 'mithral-armor',
        },
      },
      efeitos: familia ? [] : EFEITOS[item.index] ?? [],
    }
  }))
}

export function gerarItens() {
  const equipamentos = lerTraducao('equipamentos')
  const magicos = lerTraducao('magicos-1', 'magicos-2', 'magicos-3', 'magicos-4', 'magicos-5')
  const codigos = Object.fromEntries([...Object.entries(traducao('armas')), ...Object.entries(equipamentos)].map(([i, t]) => [i, t.codigo]))
  const usados = [...Object.values(codigos), ...Object.values(magicos).map((m) => m.codigo)]
  const repetidos = usados.filter((c, i) => usados.indexOf(c) !== i)
  if (repetidos.length) throw new Error(`Códigos de item repetidos: ${repetidos}`)
  const compridos = [...Object.values(equipamentos), ...Object.values(magicos)].filter((i) => i.nome.length > 60).map((i) => i.nome)
  if (compridos.length) throw new Error(`Nomes com mais de 60 letras: ${compridos}`)
  gerarEquipamentos(equipamentos, codigos)
  gerarMagicos(magicos, codigos)
}
