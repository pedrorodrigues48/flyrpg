// Em poucas palavras, o que cada raça, classe e antecedente do SRD 5.1 faz. É só texto: os números vêm da API.

export const RACAS: Record<string, string> = {
  'anao-da-colina': 'Aguenta mais pancada que os outros e resiste a veneno. Anda devagar, mas a armadura pesada não atrapalha. Combina com clérigo e guerreiro.',
  'alto-elfo': 'Rápido e estudioso, enxerga no escuro e já sabe um truque de mago. Combina com mago e ladino.',
  'halfling-pes-leves': 'Pequeno e sortudo: quando o d20 cai em 1, rola de novo. Se esconde atrás de gente maior. Combina com ladino e bardo.',
  humano: 'Sobe um pouco em tudo, sem ponto fraco. Serve para qualquer classe.',
  draconato: 'Solta um sopro de energia e resiste ao mesmo tipo de dano. Forte e de presença. Combina com paladino.',
  'gnomo-das-rochas': 'Pequeno e esperto, difícil de enganar com magia, e monta engenhocas. Combina com mago.',
  'meio-elfo': 'Bom de conversa e versátil: você escolhe dois atributos e duas perícias a mais. Combina com bardo, bruxo e feiticeiro.',
  'meio-orc': 'Quando cairia, continua de pé uma vez por dia, e o acerto crítico dói mais. Combina com bárbaro e guerreiro.',
  tiefling: 'Enxerga no escuro, resiste a fogo e já nasce com um pouco de magia. Combina com bruxo e feiticeiro.',
}

export const CLASSES: Record<string, string> = {
  barbaro: 'Entra na frente e aguenta o tranco. Em fúria, bate mais forte e sofre menos. Usa força e constituição.',
  bardo: 'Conversa, engana, ajuda os outros e ainda cura. Tem jeito para tudo um pouco. Usa carisma.',
  bruxo: 'Poucas magias por vez, mas fortes, e elas voltam no descanso curto. Usa carisma.',
  clerigo: 'Cura e protege o grupo, e luta bem de perto. Usa sabedoria.',
  druida: 'Magia da natureza para curar, prender e atacar. No 2º nível, vira animal. Usa sabedoria.',
  feiticeiro: 'Nasceu com a magia: sabe poucas, e aprende a dobrá-las como quiser. Usa carisma.',
  guerreiro: 'Luta com qualquer arma e armadura e se recupera no meio da briga. O mais fácil para começar. Usa força ou destreza.',
  ladino: 'Se esconde, abre fechaduras e acerta onde dói. Forte também fora do combate. Usa destreza.',
  mago: 'A maior lista de magias, uma para cada problema. Frágil: fica atrás do grupo. Usa inteligência.',
  monge: 'Rápido, sem armadura, com vários golpes por turno. Usa destreza e sabedoria.',
  paladino: 'Armadura pesada, cura com as mãos e protege quem está ao lado. Usa força e carisma.',
  patrulheiro: 'Bom de arco e de rastro: acha o caminho e o inimigo. Usa destreza e sabedoria.',
}

export const ANTECEDENTES: Record<string, string> = {
  acolito: 'Cresceu servindo num templo. Conhece rezas e pessoas da fé, que podem dar abrigo ao grupo.',
}
