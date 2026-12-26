// O que a fonte só diz no texto da magia, e não nos campos. Cada valor daqui foi lido na descrição em inglês;
// o MagiasTest confere que todo dado do catálogo aparece na fonte.

/** Magias em que o ataque ou o dano só acontece depois de conjurar (no turno do alvo, ao acertar com a arma...). */
export const ROLA_DEPOIS = new Set([
  'bestow-curse', 'black-tentacles', 'blade-barrier', 'branding-smite', 'cloudkill', 'control-water',
  'delayed-blast-fireball', 'dimension-door', 'divine-favor', 'dream', 'earthquake', 'enhance-ability', 'faithful-hound',
  'fire-shield', 'flame-blade', 'flaming-sphere', 'forbiddance', 'geas', 'glyph-of-warding', 'guardian-of-faith',
  'heroes-feast', 'hunters-mark', 'moonbeam', 'phantasmal-killer', 'plane-shift', 'prismatic-wall', 'spike-growth',
  'spirit-guardians', 'symbol', 'weird',
])

export const ATAQUES = { 'scorching-ray': 'ranged', 'flame-blade': 'melee', 'arcane-hand': 'melee' }

/** null: a salvaguarda dos campos é de quem conjura, contra uma CD fixa. */
export const SALVAGUARDAS = {
  'antipathy-sympathy': ['wis', 'none'], 'call-lightning': ['dex', 'half'], 'contact-other-plane': null,
  'detect-thoughts': ['wis', 'none'], earthquake: ['dex', 'other'], 'flaming-sphere': ['dex', 'half'],
  'glyph-of-warding': ['dex', 'half'], 'holy-aura': ['con', 'none'], levitate: ['con', 'none'],
  'prismatic-wall': ['dex', 'other'], sanctuary: ['wis', 'none'], seeming: ['cha', 'none'], 'sleet-storm': ['dex', 'none'],
  'spirit-guardians': ['wis', 'half'], 'true-polymorph': ['wis', 'none'], web: ['dex', 'none'], 'zone-of-truth': ['cha', 'other'],
}

/** Áreas em que o campo não bate com o texto: traz a altura, os pés quadrados do piso ou uma distância que não é área. */
export const AREAS = {
  'arcane-eye': null, 'fire-shield': null, 'fire-storm': ['cube', 10], 'flame-strike': ['cylinder', 10], forbiddance: null,
  'guards-and-wards': null, 'hypnotic-pattern': ['cube', 30], 'magnificent-mansion': null, 'mirage-arcane': null,
  'move-earth': ['cube', 40], symbol: ['sphere', 60], telekinesis: null, 'teleportation-circle': null, 'wall-of-ice': null,
  'word-of-recall': null,
}

/** O tipo null é "depende": da cor, da arma ou da escolha de quem conjura. */
export const ROLAGENS = {
  'arcane-hand': { dados: '4d8', aMais: '2d8', tipo: 'force' },
  'bestow-curse': { dados: '1d8', tipo: 'necrotic' },
  'color-spray': { oQue: 'PV_AFETADOS', dados: '6d10', aMais: '2d10' },
  earthquake: { dados: '5d6', tipo: 'bludgeoning' },
  'enhance-ability': { oQue: 'PV_TEMPORARIOS', dados: '2d6' },
  forbiddance: { dados: '5d10', tipo: null },
  geas: { dados: '5d10', tipo: 'psychic' },
  'glyph-of-warding': { dados: '5d8', aMais: '1d8', tipo: null },
  'heroes-feast': { oQue: 'PV_MAXIMOS', dados: '2d10' },
  'hunters-mark': { dados: '1d6', tipo: null },
  'prismatic-wall': { dados: '10d6', tipo: null },
  sleep: { oQue: 'PV_AFETADOS', dados: '5d8', aMais: '2d8' },
  'spike-growth': { dados: '2d4', tipo: 'piercing' },
  'spirit-guardians': { dados: '3d8', aMais: '1d8', tipo: 'radiant' },
  symbol: { dados: '10d10', tipo: 'necrotic' },
  weird: { dados: '4d10', tipo: 'psychic' },
}

/** O aumento por círculo que só está em "At Higher Levels". */
export const A_MAIS = { disintegrate: '3d6', 'freezing-sphere': '1d6', 'phantasmal-killer': '1d10', 'wall-of-fire': '1d8' }

/** Quantos ataques a magia faz: no círculo dela (ou no nível 1) e a mais em cada passo. */
export const PROJETEIS = { 'eldritch-blast': { base: 1, aMais: 1 }, 'scorching-ray': { base: 3, aMais: 1 } }

/** O que a fonte chama de cura, mas não devolve PV perdido. */
export const CURAS = { aid: 'PV_MAXIMOS', 'false-life': 'PV_TEMPORARIOS' }

/** A lista de classes da fonte não tem o Bardo aqui, mas o catálogo antigo tinha: tirar quebraria personagens prontos. */
export const CLASSES_A_MAIS = { 'faerie-fire': ['bardo'] }
