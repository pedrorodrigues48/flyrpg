// O texto dos monstros é cheio de frases iguais em que só mudam o nome e os números ("The wolf has advantage...").
// Aqui cada texto vira um molde: "the wolf" → @o, cada número → $1, $2... Assim cada frase é traduzida uma vez só.

const limpo = (t) => t.replace(/[’‘]/g, "'").replace(/[“”]/g, '"').replace(/[−–]/g, '-')
  .replace(/[ \t]+/g, ' ').replace(/\s*\n\s*/g, '\n').trim()

/** O texto chama o "Black Dragon Wyrmling" de "the dragon" e o "Vampire Spawn" de "the vampire". */
const APELIDOS = ['dragon', 'mummy', 'rug', 'sphinx', 'swarm', 'vampire']
function nomes(monstro) {
  const nome = limpo(monstro.name).toLowerCase().replace(/,.*/, '').replace(/ \(.*/, '')
  const palavras = nome.split(' ')
  const lista = new Set([nome, palavras.at(-1), palavras.slice(-2).join(' '), ...APELIDOS.filter((a) => nome.includes(a))])
  return [...lista].sort((a, b) => b.length - a.length)
}

const VALOR = '(?:\\d+ \\(\\d+d\\d+(?: ?[+-] ?\\d+)?\\)|\\d+)'
const DANO = `${VALOR} \\w+ damage`
const ATAQUE = /^(Melee or Ranged|Melee|Ranged) (Weapon|Spell) Attack: \+?(\d+) to hit, (reach|range|reach or range)([^.]*?(?:ft|feet)\.?(?: or range [\d/]+ (?:ft|feet)\.?)?),? ([^.]*)\. Hit: ([\s\S]*)$/

/** Separa o que todo ataque tem (bônus, alcance, alvo e dano) do que é só dele. */
export function partes(desc) {
  const texto = limpo(desc)
  const ataque = texto.match(ATAQUE)
  if (!ataque) return { ataque: null, dano: '', resto: texto, texto }
  const [, como, comQue, bonus, , alcance, alvo, acerto] = ataque
  const dano = (acerto.match(new RegExp(`^${DANO}(?:,? plus ${DANO})*\\.?(?=$|\\s)`))
    ?? acerto.match(new RegExp(`^${DANO}(?:,? plus ${DANO})*(?=,)`)))?.[0] ?? ''
  return { ataque: { como, comQue, bonus: Number(bonus), alcance, alvo }, dano, resto: acerto.slice(dano.length).trim(), texto }
}

const NUMERO = /\d+ \(\d+d\d+(?: ?[+-] ?\d+)?\)|\d[\d,]*d\d+(?: ?[+-] ?\d+)?|\d(?:[\d,]*\d)?/g

export function emMolde(monstro, texto, ataque) {
  let molde = texto
  for (const nome of nomes(monstro)) {
    const procura = new RegExp(`\\b(The|the) ${nome.replace(/[^\w ]/g, '.')}\\b`, 'g')
    molde = molde.replace(procura, (_, artigo) => (artigo === 'The' ? '@O' : '@o'))
  }
  const valores = []
  molde = molde.replace(NUMERO, (valor) => `$${valores.push(valor)}`)
  return { molde: (ataque ? 'HIT> ' : '') + molde.replace(/\n/g, ' ¶ '), valores }
}

/** A fonte escreve a mesma frase com "feet", "ft." e pontos trocados: para achar a tradução, isso não conta. */
export const chave = (molde) => molde.replace(/\b(feet|foot|ft)\b/g, 'ft').replace(/-ft-/g, ' ft ').replace(/[.,;:¶]/g, '')
  .replace(/\s+/g, ' ').trim().toLowerCase()
