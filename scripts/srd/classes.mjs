import { readFileSync } from 'node:fs'
import { conferir, fonte, gravar, magiasEmPortugues, mesmoQueAFonte, slug } from './comum.mjs'
import { DENTRO_DE_OUTRA, E_A_SUBCLASSE, EXTRAS, LIVRO_DAS_SOMBRAS, SUBCLASSES } from './classes-do-texto.mjs'
import { nomesDeMonstros } from './monstros.mjs'

export const CLASSES = {
  barbarian: 'barbaro', bard: 'bardo', cleric: 'clerigo', druid: 'druida', fighter: 'guerreiro', monk: 'monge', paladin: 'paladino',
  ranger: 'patrulheiro', rogue: 'ladino', sorcerer: 'feiticeiro', warlock: 'bruxo', wizard: 'mago',
}
const COM_ACENTO = { barbaro: 'Bárbaro', clerigo: 'Clérigo' }
export const nomeDaClasse = (codigo) => COM_ACENTO[codigo] ?? codigo[0].toUpperCase() + codigo.slice(1)
const TERRAS = {
  arctic: 'Ártico', coast: 'Costa', desert: 'Deserto', forest: 'Floresta', grassland: 'Pradaria', mountain: 'Montanha', swamp: 'Pântano',
}

function ler(arquivo) {
  const texto = readFileSync(new URL(`traducao/classes/${arquivo}.md`, import.meta.url), 'utf8').replace(/\r/g, '')
  return texto.split(/^## /m).slice(1).map((bloco) => {
    const [titulo, ...linhas] = bloco.trimEnd().split('\n')
    const [index, nome] = titulo.split(' · ')
    return { index, nome, linhas }
  })
}

const magias = magiasEmPortugues()
const monstros = nomesDeMonstros()
const daMagia = (index) => magias[index]?.codigo ?? (() => { throw new Error(`Não conheço a magia "${index}"`) })()
const mudarValores = (objeto, mudar) => Object.fromEntries(Object.entries(objeto ?? {}).map(([k, v]) => [k, mudar(v)]))

function texto(index, linhas, originais) {
  mesmoQueAFonte(index, linhas, originais.filter((l) => l.trim()))
  const nome = (achado, chave) => achado ?? (() => { throw new Error(`${index}: não conheço "${chave}"`) })()
  return linhas.join('\n')
    .replace(/\[([a-z-]+)\]/g, (_, m) => nome(magias[m]?.nome, m))
    .replace(/\{([a-z-]+)\}/g, (_, m) => nome(monstros[m]?.nome ?? monstros[m], m))
}

export function gerarClasses() {
  // A fonte esqueceu de dizer que a Cura Suprema é do Domínio da Vida (o SRD a descreve lá)
  const features = fonte('Features').map((f) => (f.index === 'supreme-healing' ? { ...f, subclass: { index: 'life' } } : f))
  const porIndex = Object.fromEntries(features.map((f) => [f.index, f]))
  const traduzidas = Object.fromEntries(Object.values(CLASSES).flatMap(ler).map((t) => [t.index, t]))
  const sobram = [...Object.keys(traduzidas), ...Object.keys(EXTRAS)].filter((i) => !porIndex[i])
  if (sobram.length) throw new Error(`Não existem na fonte: ${sobram}`)

  // A mesma característica em outra classe ou em outro nível tem o mesmo texto em inglês
  const porTexto = {}
  for (const t of Object.values(traduzidas)) porTexto[porIndex[t.index].desc.join('\n')] ??= t
  const traducaoDe = (f) => traduzidas[f.index] ?? porTexto[f.desc.join('\n')]
  const opcoesUsadas = new Set()

  const usos = (u) => u && { base: 0, faixas: {}, atributo: null, vezesONivel: 0, curtoDesde: null, ...u }
  const efeitosEMagias = (x) => ({
    efeitos: x.efeitos ?? [], condicao: x.condicao ?? null, usos: usos(x.usos) ?? null,
    danoExtra: x.danoExtra ? { sempre: false, ...x.danoExtra } : null,
    magias: mudarValores(x.magias, (lista) => lista.map(daMagia)), aVontade: (x.aVontade ?? []).map(daMagia),
  })
  function opcao({ de, nome, descricao, ...resto }) {
    if (!de) return { codigo: slug(nome), nome, descricao: descricao ?? '', nivelMinimo: 1, exige: null, ...efeitosEMagias(resto) }
    const [f, t] = [porIndex[de], traduzidas[de]]
    if (!f || !t) throw new Error(`Opção sem fonte ou sem tradução: ${de}`)
    features.filter((x) => x.desc.join('\n') === f.desc.join('\n')).forEach((x) => opcoesUsadas.add(x.index))
    const pede = f.prerequisites ?? []
    const pacto = pede.find((p) => p.type === 'feature')?.feature.split('/').at(-1)
    return {
      codigo: slug(t.nome), nome: t.nome, descricao: texto(de, t.linhas, f.desc),
      nivelMinimo: pede.find((p) => p.type === 'level')?.level ?? 1,
      exige: pacto ? slug(traduzidas[pacto].nome) : null,
      ...efeitosEMagias(resto),
    }
  }
  const magia = { qualquerClasse: false, soTruques: false, contaNoLimite: false, arcano: false }
  const escolha = (e) => e && { tipo: e.tipo, quantas: e.quantas, opcoes: (e.opcoes ?? []).map(opcao), magia: e.magia ? { ...magia, ...e.magia } : null }

  function caracteristica(f) {
    const t = traducaoDe(f)
    const extra = EXTRAS[f.index] ?? {}
    return {
      codigo: slug(t.nome), nome: t.nome, original: f.index, nivel: f.level, descricao: texto(f.index, t.linhas, f.desc),
      exige: null, ativavel: extra.ativavel ?? false, ...efeitosEMagias(extra), escolha: escolha(extra.escolha) ?? null,
    }
  }

  /** A primeira vez de cada texto dentro da classe: as repetições em níveis maiores já estão na descrição. */
  function daLista(lista) {
    const vistos = new Set()
    return lista.filter((f) => {
      if (/ability-score-improvement/.test(f.index) || E_A_SUBCLASSE.test(f.index) || f.parent) return false
      if (DENTRO_DE_OUTRA[f.index]) return false
      const chave = f.desc.join('\n')
      if (vistos.has(chave)) return false
      vistos.add(chave)
      return true
    })
  }
  const semRepetir = (dono, lista) => {
    const codigos = lista.map((c) => c.codigo)
    if (new Set(codigos).size !== codigos.length) throw new Error(`${dono}: características com o mesmo nome (${codigos})`)
    return lista
  }

  // A Magia Gêmea é uma opção de Metamagia que a fonte esqueceu de marcar como tal
  const soltas = new Set(['metamagic-twinned-spell'])
  const faltam = features.filter((f) => !traducaoDe(f) && !/ability-score-improvement/.test(f.index)
    && !E_A_SUBCLASSE.test(f.index) && !DENTRO_DE_OUTRA[f.index] && !/^dragon-ancestor-/.test(f.index))
  if (faltam.length) throw new Error(`Falta traduzir: ${faltam.map((f) => f.index)}`)

  const classes = fonte('Classes').map((c) => {
    const codigo = CLASSES[c.index]
    const lista = daLista(features.filter((f) => f.class.index === c.index && !f.subclass && !soltas.has(f.index))).map(caracteristica)
    if (c.index === 'warlock') {
      lista.push({
        ...LIVRO_DAS_SOMBRAS, original: null, ativavel: false, ...efeitosEMagias({}), escolha: escolha(LIVRO_DAS_SOMBRAS.escolha),
      })
    }
    const [nomeDaSubclasse, subclasseNoNivel] = SUBCLASSES[c.index]
    return {
      codigo, nome: nomeDaClasse(codigo), original: c.index, efeitos: [],
      dados: { nomeDaSubclasse, subclasseNoNivel, caracteristicas: semRepetir(codigo, lista) },
    }
  })

  const nomes = Object.fromEntries(ler('subclasses').map((s) => [s.index, s]))
  const originais = fonte('Subclasses')
  conferir('subclasses', originais, nomes)
  const subclasses = originais.map((s) => {
    const { nome, linhas } = nomes[s.index]
    const lista = daLista(features.filter((f) => f.subclass?.index === s.index)).map(caracteristica)
    const doNivel = (filtro) => {
      const niveis = {}
      for (const { prerequisites, spell } of (s.spells ?? []).filter(filtro)) {
        const nivel = prerequisites.find((p) => p.type === 'level').index.split('-').at(-1)
        ;(niveis[nivel] ??= []).push(daMagia(spell.index))
      }
      return niveis
    }
    if (s.index === 'land') {
      const circulo = lista.find((c) => c.original === 'circle-spells-1')
      circulo.escolha = {
        tipo: 'OPCAO', quantas: { 3: 1 }, magia: null,
        opcoes: Object.entries(TERRAS).map(([terra, nomeDaTerra]) => ({
          ...opcao({ nome: nomeDaTerra }), magias: doNivel((x) => x.prerequisites.some((p) => p.index === `circle-of-the-land-${terra}`)),
        })),
      }
    }
    return {
      codigo: slug(nome), nome, original: s.index, efeitos: [],
      dados: {
        classe: CLASSES[s.class.index],
        descricao: texto(s.index, linhas, s.desc),
        caracteristicas: semRepetir(nome, lista),
        magias: s.index === 'land' ? {} : doNivel(() => true),
        // O patrono só aumenta a lista de onde o bruxo escolhe; os outros dão a magia sempre preparada
        soNaLista: s.class.index === 'warlock',
      },
    }
  })
  const semDono = features.filter((f) => f.parent && !opcoesUsadas.has(f.index) && !/^(circle-of-the-land|dragon-ancestor)-/.test(f.index))
  if (semDono.length) throw new Error(`Opções da fonte que ficaram de fora: ${semDono.map((f) => f.index)}`)

  gravar('classes', classes)
  gravar('subclasses', subclasses)
}
