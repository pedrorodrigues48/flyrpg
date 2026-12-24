import { readFileSync } from 'node:fs'
import { conferir, fonte, gravar, TIPOS_DE_DANO } from './comum.mjs'
import {
  A_MAIS, AREAS, ATAQUES, CLASSES_A_MAIS, CURAS, PROJETEIS, ROLA_DEPOIS, ROLAGENS, SALVAGUARDAS,
} from './magias-do-texto.mjs'

const ESCOLAS = {
  abjuration: 'ABJURACAO', divination: 'ADIVINHACAO', conjuration: 'CONJURACAO', enchantment: 'ENCANTAMENTO',
  evocation: 'EVOCACAO', illusion: 'ILUSAO', necromancy: 'NECROMANCIA', transmutation: 'TRANSMUTACAO',
}
const CLASSES = {
  bard: 'bardo', warlock: 'bruxo', cleric: 'clerigo', druid: 'druida', sorcerer: 'feiticeiro', wizard: 'mago',
  paladin: 'paladino', ranger: 'patrulheiro',
}
const ATRIBUTOS = { str: 'FORCA', dex: 'DESTREZA', con: 'CONSTITUICAO', int: 'INTELIGENCIA', wis: 'SABEDORIA', cha: 'CARISMA' }
const AO_PASSAR = { half: 'METADE', none: 'NADA', other: 'OUTRO' }
const FORMAS = { sphere: 'ESFERA', cube: 'CUBO', cone: 'CONE', line: 'LINHA', cylinder: 'CILINDRO' }
const ATAQUE = { ranged: 'A_DISTANCIA', melee: 'CORPO_A_CORPO' }

const UNIDADES = {
  action: 'ação', 'bonus action': 'ação bônus', reaction: 'reação', round: 'rodada', rounds: 'rodadas', minute: 'minuto',
  minutes: 'minutos', hour: 'hora', hours: 'horas', days: 'dias',
}
const FIXOS = {
  Instantaneous: 'Instantânea', 'Until dispelled': 'Até ser dissipada', Special: 'Especial', Self: 'Pessoal', Touch: 'Toque',
  Sight: 'Até onde a vista alcança', Unlimited: 'Ilimitado',
}

/** "Up to 10 minutes" → "até 10 minutos"; "120 feet" → "36 m". Para o script se aparecer algo que não conhece. */
function medida(texto) {
  if (FIXOS[texto]) return FIXOS[texto]
  const [, ate, numero, unidade] = /^(Up to )?(\d+) (.+)$/.exec(texto) ?? []
  if (unidade === 'feet') return `${decimal(numero * 0.3)} m`
  if (unidade === 'mile' || unidade === 'miles') return `${decimal(numero * 1.6)} km`
  if (!UNIDADES[unidade]) throw new Error(`Não sei traduzir "${texto}"`)
  return `${ate ? 'até ' : ''}${numero} ${UNIDADES[unidade]}`
}
const decimal = (n) => String(Math.round(n * 10) / 10).replace('.', ',')

function duracao(magia) {
  const texto = medida(magia.duration)
  if (magia.concentration) return `Concentração, ${texto}`
  return texto.charAt(0).toUpperCase() + texto.slice(1)
}

/** O português de um círculo: o formato está no README desta pasta. */
function traducaoDoCirculo(circulo) {
  const texto = readFileSync(new URL(`traducao/magias/circulo-${circulo}.md`, import.meta.url), 'utf8')
  return Object.fromEntries(texto.split(/^## /m).slice(1).map((bloco) => {
    const [titulo, ...linhas] = bloco.trimEnd().split(/\r?\n/)
    const [index, nome] = titulo.split(' · ')
    const comeca = (marca) => linhas.find((l) => l.startsWith(marca))?.slice(marca.length) ?? null
    return [index, {
      codigo: slug(nome),
      nome,
      descricao: linhas.filter((l) => !l.startsWith('+ ') && !l.startsWith('M: ')).join('\n').trim(),
      emCirculosMaiores: comeca('+ '),
      material: comeca('M: '),
    }]
  }))
}
const slug = (nome) => nome.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '')

// ---------- Dados que crescem ----------

/** "2d6 + 3" → { 6: 2, 0: 3 }: quantos dados de cada tipo, com o bônus fixo no zero. */
function ler(expressao) {
  const partes = {}
  for (const termo of expressao.replace(/\s/g, '').split('+')) {
    const [, quantidade, faces] = /^(\d+)d(\d+)$/.exec(termo) ?? [null, termo, '0']
    if (!/^\d+$/.test(quantidade)) throw new Error(`Não sei ler "${expressao}"`)
    partes[faces] = (partes[faces] ?? 0) + Number(quantidade)
  }
  return partes
}
function escrever(partes) {
  const dados = Object.entries(partes).filter(([faces, n]) => faces !== '0' && n).map(([faces, n]) => `${n}d${faces}`)
  if (partes[0]) dados.push(String(partes[0]))
  return dados.join('+') || null
}
function combinar(a, b, vezes) {
  const faces = new Set([...Object.keys(a), ...Object.keys(b)])
  return Object.fromEntries([...faces].map((f) => [f, (a[f] ?? 0) + vezes * (b[f] ?? 0)]))
}

/**
 * A tabela da fonte ("2": "2d8", "3": "3d8"...) vira o valor inicial e o que soma a cada passo.
 * Um passo é um círculo (ou aCada círculos) e, nos truques, os níveis 5, 11 e 17.
 */
function crescimento(index, tabela) {
  const somaAtributo = Object.values(tabela).some((v) => v.includes('MOD'))
  const linhas = Object.entries(tabela).map(([nivel, v]) => [
    // Coluna de Chamas: "4d6 OR 5d6" é o dano que cresce, à escolha de quem conjura
    Number(nivel), ler(v.replace(/ \+ MOD/, '').split(' OR ').at(-1)),
  ])
  const [primeiro, inicio] = linhas[0]
  const mudou = linhas.findIndex(([, partes]) => escrever(partes) !== escrever(inicio))
  if (mudou < 0) return { dados: escrever(inicio), aMais: A_MAIS[index] ?? null, aCada: 1, somaAtributo }

  const truque = primeiro === 1 && linhas.some(([nivel]) => nivel === 17)
  const aCada = truque ? 1 : linhas[mudou][0] - primeiro
  const aMais = combinar(linhas[mudou][1], inicio, -1)
  linhas.forEach(([nivel, partes], i) => {
    const passos = truque ? i : Math.floor((nivel - primeiro) / aCada)
    if (escrever(combinar(inicio, aMais, passos)) !== escrever(partes)) throw new Error(`${index}: não cresce por igual`)
  })
  return { dados: escrever(inicio), aMais: escrever(aMais), aCada, somaAtributo }
}

function rolagens(magia) {
  const { index } = magia
  if (ROLAGENS[index]) {
    const { oQue = 'DANO', dados, aMais = null, tipo } = ROLAGENS[index]
    return [{ oQue, dados, aMais, aCada: 1, somaAtributo: false, tipo: tipo ? TIPOS_DE_DANO[tipo] : null }]
  }
  const lista = [magia.damage ?? []].flat().map((dano, i) => {
    const cresce = crescimento(index, dano.damage_at_slot_level ?? dano.damage_at_character_level)
    // Coluna de Chamas: só um dos dois danos cresce; fica no fogo
    if (index === 'flame-strike' && i === 1) cresce.aMais = null
    return { oQue: 'DANO', ...cresce, tipo: dano.damage_type ? TIPOS_DE_DANO[dano.damage_type.index] : null }
  })
  if (magia.heal_at_slot_level) {
    lista.push({ oQue: CURAS[index] ?? 'CURA', ...crescimento(index, magia.heal_at_slot_level), tipo: null })
  }
  return lista
}

function salvaguarda({ index, dc }) {
  const [atributo, aoPassar] = index in SALVAGUARDAS ? (SALVAGUARDAS[index] ?? [])
    : dc ? [dc.dc_type.index, dc.dc_success] : []
  return atributo ? { atributo: ATRIBUTOS[atributo], aoPassar: AO_PASSAR[aoPassar] } : null
}

function area({ index, area_of_effect: campo }) {
  const [forma, tamanho] = index in AREAS ? (AREAS[index] ?? []) : campo ? [campo.type, campo.size] : []
  return forma ? { forma: FORMAS[forma], tamanho } : null
}

export function gerarMagias() {
  const magias = fonte('Spells')
  const emPortugues = Object.assign({}, ...Array.from({ length: 10 }, (_, circulo) => traducaoDoCirculo(circulo)))
  conferir('magias', magias, emPortugues)

  gravar('magias', magias.map((magia) => {
    const { codigo, nome, descricao, emCirculosMaiores, material } = emPortugues[magia.index]
    if (!!magia.material !== !!material || !!magia.higher_level?.length !== !!emCirculosMaiores) {
      throw new Error(`${magia.index}: falta (ou sobra) o material ou o texto de círculos maiores`)
    }
    return {
      codigo,
      nome,
      original: magia.index,
      dados: {
        circulo: magia.level,
        escola: ESCOLAS[magia.school.index],
        concentracao: magia.concentration,
        ritual: magia.ritual,
        classes: [...magia.classes.map((c) => CLASSES[c.index]), ...(CLASSES_A_MAIS[magia.index] ?? [])].sort(),
        tempo: medida(magia.casting_time),
        alcance: medida(magia.range),
        duracao: duracao(magia),
        componentes: magia.components.join(', '),
        material,
        descricao,
        emCirculosMaiores,
        ataque: ATAQUE[magia.attack_type ?? ATAQUES[magia.index]] ?? null,
        salvaguarda: salvaguarda(magia),
        area: area(magia),
        rolagens: rolagens(magia),
        projeteis: PROJETEIS[magia.index] ?? null,
        rolaDepois: ROLA_DEPOIS.has(magia.index),
      },
    }
  }))
}
