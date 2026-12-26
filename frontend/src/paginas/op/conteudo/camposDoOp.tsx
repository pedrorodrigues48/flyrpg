// O que cada coisa do OP pergunta no formulário. A API confere tudo; aqui é só o que aparece.
import type { CatalogoDoOp, EfeitoDoOp } from '../../../api/op'
import type { TipoDoOp } from '../../../api/tipos'
import { daLista, emLista, opcoesDe, type Campo, type PropsDoEditor } from '../../../componentes/conteudo/campos'
import { ATRIBUTOS_DO_OP, categoria, ELEMENTOS } from '../nomes'
import { EditorDeAcoes, EditorDeResistencias } from './EditorDeAmeaca'
import { EditorDeEfeitosDoOp } from './EditorDeEfeitosDoOp'
import { EditorDeTrilha } from './EditorDeTrilha'

export const NOMES_DO_OP: Record<TipoDoOp, { singular: string; plural: string }> = {
  ORIGEM: { singular: 'origem', plural: 'Origens' }, PODER: { singular: 'poder', plural: 'Poderes' },
  TRILHA: { singular: 'trilha', plural: 'Trilhas' }, RITUAL: { singular: 'ritual', plural: 'Rituais' },
  ARMA: { singular: 'arma', plural: 'Armas' }, EQUIPAMENTO: { singular: 'item', plural: 'Itens' },
  AMEACA: { singular: 'ameaça', plural: 'Ameaças' },
}

const TEXTO = 10000
const LINHA = 200
const SIM_NAO = [{ valor: 'false', nome: 'Não' }, { valor: 'true', nome: 'Sim' }]
const descricao = (exemplo?: string): Campo => ({ chave: 'descricao', rotulo: 'Descrição', tipo: 'area', opcional: true, maximoDeLetras: TEXTO, exemplo })
const iguais = (nomes: string[]) => nomes.map((n) => ({ valor: n, nome: n }))
const deCodigo = (lista: { codigo: string; nome: string }[]) => lista.map((x) => ({ valor: x.codigo, nome: x.nome }))
const peso = (padrao: string): Campo[] => [
  { chave: 'espacos', rotulo: 'Espaços', tipo: 'numero', min: 0, max: 20, padrao, linha: 'peso' },
  { chave: 'categoria', rotulo: 'Categoria', tipo: 'numero', min: 0, max: 4, padrao: '0', linha: 'peso', dica: (v) => ` (${categoria(Number(v))})` },
]

export function camposDoOp(tipo: TipoDoOp, catalogo: CatalogoDoOp): Campo[] {
  const efeitos: Campo = {
    chave: 'efeitos', rotulo: 'O que muda na ficha', tipo: 'lista', opcional: true,
    editor: ({ valor, aoMudar }: PropsDoEditor) => (
      <EditorDeEfeitosDoOp efeitos={daLista<EfeitoDoOp>(valor)} aoMudar={(e) => aoMudar(emLista(e))} catalogo={catalogo} />
    ),
  }
  const danos = iguais(catalogo.danos.map((d) => d.nome))
  switch (tipo) {
    case 'ORIGEM':
      return [
        descricao('De onde a pessoa vem'),
        { chave: 'pericias', rotulo: 'Duas perícias (sem marcar, quem escolhe é a pessoa)', tipo: 'marcas', opcional: true, opcoes: deCodigo(catalogo.pericias) },
        { chave: 'poder.nome', rotulo: 'Poder da origem', tipo: 'texto', opcional: true, levaOGrupo: true, maximoDeLetras: 80 },
        { chave: 'poder.descricao', rotulo: 'O que o poder faz', tipo: 'area', opcional: true, maximoDeLetras: TEXTO, quando: (v) => !!v['poder.nome'] },
        efeitos,
      ]
    case 'PODER':
      return [
        { chave: 'tipo', rotulo: 'De onde vem', tipo: 'selecao', padrao: 'CLASSE', opcoes: [{ valor: 'CLASSE', nome: 'Da classe' }, { valor: 'PARANORMAL', nome: 'Do paranormal' }] },
        { chave: 'de', rotulo: 'Quem pode escolher (sem marcar, todos)', tipo: 'marcas', opcional: true, opcoes: deCodigo(catalogo.classes), quando: (v) => v.tipo === 'CLASSE' },
        { chave: 'de', rotulo: 'Elemento', tipo: 'marcas', opcional: true, opcoes: opcoesDe(ELEMENTOS), quando: (v) => v.tipo === 'PARANORMAL' },
        { chave: 'requisito', rotulo: 'O que pede (opcional)', tipo: 'texto', opcional: true, maximoDeLetras: LINHA, exemplo: 'Força 2, treinado em Luta, NEX 30%', linha: 'a' },
        { chave: 'custo', rotulo: 'Custo (opcional)', tipo: 'texto', opcional: true, maximoDeLetras: 60, exemplo: '2 PE', linha: 'a' },
        { ...descricao(), rotulo: 'O que faz' },
        efeitos,
      ]
    case 'TRILHA':
      return [
        { chave: 'classe', rotulo: 'Classe', tipo: 'selecao', padrao: 'COMBATENTE', opcoes: deCodigo(catalogo.classes) },
        descricao(),
        { chave: 'habilidades', rotulo: 'Habilidades', tipo: 'lista', opcional: true, editor: (p: PropsDoEditor) => <EditorDeTrilha {...p} catalogo={catalogo} /> },
      ]
    case 'RITUAL':
      return [
        { chave: 'elemento', rotulo: 'Elemento', tipo: 'selecao', padrao: 'CONHECIMENTO', linha: 'a', opcoes: opcoesDe(ELEMENTOS) },
        { chave: 'circulo', rotulo: 'Círculo', tipo: 'numero', min: 1, max: 4, padrao: '1', linha: 'a' },
        { chave: 'execucao', rotulo: 'Execução', tipo: 'texto', padrao: 'Padrão', maximoDeLetras: LINHA, linha: 'b' },
        { chave: 'alcance', rotulo: 'Alcance', tipo: 'texto', padrao: 'Curto', maximoDeLetras: LINHA, linha: 'b' },
        { chave: 'duracao', rotulo: 'Duração', tipo: 'texto', padrao: 'Cena', maximoDeLetras: LINHA, linha: 'b' },
        { chave: 'alvo', rotulo: 'Alvo ou área (opcional)', tipo: 'texto', opcional: true, maximoDeLetras: LINHA, exemplo: '1 pessoa', linha: 'c' },
        { chave: 'resistencia', rotulo: 'Resistência (opcional)', tipo: 'texto', opcional: true, maximoDeLetras: LINHA, exemplo: 'Vontade anula', linha: 'c' },
        { chave: 'dano.dados', rotulo: 'Dano (opcional)', tipo: 'texto', opcional: true, levaOGrupo: true, maximoDeLetras: 30, exemplo: '2d8', linha: 'd' },
        { chave: 'dano.tipo', rotulo: 'Tipo de dano', tipo: 'selecao', padrao: 'Conhecimento', linha: 'd', opcoes: danos, quando: (v) => !!v['dano.dados'] },
        { ...descricao(), rotulo: 'O que faz' },
        { chave: 'discente', rotulo: 'Forma discente: PE a mais (opcional)', tipo: 'numero', opcional: true, min: 0, max: 50, linha: 'e' },
        { chave: 'verdadeiro', rotulo: 'Forma verdadeira: PE a mais (opcional)', tipo: 'numero', opcional: true, min: 0, max: 50, linha: 'e' },
      ]
    case 'ARMA':
      return [
        { chave: 'uso', rotulo: 'Uso', tipo: 'selecao', padrao: 'CORPO_A_CORPO', linha: 'a', opcoes: [{ valor: 'CORPO_A_CORPO', nome: 'Corpo a corpo' }, { valor: 'DISPARO', nome: 'Disparo' }, { valor: 'FOGO', nome: 'Arma de fogo' }] },
        { chave: 'empunhadura', rotulo: 'Mãos', tipo: 'selecao', padrao: 'UMA_MAO', linha: 'a', opcoes: [{ valor: 'LEVE', nome: 'Leve' }, { valor: 'UMA_MAO', nome: 'Uma mão' }, { valor: 'DUAS_MAOS', nome: 'Duas mãos' }] },
        { chave: 'proficiencia', rotulo: 'Quem sabe usar', tipo: 'selecao', padrao: 'ARMAS_SIMPLES', linha: 'a', opcoes: deCodigo(catalogo.proficiencias.filter((p) => ['ARMAS_SIMPLES', 'ARMAS_TATICAS', 'ARMAS_PESADAS'].includes(p.codigo))) },
        { chave: 'dano', rotulo: 'Dano', tipo: 'texto', padrao: '1d6', maximoDeLetras: 6, linha: 'b' },
        { chave: 'tipoDeDano', rotulo: 'Tipo de dano', tipo: 'selecao', padrao: 'Corte', opcoes: danos, linha: 'b' },
        { chave: 'margem', rotulo: 'Crítico a partir de', tipo: 'numero', min: 2, max: 20, padrao: '20', linha: 'b' },
        { chave: 'multiplicador', rotulo: 'Crítico vezes', tipo: 'numero', min: 2, max: 10, padrao: '2', linha: 'b' },
        ...peso('1'),
        { chave: 'alcance', rotulo: 'Alcance (opcional)', tipo: 'texto', opcional: true, maximoDeLetras: LINHA, exemplo: 'Curto', linha: 'peso' },
        { chave: 'danoComDuasMaos', rotulo: 'Dano com as duas mãos (opcional)', tipo: 'texto', opcional: true, maximoDeLetras: 6, mais: true, linha: 'c' },
        { chave: 'municao', rotulo: 'Munição (opcional)', tipo: 'texto', opcional: true, maximoDeLetras: LINHA, mais: true, linha: 'c' },
        { chave: 'agil', rotulo: 'Ágil: ataca com Agilidade', tipo: 'simNao', padrao: 'false', opcoes: SIM_NAO, mais: true, linha: 'd' },
        { chave: 'arremesso', rotulo: 'Dá para arremessar', tipo: 'simNao', padrao: 'false', opcoes: SIM_NAO, mais: true, linha: 'd' },
      ]
    case 'EQUIPAMENTO':
      return [
        {
          chave: 'tipo', rotulo: 'O que é', tipo: 'selecao', padrao: 'OPERACIONAL',
          opcoes: [
            { valor: 'OPERACIONAL', nome: 'Item operacional' }, { valor: 'ACESSORIO', nome: 'Acessório' }, { valor: 'PROTECAO_LEVE', nome: 'Proteção leve' },
            { valor: 'PROTECAO_PESADA', nome: 'Proteção pesada' }, { valor: 'ESCUDO', nome: 'Escudo' }, { valor: 'MUNICAO', nome: 'Munição' },
            { valor: 'EXPLOSIVO', nome: 'Explosivo' }, { valor: 'PARANORMAL', nome: 'Item paranormal' },
          ],
        },
        ...peso('1'),
        descricao(),
        efeitos,
      ]
    case 'AMEACA':
      return [
        { chave: 'tipo', rotulo: 'O que é', tipo: 'selecao', padrao: 'CRIATURA', linha: 'a', opcoes: [{ valor: 'CRIATURA', nome: 'Criatura' }, { valor: 'PESSOA', nome: 'Pessoa' }, { valor: 'ANIMAL', nome: 'Animal' }] },
        { chave: 'elemento', rotulo: 'Elemento', tipo: 'selecao', opcional: true, linha: 'a', opcoes: [{ valor: '', nome: 'Nenhum' }, ...opcoesDe(ELEMENTOS)] },
        { chave: 'tamanho', rotulo: 'Tamanho', tipo: 'selecao', padrao: 'MEDIO', linha: 'a', opcoes: deCodigo(catalogo.tamanhos) },
        { chave: 'vd', rotulo: 'VD', tipo: 'numero', min: 0, max: 999, padrao: '20', linha: 'b' },
        { chave: 'defesa', rotulo: 'Defesa', tipo: 'numero', min: 0, max: 99, padrao: '10', linha: 'b' },
        { chave: 'pv', rotulo: 'PV', tipo: 'numero', min: 1, max: 9999, padrao: '10', linha: 'b' },
        { chave: 'deslocamento', rotulo: 'Deslocamento (m)', tipo: 'numero', min: 0, max: 200, passo: 1.5, padrao: '9', linha: 'b' },
        ...ATRIBUTOS_DO_OP.map((a): Campo => ({ chave: `atributos.${a.chave}`, rotulo: a.nome, tipo: 'numero', min: 0, max: 20, padrao: '1', linha: 'cinco' })),
        { chave: 'acoes', rotulo: 'Ações', tipo: 'lista', opcional: true, editor: (p: PropsDoEditor) => <EditorDeAcoes {...p} catalogo={catalogo} /> },
        descricao(),
        ...['INICIATIVA', 'PERCEPCAO', 'FORTITUDE', 'REFLEXOS', 'VONTADE'].map((p): Campo => ({
          chave: `pericias.${p}`, rotulo: `${catalogo.pericias.find((x) => x.codigo === p)?.nome}: bônus`, tipo: 'numero', opcional: true, min: -50, max: 99, linha: 'pericias', mais: true,
        })),
        { chave: 'defesas', rotulo: 'Resistências', tipo: 'lista', opcional: true, mais: true, editor: (p: PropsDoEditor) => <EditorDeResistencias {...p} catalogo={catalogo} /> },
        { chave: 'presenca.dt', rotulo: 'Susto ao ver: DT de Vontade (opcional)', tipo: 'numero', opcional: true, levaOGrupo: true, min: 1, max: 99, mais: true, linha: 'susto' },
        { chave: 'presenca.dano', rotulo: 'Sanidade que se perde', tipo: 'texto', padrao: '1d6', maximoDeLetras: 30, mais: true, linha: 'susto', quando: (v) => !!v['presenca.dt'] },
        { chave: 'presenca.nexImune', rotulo: 'NEX que não se abala (opcional)', tipo: 'numero', opcional: true, min: 5, max: 99, mais: true, linha: 'susto', quando: (v) => !!v['presenca.dt'] },
      ]
  }
}
