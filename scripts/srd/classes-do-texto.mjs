// O que as características das classes mudam na ficha. A fonte só diz isto no meio do texto; os números por nível
// (fúrias, ki, dados do ataque furtivo...) são conferidos com a tabela dela nos testes.
//
// Cada característica pode ter:
//   efeitos    [{ nivel, efeitos }]: vale a última faixa alcançada
//   condicao   só vale vestido assim: SEM_ARMADURA (nem escudo), SEM_ARMADURA_PESADA ou COM_ARMADURA
//   usos       faixas (nível → quantos; -1 é sem limite), atributo (soma o modificador) ou vezesONivel (pontos)
//   ativavel   gasta um uso para começar, e os efeitos só valem enquanto durar
//   danoExtra  dado a mais no dano; "sempre" não pergunta
//   escolha    quantas (nível → quantas) e as opções
//   exige      só aparece para quem escolheu esta opção
//   magias     sempre preparadas, e aVontade: conjuradas sem gastar espaço

const efeito = (tipo, alvo = null, valor = null) => ({ tipo, alvo, valor })
const desde = (nivel, ...efeitos) => ({ nivel, efeitos })
const curto = (faixas) => ({ faixas, descanso: 'CURTO' })
const longo = (faixas) => ({ faixas, descanso: 'LONGO' })
const opcoes = (quantas, lista) => ({ tipo: 'OPCAO', quantas, opcoes: lista })
const simples = (...nomes) => nomes.map((nome) => ({ nome }))

const furia = (nivel, dano) => desde(nivel, efeito('DANO', 'CORPO_A_CORPO_COM_FORCA', dano),
  efeito('RESISTENCIA', 'CONCUSSAO'), efeito('RESISTENCIA', 'CORTANTE'), efeito('RESISTENCIA', 'PERFURANTE'))
const dados = (quantos) => Object.fromEntries(quantos.map(([nivel, dado]) => [nivel, dado]))

const DEFESA = { efeitos: [desde(1, efeito('CA', null, 1))], condicao: 'COM_ARMADURA' }
const ESTILOS = {
  'fighter-fighting-style-archery': { efeitos: [desde(1, efeito('ATAQUE', 'A_DISTANCIA', 2))] },
  'fighter-fighting-style-defense': DEFESA,
  'fighter-fighting-style-dueling': { efeitos: [desde(1, efeito('DANO', 'UMA_MAO', 2))] },
  'fighter-fighting-style-two-weapon-fighting': { efeitos: [desde(1, efeito('MODIFICADOR_NA_SEGUNDA_MAO'))] },
}
const estilos = (...nomes) => nomes.map((n) => ({ de: `fighter-fighting-style-${n}`, ...ESTILOS[`fighter-fighting-style-${n}`] }))
const TODOS_OS_ESTILOS = estilos('archery', 'defense', 'dueling', 'great-weapon-fighting', 'protection', 'two-weapon-fighting')

const PERICIAS_NO_COMECO = { tipo: 'ESPECIALIZACAO' }
const invocacao = (nome, resto = {}) => ({ de: `eldritch-invocation-${nome}`, ...resto })
const umaPorDia = (magia) => ({ usos: longo({ 1: 1 }), magias: { 1: [magia] } })
const aVontade = (magia) => ({ aVontade: [magia] })

const DANOS = {
  ACIDO: 'Ácido', CONCUSSAO: 'Concussão', CORTANTE: 'Cortante', ELETRICO: 'Elétrico', ENERGIA: 'Energia', FOGO: 'Fogo', FRIO: 'Frio',
  NECROTICO: 'Necrótico', PERFURANTE: 'Perfurante', PSIQUICO: 'Psíquico', RADIANTE: 'Radiante', TROVEJANTE: 'Trovejante', VENENO: 'Veneno',
}

export const EXTRAS = {
  // Bárbaro
  rage: {
    usos: longo({ 1: 2, 3: 3, 6: 4, 12: 5, 17: 6, 20: -1 }), ativavel: true, condicao: 'SEM_ARMADURA_PESADA',
    efeitos: [furia(1, 2), furia(9, 3), furia(16, 4)],
  },
  'fast-movement': { efeitos: [desde(5, efeito('DESLOCAMENTO', null, 10))], condicao: 'SEM_ARMADURA_PESADA' },
  'primal-champion': { efeitos: [desde(20, efeito('ATRIBUTO_ATE_24', 'FORCA', 4), efeito('ATRIBUTO_ATE_24', 'CONSTITUICAO', 4))] },
  // Bardo
  'bardic-inspiration-d6': { usos: { atributo: 'CARISMA', descanso: 'LONGO', curtoDesde: 5 } },
  'jack-of-all-trades': { efeitos: [desde(2, efeito('MEIA_PROFICIENCIA'))] },
  'bard-expertise-1': { escolha: { ...PERICIAS_NO_COMECO, quantas: { 3: 2, 10: 4 } } },
  'bonus-proficiencies': { escolha: { tipo: 'PERICIA', quantas: { 3: 3 } } },
  'magical-secrets-1': { escolha: { tipo: 'MAGIA', quantas: { 10: 2, 14: 4, 18: 6 }, magia: { qualquerClasse: true, contaNoLimite: true } } },
  'additional-magical-secrets': { escolha: { tipo: 'MAGIA', quantas: { 6: 2 }, magia: { qualquerClasse: true } } },
  // Clérigo
  'channel-divinity-1-rest': { usos: curto({ 2: 1, 6: 2, 18: 3 }) },
  'divine-intervention': { usos: longo({ 10: 1 }) },
  'divine-strike': { danoExtra: { quando: 'ARMA', tipo: 'RADIANTE', dados: { 8: '1d8', 14: '2d8' } } },
  // Druida
  'wild-shape-cr-1-4-or-below-no-flying-or-swim-speed': { usos: curto({ 2: 2, 20: -1 }) },
  'natural-recovery': { usos: longo({ 2: 1 }) },
  'bonus-cantrip': { escolha: { tipo: 'MAGIA', quantas: { 2: 1 }, magia: { soTruques: true } } },
  // Guerreiro
  'fighter-fighting-style': { escolha: opcoes({ 1: 1 }, TODOS_OS_ESTILOS) },
  'additional-fighting-style': { escolha: opcoes({ 10: 1 }, TODOS_OS_ESTILOS) },
  'second-wind': { usos: curto({ 1: 1 }) },
  'action-surge-1-use': { usos: curto({ 2: 1, 17: 2 }) },
  'indomitable-1-use': { usos: longo({ 9: 1, 13: 2, 17: 3 }) },
  'improved-critical': { efeitos: [desde(3, efeito('CRITICO', null, 19))] },
  'superior-critical': { efeitos: [desde(15, efeito('CRITICO', null, 18))] },
  'remarkable-athlete': {
    efeitos: [desde(7, ...['FORCA', 'DESTREZA', 'CONSTITUICAO'].map((a) => efeito('MEIA_PROFICIENCIA', a)))],
  },
  // Monge
  ki: { usos: { vezesONivel: 1, descanso: 'CURTO' } },
  'unarmored-movement-1': {
    condicao: 'SEM_ARMADURA',
    efeitos: [[2, 10], [6, 15], [10, 20], [14, 25], [18, 30]].map(([nivel, pes]) => desde(nivel, efeito('DESLOCAMENTO', null, pes))),
  },
  'wholeness-of-body': { usos: longo({ 6: 1 }) },
  'diamond-soul': { efeitos: [desde(14, efeito('PROFICIENCIA_EM_SALVAGUARDA'))] },
  // Paladino
  'divine-sense': { usos: { base: 1, atributo: 'CARISMA', descanso: 'LONGO' } },
  'lay-on-hands': { usos: { vezesONivel: 5, descanso: 'LONGO' } },
  'paladin-fighting-style': {
    escolha: opcoes({ 2: 1 }, [...estilos('defense', 'dueling'), { de: 'fighting-style-great-weapon-fighting' }, ...estilos('protection')]),
  },
  'channel-divinity': { usos: curto({ 3: 1 }) },
  'aura-of-protection': { efeitos: [desde(6, efeito('SALVAGUARDAS_COM_ATRIBUTO', 'CARISMA'))] },
  'improved-divine-smite': { danoExtra: { quando: 'CORPO_A_CORPO', tipo: 'RADIANTE', dados: { 11: '1d8' }, sempre: true } },
  'cleansing-touch': { usos: { atributo: 'CARISMA', descanso: 'LONGO' } },
  // Patrulheiro
  'favored-enemy-1-type': {
    escolha: opcoes({ 1: 1, 6: 2, 14: 3 }, simples('Aberrações', 'Feras', 'Celestiais', 'Constructos', 'Dragões', 'Elementais', 'Fadas',
      'Ínferos', 'Gigantes', 'Monstruosidades', 'Limos', 'Plantas', 'Mortos-vivos', 'Duas raças de humanoides')),
  },
  'natural-explorer-1-terrain-type': {
    escolha: opcoes({ 1: 1, 6: 2, 10: 3 }, simples('Ártico', 'Costa', 'Deserto', 'Floresta', 'Montanha', 'Pântano', 'Pradaria')),
  },
  'ranger-fighting-style': { escolha: opcoes({ 2: 1 }, estilos('archery', 'defense', 'dueling', 'two-weapon-fighting')) },
  'hunters-prey': {
    escolha: opcoes({ 3: 1 }, [
      { de: 'hunters-prey-colossus-slayer', danoExtra: { quando: 'ARMA', tipo: null, dados: { 3: '1d8' } } },
      { de: 'hunters-prey-giant-killer' }, { de: 'hunters-prey-horde-breaker' }]),
  },
  'defensive-tactics': {
    escolha: opcoes({ 7: 1 }, ['escape-the-horde', 'multiattack-defense', 'steel-will'].map((n) => ({ de: `defensive-tactics-${n}` }))),
  },
  multiattack: { escolha: opcoes({ 11: 1 }, ['volley', 'whirlwind-attack'].map((n) => ({ de: `multiattack-${n}` }))) },
  'superior-hunters-defense': {
    escolha: opcoes({ 15: 1 }, ['evasion', 'stand-against-the-tide', 'uncanny-dodge'].map((n) => ({ de: `superior-hunters-defense-${n}` }))),
  },
  // Ladino
  'rogue-expertise-1': { escolha: { ...PERICIAS_NO_COMECO, quantas: { 1: 2, 6: 4 } } },
  'sneak-attack': {
    danoExtra: {
      quando: 'FURTIVO', tipo: null,
      dados: dados(Array.from({ length: 10 }, (_, i) => [i * 2 + 1, `${i + 1}d6`])),
    },
  },
  'slippery-mind': { efeitos: [desde(15, efeito('PROFICIENCIA_EM_SALVAGUARDA', 'SABEDORIA'))] },
  'stroke-of-luck': { usos: curto({ 20: 1 }) },
  // Feiticeiro
  'dragon-ancestor': {
    escolha: opcoes({ 1: 1 }, Object.entries({
      Azul: 'elétrico', Branco: 'de frio', 'de Bronze': 'elétrico', 'de Cobre': 'de ácido', 'de Latão': 'de fogo', 'de Ouro': 'de fogo',
      'de Prata': 'de frio', Negro: 'de ácido', Verde: 'de veneno', Vermelho: 'de fogo',
    }).map(([nome, dano]) => ({ nome: `Dragão ${nome}`, descricao: `Dano ${dano}.` }))),
  },
  'draconic-resilience': { efeitos: [desde(1, efeito('PV_POR_NIVEL', null, 1), efeito('CA_BASE', null, 13))] },
  'font-of-magic': { usos: { vezesONivel: 1, descanso: 'LONGO' } },
  'metamagic-1': {
    escolha: opcoes({ 3: 2, 10: 3, 17: 4 }, ['careful', 'distant', 'empowered', 'extended', 'heightened', 'quickened', 'subtle', 'twinned']
      .map((n) => ({ de: `metamagic-${n}-spell` }))),
  },
  // Bruxo
  'eldritch-invocations': {
    escolha: opcoes({ 2: 2, 5: 3, 7: 4, 9: 5, 12: 6, 15: 7, 18: 8 }, [
      invocacao('agonizing-blast'), invocacao('armor-of-shadows', aVontade('mage-armor')),
      invocacao('beast-speech', aVontade('speak-with-animals')),
      invocacao('beguiling-influence', {
        efeitos: [desde(1, efeito('PROFICIENCIA_EM_PERICIA', 'ENGANACAO'), efeito('PROFICIENCIA_EM_PERICIA', 'PERSUASAO'))],
      }),
      invocacao('book-of-ancient-secrets'), invocacao('devils-sight'), invocacao('eldritch-sight', aVontade('detect-magic')),
      invocacao('eldritch-spear'), invocacao('eyes-of-the-rune-keeper'), invocacao('fiendish-vigor', aVontade('false-life')),
      invocacao('gaze-of-two-minds'), invocacao('mask-of-many-faces', aVontade('disguise-self')),
      invocacao('misty-visions', aVontade('silent-image')), invocacao('repelling-blast'),
      invocacao('thief-of-five-fates', umaPorDia('bane')), invocacao('voice-of-the-chain-master'),
      invocacao('mire-the-mind', umaPorDia('slow')), invocacao('one-with-shadows'),
      invocacao('sign-of-ill-omen', umaPorDia('bestow-curse')), invocacao('thirsting-blade'),
      invocacao('bewitching-whispers', umaPorDia('compulsion')), invocacao('dreadful-word', umaPorDia('confusion')),
      invocacao('sculptor-of-flesh', umaPorDia('polymorph')), invocacao('ascendant-step', aVontade('levitate')),
      invocacao('minions-of-chaos', umaPorDia('conjure-elemental')), invocacao('otherworldly-leap', aVontade('jump')),
      invocacao('whispers-of-the-grave', aVontade('speak-with-dead')), invocacao('lifedrinker'),
      invocacao('chains-of-carceri', aVontade('hold-monster')), invocacao('master-of-myriad-forms', aVontade('alter-self')),
      invocacao('visions-of-distant-realms', aVontade('arcane-eye')), invocacao('witch-sight'),
    ]),
  },
  'pact-boon': {
    escolha: opcoes({ 3: 1 }, [
      { de: 'pact-of-the-chain', magias: { 3: ['find-familiar'] } }, { de: 'pact-of-the-blade' }, { de: 'pact-of-the-tome' }]),
  },
  'mystic-arcanum-6th-level': {
    usos: longo({ 11: 1, 13: 2, 15: 3, 17: 4 }),
    escolha: { tipo: 'MAGIA', quantas: { 11: 1, 13: 2, 15: 3, 17: 4 }, magia: { arcano: true } },
  },
  'dark-ones-own-luck': { usos: curto({ 6: 1 }) },
  'fiendish-resilience': {
    escolha: opcoes({ 10: 1 }, Object.entries(DANOS).map(([tipo, nome]) => ({ nome, efeitos: [desde(1, efeito('RESISTENCIA', tipo))] }))),
  },
  'hurl-through-hell': { usos: longo({ 14: 1 }) },
  'eldritch-master': { usos: longo({ 20: 1 }) },
  // Mago
  'arcane-recovery': { usos: longo({ 1: 1 }) },
}

/** O nome que a classe dá à subclasse e o nível em que se escolhe. */
export const SUBCLASSES = {
  barbarian: ['Caminho Primitivo', 3], bard: ['Colégio de Bardo', 3], cleric: ['Domínio Divino', 1], druid: ['Círculo Druídico', 2],
  fighter: ['Arquétipo Marcial', 3], monk: ['Tradição Monástica', 3], paladin: ['Juramento Sagrado', 3],
  ranger: ['Arquétipo de Patrulheiro', 3], rogue: ['Arquétipo de Ladino', 3], sorcerer: ['Origem de Feitiçaria', 1],
  warlock: ['Patrono Sobrenatural', 1], wizard: ['Tradição Arcana', 2],
}

/** Na fonte são características, mas aqui não: ou o texto já está em outra, ou a escolha da subclasse as substitui. */
export const DENTRO_DE_OUTRA = {
  'channel-divinity-2-rest': 'channel-divinity-1-rest', 'channel-divinity-3-rest': 'channel-divinity-1-rest',
  'divine-intervention-improvement': 'divine-intervention',
}
export const E_A_SUBCLASSE = /^(primal-path|bard-college|divine-domain|druid-circle|circle-of-the-land|martial-archetype|monastic-tradition|sacred-oath|ranger-archetype|roguish-archetype|sorcerous-origin|otherworldly-patron|arcane-tradition)(-|$)/

/** O que a característica dá por ter escolhido outra, e a fonte não separa. */
export const LIVRO_DAS_SOMBRAS = {
  codigo: 'truques-do-livro-das-sombras', nome: 'Truques do Livro das Sombras', nivel: 3, exige: 'pacto-do-tomo',
  descricao: 'Os três truques, da lista de qualquer classe, que estão no seu Livro das Sombras.',
  escolha: { tipo: 'MAGIA', quantas: { 3: 3 }, magia: { qualquerClasse: true, soTruques: true } },
}
