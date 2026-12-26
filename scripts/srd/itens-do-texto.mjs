// O que a fonte só diz no meio do texto dos itens mágicos: o que muda na ficha, quais armas servem e quanto pesam.

const atributo = (alvo, valor) => ({ tipo: 'ATRIBUTO', alvo, valor })
const passaASer = (alvo, valor) => ({ tipo: 'ATRIBUTO_MINIMO', alvo, valor })
const soma = (tipo, valor, alvo = null) => ({ tipo, alvo, valor })
const resistencia = (alvo) => ({ tipo: 'RESISTENCIA', alvo, valor: null })
const arma = (valor) => [soma('ATAQUE', valor), soma('DANO', valor)]

const DANOS = {
  acid: 'ACIDO', cold: 'FRIO', fire: 'FOGO', force: 'ENERGIA', lightning: 'ELETRICO', necrotic: 'NECROTICO', poison: 'VENENO',
  psychic: 'PSIQUICO', radiant: 'RADIANTE', thunder: 'TROVEJANTE',
}
const DRAGOES = {
  black: 'ACIDO', blue: 'ELETRICO', brass: 'FOGO', bronze: 'ELETRICO', copper: 'ACIDO', gold: 'FOGO', green: 'VENENO', red: 'FOGO',
  silver: 'FRIO', white: 'FRIO',
}
const GIGANTES = { hill: 21, stone: 23, frost: 23, fire: 25, cloud: 27, storm: 29 }
const deCada = (tabela, efeitos, index) => Object.fromEntries(Object.entries(tabela).map(([k, v]) => [index(k), efeitos(v)]))

/**
 * O que vale o tempo todo enquanto o item está em uso. O que depende de uma ação, de cargas ou da situação
 * (invisibilidade, dano extra contra dragões...) fica só na descrição, para o jogador decidir.
 */
export const EFEITOS = {
  'amulet-of-health': [passaASer('CONSTITUICAO', 19)],
  'armor-1': [soma('CA', 1)],
  'armor-2': [soma('CA', 2)],
  'armor-3': [soma('CA', 3)],
  'belt-of-dwarvenkind': [atributo('CONSTITUICAO', 2), resistencia('VENENO')],
  ...deCada(GIGANTES, (v) => [passaASer('FORCA', v)], (k) => `belt-of-giant-strength-${k}`),
  'berserker-axe': [...arma(1), soma('PV_POR_NIVEL', 1)],
  'boots-of-the-winterlands': [resistencia('FRIO')],
  'bracers-of-archery': [soma('DANO', 2, 'ARCOS')],
  'bracers-of-defense': [soma('CA', 2, 'SEM_ARMADURA')],
  'brooch-of-shielding': [resistencia('ENERGIA')],
  'cloak-of-arachnida': [resistencia('VENENO')],
  'cloak-of-protection': [soma('CA', 1), soma('SALVAGUARDA', 1)],
  'dagger-of-venom': arma(1),
  defender: arma(3),
  'demon-armor': [soma('CA', 1)],
  ...deCada(DRAGOES, (v) => [soma('CA', 1), resistencia(v)], (k) => `dragon-scale-mail-${k}`),
  'dragon-slayer': arma(1),
  'dwarven-plate': [soma('CA', 2)],
  'dwarven-thrower': arma(3),
  'elven-chain': [soma('CA', 1)],
  'frost-brand': [resistencia('FOGO')],
  'gauntlets-of-ogre-power': [passaASer('FORCA', 19)],
  'giant-slayer': arma(1),
  'glamoured-studded-leather-armor': [soma('CA', 1)],
  'hammer-of-thunderbolts': arma(1),
  'headband-of-intellect': [passaASer('INTELIGENCIA', 19)],
  'holy-avenger': arma(3),
  'ioun-stone-of-agility': [atributo('DESTREZA', 2)],
  'ioun-stone-of-fortitude': [atributo('CONSTITUICAO', 2)],
  'ioun-stone-of-insight': [atributo('SABEDORIA', 2)],
  'ioun-stone-of-intellect': [atributo('INTELIGENCIA', 2)],
  'ioun-stone-of-leadership': [atributo('CARISMA', 2)],
  'ioun-stone-of-mastery': [soma('PROFICIENCIA', 1)],
  'ioun-stone-of-protection': [soma('CA', 1)],
  'ioun-stone-of-strength': [atributo('FORCA', 2)],
  'luck-blade': [...arma(1), soma('SALVAGUARDA', 1)],
  'mace-of-smiting': arma(1),
  'nine-lives-stealer': arma(2),
  'ring-of-elemental-command-fire': [resistencia('FOGO')],
  'ring-of-protection': [soma('CA', 1), soma('SALVAGUARDA', 1)],
  ...deCada(DANOS, (v) => [resistencia(v)], (k) => `ring-of-resistance-${k}`),
  'ring-of-warmth': [resistencia('FRIO')],
  'robe-of-stars': [soma('SALVAGUARDA', 1)],
  'robe-of-the-archmagi': [soma('CA_BASE', 15), soma('ATAQUE_DE_MAGIA', 2), soma('CD_DE_MAGIA', 2)],
  'rod-of-lordly-might': arma(3),
  'scimitar-of-speed': arma(2),
  'staff-of-fire': [resistencia('FOGO')],
  'staff-of-frost': [resistencia('FRIO')],
  'staff-of-power': [...arma(2), soma('CA', 2), soma('SALVAGUARDA', 2), soma('ATAQUE_DE_MAGIA', 2)],
  'staff-of-striking': arma(3),
  'staff-of-the-magi': [...arma(2), soma('ATAQUE_DE_MAGIA', 2)],
  'staff-of-the-woodlands': [...arma(2), soma('ATAQUE_DE_MAGIA', 2)],
  'staff-of-thunder-and-lightning': arma(2),
  'stone-of-good-luck-luckstone': [soma('PERICIA', 1), soma('INICIATIVA', 1), soma('SALVAGUARDA', 1)],
  'sun-blade': arma(2),
  'vorpal-sword': arma(3),
  'wand-of-the-war-mage-1': [soma('ATAQUE_DE_MAGIA', 1)],
  'wand-of-the-war-mage-2': [soma('ATAQUE_DE_MAGIA', 2)],
  'wand-of-the-war-mage-3': [soma('ATAQUE_DE_MAGIA', 3)],
  'weapon-1': arma(1),
  'weapon-2': arma(2),
  'weapon-3': arma(3),
}

/** Armas que são cajado ou bastão na fonte, mas que o texto manda usar como bordão ou maça. */
export const TAMBEM_E_ARMA = {
  'rod-of-lordly-might': 'mace',
  ...Object.fromEntries(['charming', 'power', 'striking', 'the-magi', 'the-woodlands', 'thunder-and-lightning', 'withering']
    .map((nome) => [`staff-of-${nome}`, 'quarterstaff'])),
}

/** O que a arma mágica tem de diferente da comum. Os alcances são em pés, como na fonte. */
export const ARMA_DIFERENTE = {
  'dwarven-thrower': (a) => ({ ...a, propriedades: [...a.propriedades, 'ARREMESSO'].sort(), alcance: 20, alcanceLongo: 60 }),
  'sun-blade': (a) => ({ ...a, propriedades: [...a.propriedades, 'ACUIDADE'].sort(), tipoDeDano: 'RADIANTE' }),
}

/** Quem usa bem a espada curta ou a longa usa bem a Lâmina do Sol; toda classe que tem a longa tem também a curta. */
export const BASE_DA_PROFICIENCIA = { 'sun-blade': 'espada-curta' }

/** "any sword", "any axe": o SRD não tem uma lista; são as armas com esse nome na fonte. */
const ESPADAS = ['greatsword', 'longsword', 'rapier', 'scimitar', 'shortsword']
const MACHADOS = ['battleaxe', 'greataxe', 'handaxe']
export const ARMAS_DO_TEXTO = {
  'any sword': ESPADAS,
  'any axe': MACHADOS,
  'any axe or sword': [...MACHADOS, ...ESPADAS],
  'any sword that deals slashing damage': ESPADAS.filter((e) => !['rapier', 'shortsword'].includes(e)),
}

/** O peso que o texto diz, em libras. A fonte não tem um campo para ele. */
export const PESOS = {
  'apparatus-of-the-crab': 500, 'bag-of-holding': 15, 'bag-of-tricks': 0.5, 'bag-of-tricks-gray': 0.5, 'bag-of-tricks-rust': 0.5,
  'bag-of-tricks-tan': 0.5, 'bowl-of-commanding-water-elementals': 3, 'brazier-of-commanding-fire-elementals': 5,
  'broom-of-flying': 3, 'censer-of-controlling-air-elementals': 1, 'chime-of-opening': 1, 'decanter-of-endless-water': 2,
  'efficient-quiver': 2, 'efreeti-bottle': 1, 'eversmoking-bottle': 1, 'folding-boat': 4, 'handy-haversack': 5,
  'iron-bands-of-binding': 1, 'marvelous-pigments': 1, 'mirror-of-life-trapping': 50, 'restorative-ointment': 0.5,
  'rope-of-climbing': 3, 'rope-of-entanglement': 3, 'stone-of-controlling-earth-elementals': 5,
}
