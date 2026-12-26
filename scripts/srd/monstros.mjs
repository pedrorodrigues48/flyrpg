import { readFileSync } from 'node:fs'
import { conferir, fonte, gravar, magiasEmPortugues, slug, TIPOS_DE_DANO } from './comum.mjs'
import { chave, emMolde, partes } from './monstros-do-texto.mjs'

const ler = (arquivo) => readFileSync(new URL(`traducao/monstros/${arquivo}`, import.meta.url), 'utf8').replace(/\r/g, '')
const tabela = (arquivo) => ler(arquivo).split('\n').filter(Boolean).map((linha) => linha.split('|'))
const blocos = (arquivo) => ler(arquivo).split(/^## /m).slice(1).map((bloco) => {
  const [titulo, ...linhas] = bloco.trim().split('\n')
  return [titulo, linhas.join('\n').trim()]
})
const maiuscula = (t) => t.charAt(0).toUpperCase() + t.slice(1)

// ---------- Vocabulário ----------

const TAMANHOS = { Tiny: 'Miúdo', Small: 'Pequeno', Medium: 'Médio', Large: 'Grande', Huge: 'Enorme', Gargantuan: 'Imenso' }
const TIPOS = {
  aberration: 'Aberração', beast: 'Fera', celestial: 'Celestial', construct: 'Constructo', dragon: 'Dragão', elemental: 'Elemental',
  fey: 'Fada', fiend: 'Ínfero', giant: 'Gigante', humanoid: 'Humanoide', monstrosity: 'Monstruosidade', ooze: 'Limo',
  plant: 'Planta', undead: 'Morto-vivo', 'swarm of Tiny beasts': 'Enxame de feras Miúdas',
}
const SUBTIPOS = {
  'any race': 'qualquer raça', demon: 'demônio', devil: 'diabo', dwarf: 'anão', elf: 'elfo', gnoll: 'gnoll', gnome: 'gnomo',
  goblinoid: 'goblinoide', grimlock: 'grimlock', human: 'humano', kobold: 'kobold', lizardfolk: 'povo-lagarto',
  merfolk: 'povo do mar', orc: 'orc', sahuagin: 'sahuagin', shapechanger: 'metamorfo', titan: 'titã',
}
const ALINHAMENTOS = {
  'lawful good': 'Leal e bom', 'lawful neutral': 'Leal e neutro', 'lawful evil': 'Leal e mau',
  'neutral good': 'Neutro e bom', neutral: 'Neutro', 'neutral evil': 'Neutro e mau',
  'chaotic good': 'Caótico e bom', 'chaotic neutral': 'Caótico e neutro', 'chaotic evil': 'Caótico e mau',
  unaligned: 'Sem alinhamento', 'any alignment': 'Qualquer alinhamento', 'any non-good alignment': 'Qualquer alinhamento não bom',
  'any non-lawful alignment': 'Qualquer alinhamento não leal', 'any chaotic alignment': 'Qualquer alinhamento caótico',
  'any evil alignment': 'Qualquer alinhamento mau',
  'neutral good (50%) or neutral evil (50%)': 'Neutro e bom (50%) ou neutro e mau (50%)',
}
const ATRIBUTOS = { str: 'FORCA', dex: 'DESTREZA', con: 'CONSTITUICAO', int: 'INTELIGENCIA', wis: 'SABEDORIA', cha: 'CARISMA' }
const ATRIBUTO_NO_TEXTO = {
  Strength: 'Força', Dexterity: 'Destreza', Constitution: 'Constituição', Intelligence: 'Inteligência', Wisdom: 'Sabedoria', Charisma: 'Carisma',
}
const PERICIAS = {
  acrobatics: 'ACROBACIA', 'animal-handling': 'LIDAR_COM_ANIMAIS', arcana: 'ARCANISMO', athletics: 'ATLETISMO', deception: 'ENGANACAO',
  history: 'HISTORIA', insight: 'INTUICAO', intimidation: 'INTIMIDACAO', investigation: 'INVESTIGACAO', medicine: 'MEDICINA',
  nature: 'NATUREZA', perception: 'PERCEPCAO', performance: 'ATUACAO', persuasion: 'PERSUASAO', religion: 'RELIGIAO',
  'sleight-of-hand': 'PRESTIDIGITACAO', stealth: 'FURTIVIDADE', survival: 'SOBREVIVENCIA',
}
const CONDICOES = {
  blinded: 'CEGO', charmed: 'ENFEITICADO', deafened: 'SURDO', frightened: 'AMEDRONTADO', grappled: 'AGARRADO',
  paralyzed: 'PARALISADO', petrified: 'PETRIFICADO', poisoned: 'ENVENENADO', prone: 'CAIDO', restrained: 'CONTIDO',
  stunned: 'ATORDOADO', unconscious: 'INCONSCIENTE',
}
const DANO_NO_TEXTO = {
  acid: 'ácido', bludgeoning: 'de concussão', cold: 'de frio', fire: 'de fogo', force: 'de energia', lightning: 'elétrico',
  necrotic: 'necrótico', piercing: 'perfurante', poison: 'de veneno', psychic: 'psíquico', radiant: 'radiante',
  slashing: 'cortante', thunder: 'trovejante',
}
const ARMADURAS = {
  'Studded Leather Armor': 'couro batido', 'Leather Armor': 'couro', 'Hide Armor': 'gibão de peles', 'Chain Shirt': 'camisão de malha',
  'Scale Mail': 'brunea', 'Plate Armor': 'placas', 'Chain Mail': 'cota de malha', Breastplate: 'peitoral', 'Splint Armor': 'cota de talas',
  Shield: 'escudo', 'patchwork armor': 'armadura remendada', 'armor scraps': 'restos de armadura', 'barding scraps': 'restos de barda',
}
const IDIOMAS = {
  Abyssal: 'Abissal', Aquan: 'Aquan', Auran: 'Auran', Celestial: 'Celestial', Common: 'Comum', 'Deep Speech': 'Fala Profunda',
  Draconic: 'Dracônico', Druidic: 'Druídico', Dwarvish: 'Anão', Elvish: 'Élfico', Giant: 'Gigante', Gnoll: 'Gnoll', Gnomish: 'Gnômico',
  Goblin: 'Goblin', Ignan: 'Ignan', Infernal: 'Infernal', infernal: 'Infernal', Orc: 'Orc', Primordial: 'Primordial', Sylvan: 'Silvestre',
  Terran: 'Terran', Undercommon: 'Subcomum', Sphinx: 'Esfinge', Otyugh: 'Otyugh', Sahuagin: 'Sahuagin', Worg: 'Worg',
  'Blink Dog': 'Cão Teleportador', 'Giant Eagle': 'Águia Gigante', 'Giant Elk': 'Alce Gigante', 'Giant Owl': 'Coruja Gigante',
  'Winter Wolf': 'Lobo do Inverno',
}
const FRASES_DE_IDIOMA = {
  'any one language (usually Common)': 'um idioma qualquer (em geral o Comum)', 'any one language': 'um idioma qualquer',
  'any two languages': 'dois idiomas quaisquer', 'any four languages': 'quatro idiomas quaisquer', 'any six languages': 'seis idiomas quaisquer',
  "Thieves' cant plus any two languages": 'Gíria de Ladrão e mais dois idiomas quaisquer',
  'Druidic plus any two languages': 'Druídico e mais dois idiomas quaisquer',
  'Common plus up to five other languages': 'Comum e até mais cinco idiomas', 'one language known by its creator': 'um idioma que o criador conhece',
  'any languages it knew in life': 'os idiomas que conhecia em vida', 'the languages it knew in life': 'os idiomas que conhecia em vida',
  "understands the languages of its creator but can't speak": 'entende os idiomas do criador, mas não fala',
  "understands commands given in any language but can't speak": 'entende ordens em qualquer idioma, mas não fala',
  "understands all languages it spoke in life but can't speak": 'entende todos os idiomas que falava em vida, mas não fala',
  "understands all languages it knew in life but can't speak": 'entende todos os idiomas que conhecia em vida, mas não fala',
  "Common (can't speak in boar form)": 'Comum (não fala na forma de javali)',
  'Abyssal, telepathy 60 ft. (works only with creatures that understand Abyssal)':
    'Abissal, telepatia 18 m (só com criaturas que entendem Abissal)',
}

const trocar = (mapa, valor, oQue) => {
  if (!(valor in mapa)) throw new Error(`${oQue}: não sei traduzir "${valor}"`)
  return mapa[valor]
}
const decimal = (n) => String(Math.round(n * 10) / 10).replace('.', ',')
const numero = (texto) => Number(texto.replace(/,/g, ''))
const metros = (pes) => `${decimal(numero(pes) * 0.3)} m`
const pes = (texto) => Number(/^(\d+) ft\.$/.exec(texto)[1])

function idiomas(texto) {
  if (!texto) return null
  if (FRASES_DE_IDIOMA[texto]) return maiuscula(FRASES_DE_IDIOMA[texto])
  const lista = (t) => t.replace(/,? and /g, ', ').split(/, /).map((i) => trocar(IDIOMAS, i, 'idiomas'))
  const partesDoTexto = []
  const [, semTelepatia, telepatia] = /^(.*?)(?:, telepathy (\d+) ft\.)?$/.exec(texto)
  const [, fala, entende] = /^(.*?)(?:(?:^|, )understands (.*?) but (?:can't|doesn't) speak(?: it)?)?$/.exec(semTelepatia)
  if (fala === 'all') partesDoTexto.push('todos')
  else if (fala) partesDoTexto.push(lista(fala).join(', '))
  if (entende) partesDoTexto.push(`entende ${lista(entende).join(', ').replace(/, ([^,]*)$/, ' e $1')}, mas não fala`)
  if (telepatia) partesDoTexto.push(`telepatia ${metros(telepatia)}`)
  return maiuscula(partesDoTexto.join(', '))
}

const SENTIDOS = { darkvision: 'visão no escuro', blindsight: 'visão às cegas', truesight: 'visão verdadeira', tremorsense: 'sentido sísmico' }
function sentidos(lista) {
  const partesDoTexto = Object.entries(lista).filter(([s]) => s !== 'passive_perception').map(([sentido, alcance]) => {
    const texto = alcance.replace(/(\d+) ft\./g, (_, n) => metros(n))
      .replace('or', 'ou').replace('while deafened', 'enquanto estiver surdo').replace('(blind beyond this radius)', '(cego além disso)')
    if (/blind |while/.test(texto)) throw new Error(`sentidos: não sei traduzir "${alcance}"`)
    return `${trocar(SENTIDOS, sentido, 'sentidos')} ${texto}`
  })
  return partesDoTexto.length ? maiuscula(partesDoTexto.join(', ')) : null
}

function armadura(lista) {
  const [primeira, outra] = lista
  const partesDoTexto = []
  if (primeira.type === 'natural') partesDoTexto.push('armadura natural')
  if (primeira.type === 'armor') {
    partesDoTexto.push(...(primeira.armor?.map((a) => a.name) ?? [primeira.desc]).map((a) => trocar(ARMADURAS, a, 'armadura'))
      .sort((a, b) => (a === 'escudo') - (b === 'escudo')))
  }
  if (outra?.type === 'armor') partesDoTexto.push(`${outra.value} com escudo`)
  if (outra?.type === 'condition') partesDoTexto.push(`${outra.value} enquanto estiver caído`)
  if (outra?.type === 'spell') partesDoTexto.push(`${outra.value} com ${magia(outra.spell.name)}`)
  return partesDoTexto.join(', ') || null
}

// ---------- Defesas ----------

const COMUNS = ['CONCUSSAO', 'PERFURANTE', 'CORTANTE']
/** O que a fonte escreve em texto: os tipos de dano e o ataque que fura a defesa. */
const DEFESAS = {
  'piercing from magic weapons wielded by good creatures': [['PERFURANTE'], 'SO_MAGICO_DE_CRIATURA_BOA'],
  'bludgeoning, piercing, and slashing from nonmagical weapons': [COMUNS, 'SO_NAO_MAGICO'],
  "bludgeoning, piercing, and slashing from nonmagical weapons that aren't silvered": [COMUNS, 'SO_NAO_MAGICO_NEM_DE_PRATA'],
  "bludgeoning, piercing, and slashing from nonmagical weapons that aren't adamantine": [COMUNS, 'SO_NAO_MAGICO_NEM_DE_ADAMANTE'],
  "piercing and slashing from nonmagical weapons that aren't adamantine": [['PERFURANTE', 'CORTANTE'], 'SO_NAO_MAGICO_NEM_DE_ADAMANTE'],
  'bludgeoning, piercing, and slashing from nonmagical attacks (from stoneskin)': [COMUNS, 'SO_NAO_MAGICO'],
  'damage from spells': [Object.values(TIPOS_DE_DANO), 'SO_DE_MAGIA'],
}
function defesas(monstro) {
  const lista = []
  for (const [tipo, campo] of [['VULNERAVEL', 'damage_vulnerabilities'], ['RESISTENTE', 'damage_resistances'], ['IMUNE', 'damage_immunities']]) {
    const simples = monstro[campo].filter((d) => TIPOS_DE_DANO[d]).map((d) => TIPOS_DE_DANO[d])
    if (simples.length) lista.push({ tipo, danos: simples, quando: 'SEMPRE' })
    for (const texto of monstro[campo].filter((d) => !TIPOS_DE_DANO[d])) {
      const [danos, quando] = trocar(DEFESAS, texto, monstro.index)
      lista.push({ tipo, danos, quando })
    }
  }
  return lista
}

// ---------- Textos ----------

const nomesDasMagias = Object.fromEntries(fonte('Spells').map((m) => [m.name.toLowerCase(), magiasEmPortugues()[m.index].nome]))
const magiasPorIndex = magiasEmPortugues()
const magia = (nome) => trocar(nomesDasMagias, nome.toLowerCase(), 'magia')

const textos = new Map(blocos('textos.md').map(([molde, texto]) => [chave(molde), texto]))
const usados = new Set()
const macros = Object.fromEntries(tabela('macros.txt'))
const trechos = Object.fromEntries(tabela('trechos.txt'))
const historias = Object.fromEntries(blocos('historias.md'))

const CORES = {
  black: 'Negro', blue: 'Azul', brass: 'de Latão', bronze: 'de Bronze', copper: 'de Cobre', gold: 'de Ouro', green: 'Verde', red: 'Vermelho',
  silver: 'de Prata', white: 'Branco',
}
/** Nome e como o texto chama o monstro ("o lobo"). Os 40 dragões são todos cor + idade. */
function traducoesDosNomes(monstros) {
  const nomes = Object.fromEntries(tabela('nomes.txt').map(([index, nome, curto]) => [index, { codigo: slug(nome), nome, curto }]))
  for (const { index } of monstros) {
    const [, idade, cor, filhote] = /^(?:(adult|ancient|young)-)?(\w+)-dragon(-wyrmling)?$/.exec(index) ?? []
    if (!cor) continue
    const nome = filhote ? `Filhote de Dragão ${CORES[cor]}` : `Dragão ${CORES[cor]} ${{ adult: 'Adulto', ancient: 'Ancião', young: 'Jovem' }[idade]}`
    nomes[index] = { codigo: slug(nome), nome, curto: 'o dragão' }
  }
  return nomes
}

export const nomesDeMonstros = () => traducoesDosNomes(fonte('Monsters'))

const valorNoTexto = (valor) => (valor.includes('d') ? valor.replace(/ ?([+-]) ?/g, (_, s) => ` ${s === '-' ? '−' : '+'} `) : valor.replace(/,/g, '.'))

/** Põe o nome, os números e as medidas no lugar das marcas (veja o README desta pasta). */
function preencher(traduzido, valores, curto, onde) {
  let texto = traduzido
  while (/\{\w+\}/.test(texto)) texto = texto.replace(/\{(\w+)\}/g, (_, nome) => trocar(macros, nome, onde))
  const [artigo, ...resto] = curto.split(' ')
  const nome = resto.join(' ')
  const feminino = artigo === 'a'
  const usadosAqui = new Set()
  texto = texto
    .replace(/\bpel@o/g, `pel${artigo} ${nome}`).replace(/\bPel@o/g, `Pel${artigo} ${nome}`)
    .replace(/\bd@o/g, `d${artigo} ${nome}`).replace(/\bn@o/g, `n${artigo} ${nome}`)
    .replace(/\ba@o/g, `${feminino ? 'à' : 'ao'} ${nome}`)
    .replace(/@o/g, curto).replace(/@O/g, maiuscula(curto))
    .replace(/%(e|E|d[eo]|n)le\b/g, (_, inicio) => `${inicio}${feminino ? 'la' : 'le'}`)
    .replace(/~/g, artigo)
    .replace(/\$(\d+)(in|m|M)?(?![a-z])/g, (_, n, unidade) => {
      const valor = valores[n - 1]
      if (valor === undefined) throw new Error(`${onde}: não existe $${n}`)
      usadosAqui.add(Number(n))
      if (unidade === 'm') return metros(valor)
      if (unidade === 'M') return `${decimal(numero(valor) * 1.6)} km`
      if (unidade === 'in') return `${decimal(numero(valor) * 2.5)} cm`
      return valorNoTexto(valor)
    })
    .replace(/\[([\w-]+)\]/g, (_, index) => trocar(magiasPorIndex, index, onde).nome)
  valores.forEach((valor, i) => { if (!usadosAqui.has(i + 1)) throw new Error(`${onde}: o ${valor} ($${i + 1}) sumiu`) })
  return plural(texto).replace(/ ?¶ ?/g, '\n')
}
const plural = (texto) => texto
  .replace(/(^|[^\d,.])(\d[\d.]*) (minuto|hora|dia|rodada)(?:\(s\)|s)?\b/g, (_, antes, n, unidade) => `${antes}${n} ${unidade}${n === '1' ? '' : 's'}`)
  .replace(/(^|[^\d,.])1 pontos de vida/g, '$11 ponto de vida')

const ALVOS = {
  'one target': 'um alvo', 'one creature': 'uma criatura', 'one Large or smaller creature': 'uma criatura Grande ou menor',
  'one Medium or smaller creature': 'uma criatura Média ou menor', 'one prone creature': 'uma criatura caída',
  'one target not grappled by the crocodile': 'um alvo que não esteja agarrado pelo crocodilo',
  "one creature in the swarm's space": 'uma criatura no espaço do enxame', "one target in the swarm's space": 'um alvo no espaço do enxame',
  'one willing creature, or a creature that is grappled by the vampire, incapacitated, or restrained':
    'uma criatura voluntária, ou uma criatura agarrada por quem ataca, incapacitada ou contida',
}
const COMO = { Melee: 'corpo a corpo', Ranged: 'à distância', 'Melee or Ranged': 'corpo a corpo ou à distância' }

function ataqueNoTexto({ como, comQue, bonus, alcance, alvo }) {
  const [perto, longe] = alcance.trim().split(' or range ')
  const medida = (t) => t.replace(/ ?(ft|feet)\.?$/, '').split('/').map((n) => decimal(numero(n.trim()) * 0.3)).join('/') + ' m'
  return `Ataque ${comQue === 'Spell' ? 'de magia ' : ''}${COMO[como]}: +${bonus} para acertar, alcance ${medida(perto)}`
    + `${longe ? ` ou ${medida(longe)}` : ''}, ${trocar(ALVOS, alvo, 'alvo')}. Acerto: `
}
const danoNoTexto = (dano) => dano.replace(/,? plus /g, ' mais ')
  .replace(/(\d+(?: \([^)]*\))?) (\w+) damage/g, (_, valor, tipo) => `${valorNoTexto(valor)} de dano ${trocar(DANO_NO_TEXTO, tipo, 'dano')}`)

function descricao(monstro, trecho, curto) {
  const onde = `${monstro.index}/${trecho.name}`
  const { ataque, dano, resto } = partes(trecho.desc)
  let texto = ''
  if (resto) {
    const { molde, valores } = emMolde(monstro, resto, ataque)
    const traduzido = textos.get(chave(molde))
    if (!traduzido) throw new Error(`${onde}: sem tradução para "${molde}"`)
    usados.add(chave(molde))
    texto = preencher(traduzido, valores, curto, onde)
  }
  if (ataque) {
    const inicio = danoNoTexto(dano).replace(/\.$/, '')
    const junta = !inicio || !texto ? '' : texto.startsWith(',') ? '' : /^\p{Ll}/u.test(texto) ? ' ' : '. '
    texto = ataqueNoTexto(ataque) + inicio + junta + (inicio ? texto : maiuscula(texto))
  }
  return /[.:)|*]$/.test(texto) ? texto : `${texto}.`
}

// ---------- Conjuração ----------

const CLASSES = { cleric: 'clérigo', wizard: 'mago', druid: 'druida' }
const NOTAS = {
  '(self only)': '(só em si)', '(any humanoid form)': '(qualquer forma humanoide)', '(air elemental only)': '(só elemental do ar)',
  '(fire elemental only)': '(só elemental do fogo)', '(can create wine instead of water)': '(pode criar vinho em vez de água)',
}
const listaDeMagias = (texto) => texto.trim().split(', ').map((m) => {
  const [, nome, nota, asterisco] = /^(.*?)(?: (\(.*\)))?(\*)?$/.exec(m.trim())
  return magia(nome) + (nota ? ` ${trocar(NOTAS, nota, 'conjuração')}` : '') + (asterisco ?? '')
}).join(', ')

function conjuracao(monstro, trecho, curto) {
  const { texto } = partes(trecho.desc)
  const [artigo, ...resto] = curto.split(' ')
  const O = maiuscula(curto)
  const dO = `d${artigo} ${resto.join(' ')}`
  const atributo = ATRIBUTO_NO_TEXTO[/spell ?casting ability is (\w+)/.exec(texto)[1]]
  const [, cd, , bonus] = /spell save DC (\d+)(, \+(\d+) to hit)?/.exec(texto) ?? []
  const numeros = cd ? ` (CD ${cd} para resistir às magias${bonus ? `, +${bonus} para acertar com ataques de magia` : ''})` : ''
  const componentes = /no material components/.test(texto) ? 'sem precisar de componentes materiais'
    : /only verbal components/.test(texto) ? 'só com componentes verbais' : /requiring no components/.test(texto) ? 'sem precisar de componentes' : null

  const umaSo = /can innately cast ([\w ]+?)(?: \(spell save|, requiring)/.exec(texto)
  if (umaSo && !/following/.test(texto)) {
    return `${O} conjura ${magia(umaSo[1])} de forma inata${cd ? ` (CD ${cd} para resistir à magia)` : ''}, ${componentes}. O atributo de conjuração inata ${dO} é ${atributo}.`
  }

  const linhas = [...texto.matchAll(/(?:^|\s)-? ?(Cantrips \(at will\)|At will|(\d)\w\w level \((\d) slots?\)|(\d)\/day(?: each)?): (.*?)(?=\s+-? ?(?:Cantrips|At will|\d\w\w level|\d\/day|\*)|$)/gs)]
    .map(([, titulo, circulo, espacos, vezes, lista]) => {
      const nome = titulo.startsWith('Cantrips') ? 'Truques (à vontade)' : titulo === 'At will' ? 'À vontade'
        : circulo ? `${circulo}º círculo (${espacos} ${espacos === '1' ? 'espaço' : 'espaços'})` : `${vezes}/dia${/each/.test(titulo) ? ' cada' : ''}`
      return `- **${nome}:** ${listaDeMagias(lista)}`
    })
  if (!linhas.length) throw new Error(`${monstro.index}: não achei as magias`)

  const nivel = /(\d+)\w\w-level spellcaster/.exec(texto)?.[1]
  const semPreparo = /can cast (.*?) at will and has/.exec(texto)?.[1].split(' and ').map(magia).join(' e ')
  const classe = /following (\w+) spells prepared/.exec(texto)?.[1]
  const comeco = nivel
    ? `${O} conjura magias como ${curto.startsWith('a ') ? 'uma conjuradora' : 'um conjurador'} de ${nivel}º nível${componentes ? `, ${componentes}` : ''}. O atributo de conjuração ${dO} é ${atributo}${numeros}. `
      + `${semPreparo ? `${O} conjura ${semPreparo} à vontade e tem` : `${O} tem`} estas magias de ${trocar(CLASSES, classe, 'classe')} preparadas:`
    : `O atributo de conjuração inata ${dO} é ${atributo}${numeros}. ${O} conjura estas magias de forma inata, ${componentes}:`
  const fim = /\* .* casts these spells on itself/.test(texto) ? `\n* ${O} conjura estas magias em si antes do combate.` : ''
  return `${comeco}\n${linhas.join('\n')}${fim}`
}

// ---------- O que dá para rolar ----------

/** Cada dano do texto, dizendo quando ele vale: sempre, se o alvo falhar na salvaguarda, no lugar do primeiro ou só em certos casos. */
function danos({ ataque, dano, resto, texto }) {
  const lista = []
  const expressao = /(?:\d+ \((\d+d\d+(?: ?[+-] ?\d+)?)\)|(\d+d\d+|\d+)) (?:(\w+) )?damage/g
  const acrescentar = (trecho, quandoVale) => {
    for (const achado of trecho.matchAll(expressao)) {
      const [, dados, fixo, tipo] = achado
      if (tipo && !TIPOS_DE_DANO[tipo]) continue
      // "takes 30 damage or more" é um limite, não um dano
      if (!tipo && !dados) continue
      const novo = { dados: (dados ?? fixo).replace(/ /g, ''), tipo: TIPOS_DE_DANO[tipo] ?? null, quando: quandoVale(trecho, achado) }
      if (!lista.some((d) => d.dados === novo.dados && d.tipo === novo.tipo)) lista.push(novo)
    }
  }
  if (ataque) acrescentar(dano, () => 'SEMPRE')
  acrescentar(ataque ? resto : texto, (trecho, achado) => {
    const antes = trecho.slice(0, achado.index)
    const frase = antes.slice(antes.lastIndexOf('. ') + 1)
    if (/saving throw|On a fail/.test(frase) && /(taking|take|takes) (?:[^.]*(?:plus|and) )?$/.test(frase)) return 'SALVAGUARDA'
    if (/(\bor|damage,) $/.test(frase)) return 'ALTERNATIVA'
    if (/\bplus $/.test(frase)) return 'SEMPRE'
    return ataque || lista.some((d) => d.quando === 'SALVAGUARDA') ? 'EXTRA' : 'SEMPRE'
  })
  return lista
}

function salvaguarda(texto, listaDeDanos) {
  const todas = [...texto.matchAll(/DC (\d+) (\w+) saving throw/g)]
  if (!todas.length) return null
  // Com mais de uma (as três do Rugido da esfinge), vale a que vem logo antes do dano
  const dano = listaDeDanos.find((d) => d.quando === 'SALVAGUARDA')
  const ondeEstaODano = dano ? texto.search(new RegExp(dano.dados.replace(/([+-])/, ' ?\\$1 ?'))) : 0
  const comDano = todas.findLast((s) => s.index < ondeEstaODano) ?? todas[0]
  const abreviado = comDano[2].slice(0, 3).toLowerCase()
  const metade = listaDeDanos.some((d) => d.quando === 'SALVAGUARDA') && /half as much/.test(texto.slice(comDano.index))
  return { atributo: ATRIBUTOS[abreviado], cd: Number(comDano[1]), aoPassar: metade ? 'METADE' : 'NADA' }
}

const OBSERVACOES = {
  '(Costs 2 Actions)': '(Custa 2 Ações)', '(Costs 3 Actions)': '(Custa 3 Ações)', '(1/Turn)': '(1/Turno)',
  '(Bite in Beast Form)': '(Mordida na Forma de Fera)', '(Object Form Only)': '(Só na Forma de Objeto)', '(Hag Form Only)': '(Só na Forma de Bruxa)',
  '(Oni Form Only)': '(Só na Forma de Oni)', '(Fiend Form Only)': '(Só na Forma de Ínfero)',
  '(Boar or Hybrid Form Only)': '(Só na Forma de Javali ou Híbrida)',
}
function nomeDoTrecho(nome) {
  const [, limpo, observacao] = /^(.*?)(?: (\(.*\)))?$/.exec(nome.replace(/’/g, "'"))
  return trocar(trechos, limpo, 'nome do trecho') + (observacao ? ` ${trocar(OBSERVACOES, observacao, 'nome do trecho')}` : '')
}

function uso(campo) {
  if (!campo) return null
  if (campo.type === 'per day') return `${campo.times}/dia`
  if (campo.type === 'recharge on roll') return campo.min_value === 6 ? 'Recarga 6' : `Recarga ${campo.min_value}–6`
  if (campo.type === 'recharge after rest') {
    return campo.rest_types.includes('short') ? 'Recarrega após um descanso curto ou longo' : 'Recarrega após um descanso longo'
  }
  if (campo.type === 'at will') return null
  throw new Error(`uso: não conheço ${JSON.stringify(campo)}`)
}

/** O bordão do druida e a clava da dríade têm dois bônus no texto (com e sem Shillelagh): vale o primeiro. */
const bonusSolto = (texto) => {
  const achado = /^(?:Melee|Ranged) Weapon Attack: \+(\d+)/.exec(texto)
  return achado ? Number(achado[1]) : null
}

const ONDE = { special_abilities: 'TRACO', actions: 'ACAO', reactions: 'REACAO', legendary_actions: 'LENDARIA' }
function habilidades(monstro, curto) {
  return Object.entries(ONDE).flatMap(([campo, onde]) => (monstro[campo] ?? []).map((trecho) => {
    const lido = partes(trecho.desc)
    const ehConjuracao = /Spellcasting/.test(trecho.name)
    const listaDeDanos = ehConjuracao ? [] : danos(lido)
    return {
      nome: nomeDoTrecho(trecho.name),
      onde,
      uso: uso(trecho.usage),
      descricao: ehConjuracao ? conjuracao(monstro, trecho, curto) : descricao(monstro, trecho, curto),
      ataque: lido.ataque?.bonus ?? bonusSolto(lido.texto),
      salvaguarda: ehConjuracao ? null : salvaguarda(lido.texto, listaDeDanos),
      danos: listaDeDanos,
    }
  }))
}

function proficiencias(monstro, prefixo, mapa) {
  return Object.fromEntries(monstro.proficiencies.filter((p) => p.proficiency.index.startsWith(prefixo))
    .map((p) => [trocar(mapa, p.proficiency.index.slice(prefixo.length), 'proficiência'), p.value]))
}

const ND = { 0.125: '1/8', 0.25: '1/4', 0.5: '1/2' }

export function gerarMonstros() {
  const monstros = fonte('Monsters')
  const nomes = traducoesDosNomes(monstros)
  conferir('monstros', monstros, nomes)
  conferir('histórias de monstro', monstros.filter((m) => m.desc), historias)

  gravar('monstros', monstros.map((m) => {
    const { codigo, nome, curto } = nomes[m.index]
    return {
      codigo,
      nome,
      original: m.index,
      dados: {
        tamanho: trocar(TAMANHOS, m.size, 'tamanho'),
        tipo: trocar(TIPOS, m.type, 'tipo') + (m.subtype ? ` (${trocar(SUBTIPOS, m.subtype, 'subtipo')})` : ''),
        alinhamento: trocar(ALINHAMENTOS, m.alignment, 'alinhamento'),
        classeDeArmadura: m.armor_class[0].value,
        armadura: armadura(m.armor_class),
        pv: m.hit_points,
        dadosDeVida: m.hit_points_roll,
        deslocamento: m.speed.walk ? pes(m.speed.walk) : 0,
        voo: m.speed.fly ? pes(m.speed.fly) : null,
        paira: m.speed.hover === true,
        natacao: m.speed.swim ? pes(m.speed.swim) : null,
        escalada: m.speed.climb ? pes(m.speed.climb) : null,
        escavacao: m.speed.burrow ? pes(m.speed.burrow) : null,
        atributos: {
          forca: m.strength, destreza: m.dexterity, constituicao: m.constitution, inteligencia: m.intelligence, sabedoria: m.wisdom, carisma: m.charisma,
        },
        nd: ND[m.challenge_rating] ?? String(m.challenge_rating),
        salvaguardas: proficiencias(m, 'saving-throw-', ATRIBUTOS),
        pericias: proficiencias(m, 'skill-', PERICIAS),
        defesas: defesas(m),
        condicoesImunes: m.condition_immunities.filter((c) => c.index !== 'exhaustion').map((c) => trocar(CONDICOES, c.index, 'condição')).sort(),
        imuneAExaustao: m.condition_immunities.some((c) => c.index === 'exhaustion'),
        sentidos: sentidos(m.senses),
        percepcaoPassiva: m.senses.passive_perception,
        idiomas: idiomas(m.languages),
        descricao: historias[m.index] ?? null,
        habilidades: habilidades(m, curto),
      },
    }
  }))
  const sobram = [...textos.keys()].filter((t) => !usados.has(t))
  if (sobram.length) throw new Error(`textos.md: ninguém usa ${JSON.stringify(sobram)}`)
}
