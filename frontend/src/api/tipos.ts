// Os formatos que a API do FlyRPG devolve e recebe. Espelham os DTOs do Java.
import type { Ameaca, ArmaDoAgente, ItemDoAgente, OrigemDoAgente, PoderDoAgente, Ritual, TrilhaDoAgente } from './op'

export type Atributo = 'FORCA' | 'DESTREZA' | 'CONSTITUICAO' | 'INTELIGENCIA' | 'SABEDORIA' | 'CARISMA'

export type Pericia =
  | 'ACROBACIA' | 'ARCANISMO' | 'ATLETISMO' | 'ATUACAO' | 'ENGANACAO' | 'FURTIVIDADE'
  | 'HISTORIA' | 'INTIMIDACAO' | 'INTUICAO' | 'INVESTIGACAO' | 'LIDAR_COM_ANIMAIS' | 'MEDICINA'
  | 'NATUREZA' | 'PERCEPCAO' | 'PERSUASAO' | 'PRESTIDIGITACAO' | 'RELIGIAO' | 'SOBREVIVENCIA'

export type Condicao =
  | 'AGARRADO' | 'AMEDRONTADO' | 'ATORDOADO' | 'CAIDO' | 'CEGO' | 'CONTIDO' | 'ENFEITICADO'
  | 'ENVENENADO' | 'INCAPACITADO' | 'INCONSCIENTE' | 'INVISIVEL' | 'PARALISADO' | 'PETRIFICADO' | 'SURDO'

/** Os dois últimos são do OP: vários d20, e vale o maior ou o menor. */
export type Modo = 'NORMAL' | 'VANTAGEM' | 'DESVANTAGEM' | 'FICA_O_MAIOR' | 'FICA_O_MENOR'
export type MetodoDeAtributos = 'VALORES_PADRAO' | 'COMPRA_DE_PONTOS' | 'ROLAGEM'
export type MetodoDePv = 'MEDIA' | 'ROLAGEM'
export type UnidadeDePeso = 'KG' | 'LB'
export type Moeda = 'PC' | 'PP' | 'PE' | 'PO' | 'PL'
export type CategoriaDeItem = 'EQUIPAMENTO' | 'ARMA' | 'MUNICAO' | 'ARMADURA' | 'PROPRIO'
export type EstadoDeCarga =
  | 'LIVRE' | 'SOBRECARREGADO' | 'MUITO_SOBRECARREGADO' | 'ACIMA_DA_CAPACIDADE' | 'PESADO_DEMAIS'

export type Atributos = {
  forca: number
  destreza: number
  constituicao: number
  inteligencia: number
  sabedoria: number
  carisma: number
}

// Conta
export type Conta = { id: number; email: string; nome: string }
/** O que acontece se a pessoa apagar a conta. */
export type OQueSome = {
  personagens: string[]
  mesasSoMinhas: string[]
  /** Enquanto houver uma destas, a conta não é apagada. */
  mesasComOutros: { id: number; nome: string; jogadores: number }[]
  mesasOndeJogo: string[]
  conteudos: number
}

export type TokenDeAcesso = { token: string; tipo: string; expiraEmSegundos: number }

// Compêndio
export type Opcao = { codigo: string; nome: string }
export type Raca = {
  codigo: string
  nome: string
  tamanho: 'PEQUENO' | 'MEDIO'
  deslocamento: number
  bonusDeAtributo: Partial<Record<Atributo, number>>
  atributosAEscolher: number
  atributosProibidosNaEscolha: Atributo[]
  pericias: Pericia[]
  periciasAEscolher: number
  pvExtraPorNivel: number
  semPenalidadeDeArmaduraPesada: boolean
  /** Códigos das armas em que ela dá treino. */
  armas: string[]
  criticoExtra: boolean
  descricao: string
  usos: UsosDaRegra | null
  ativavel: boolean
}
export type Classe = {
  codigo: string
  nome: string
  dadoDeVida: number
  salvaguardas: Atributo[]
  periciasAEscolher: number
  opcoesDePericia: Pericia[]
}
export type Antecedente = { codigo: string; nome: string; pericias: Pericia[]; descricao: string; usos: UsosDaRegra | null; ativavel: boolean }
export type Preco = { quantidade: number; moeda: Moeda }
export type Armadura = {
  codigo: string
  nome: string
  tipo: 'LEVE' | 'MEDIA' | 'PESADA' | 'ESCUDO'
  caBase: number
  forcaMinima: number
  desvantagemEmFurtividade: boolean
  peso: number
}

// Conteúdo: o SRD junto com o que as pessoas criam
export type TipoDeConteudo = 'RACA' | 'CLASSE' | 'SUBCLASSE' | 'ANTECEDENTE' | 'MAGIA' | 'ITEM' | 'MONSTRO' | 'TALENTO' | TipoDoOp
/** O que se cria no OP: o formato de cada um está em api/op.ts. */
export type TipoDoOp = 'ORIGEM' | 'PODER' | 'TRILHA' | 'RITUAL' | 'ARMA' | 'EQUIPAMENTO' | 'AMEACA'
/** Do SRD, meu, ou de outra pessoa numa campanha minha. */
export type OrigemDoConteudo = 'SRD' | 'MEU' | 'CAMPANHA'
export type TipoDeEfeito =
  | 'ATRIBUTO' | 'CA' | 'ATAQUE' | 'DANO' | 'SALVAGUARDA' | 'PERICIA' | 'PV' | 'DESLOCAMENTO' | 'RESISTENCIA'
  | 'USOS_POR_DESCANSO' | 'MAGIA_CONCEDIDA' | 'ATRIBUTO_MINIMO' | 'CA_BASE' | 'ATAQUE_DE_MAGIA' | 'CD_DE_MAGIA' | 'INICIATIVA'
  | 'PROFICIENCIA' | 'PV_POR_NIVEL' | 'ATRIBUTO_ATE_24' | 'PROFICIENCIA_EM_PERICIA' | 'PROFICIENCIA_EM_SALVAGUARDA'
  | 'MEIA_PROFICIENCIA' | 'SALVAGUARDAS_COM_ATRIBUTO' | 'CRITICO' | 'MODIFICADOR_NA_SEGUNDA_MAO'
export type Efeito = { tipo: TipoDeEfeito; alvo: string | null; valor: number | null }
export type PropriedadeDeArma =
  | 'ACUIDADE' | 'ALCANCE' | 'ARREMESSO' | 'DUAS_MAOS' | 'ESPECIAL' | 'LEVE' | 'MUNICAO' | 'PESADA' | 'RECARGA' | 'VERSATIL'
export type TipoDeDano =
  | 'ACIDO' | 'CONCUSSAO' | 'CORTANTE' | 'ELETRICO' | 'ENERGIA' | 'FOGO' | 'FRIO' | 'NECROTICO' | 'PERFURANTE' | 'PSIQUICO'
  | 'RADIANTE' | 'TROVEJANTE' | 'VENENO'
/** A parte de arma de um item. Alcances em pés. */
export type Arma = {
  categoria: 'SIMPLES' | 'MARCIAL'
  aDistancia: boolean
  dano: string | null
  danoVersatil: string | null
  tipoDeDano: TipoDeDano | null
  propriedades: PropriedadeDeArma[]
  alcance: number | null
  alcanceLongo: number | null
  especial: string | null
}
export type GrupoDeItem =
  | 'ARMA' | 'ARMADURA' | 'MUNICAO' | 'AVENTURA' | 'PACOTE' | 'FERRAMENTA' | 'FOCO' | 'INSTRUMENTO' | 'JOGO' | 'MONTARIA'
  | 'VEICULO' | 'EMBARCACAO' | 'MAGICO'
export type TipoDeArmadura = 'LEVE' | 'MEDIA' | 'PESADA' | 'ESCUDO'
export type ArmaduraDoItem = { tipo: TipoDeArmadura; caBase: number; forcaMinima: number; desvantagemEmFurtividade: boolean }
export type Raridade = 'COMUM' | 'INCOMUM' | 'RARO' | 'MUITO_RARO' | 'LENDARIO' | 'ARTEFATO' | 'VARIA'
export type TipoMagico =
  | 'ARMA' | 'ARMADURA' | 'MUNICAO' | 'MARAVILHOSO' | 'POCAO' | 'ANEL' | 'BASTAO' | 'PERGAMINHO' | 'CAJADO' | 'VARINHA'
export type Sintonia = { quem: string | null; classes: string[]; raca: string | null }
export type ItemMagico = {
  tipo: TipoMagico | null
  raridade: Raridade
  sintonia: Sintonia | null
  /** Os códigos das armas ou armaduras entre as quais se escolhe: a "Arma +1" pode ser qualquer uma. */
  bases: string[]
  /** As versões de uma família de itens. Só as versões entram no inventário. */
  variantes: string[]
  /** "recarga": o que volta ao amanhecer ("1d6+1"), TODAS, ou null se não volta sozinho. */
  cargas?: { total: number; recarga: string | null } | null
  /** O que rola para quem bebe a poção. */
  cura?: string | null
}
export type DadosDeItem = {
  categoria: CategoriaDeItem
  pesoEmLibras: number
  pesoEmQuilos: number
  preco: Preco | null
  arma?: Arma | null
  grupo?: GrupoDeItem | null
  descricao?: string | null
  armadura?: ArmaduraDoItem | null
  conteudo?: { codigo: string; quantidade: number }[]
  /** O deslocamento vem em pés, por rodada; os barcos usam milhas por hora. */
  transporte?: { deslocamentoEmPes: number | null; milhasPorHora: number | null; cargaEmLibras: number | null } | null
  magico?: ItemMagico | null
}
export type DadosDeMonstro = Omit<Monstro, 'codigo' | 'id' | 'conteudoId' | 'proprio' | 'origem' | 'nome' | 'fonte'>
/** O formato de "dados" de cada tipo que as telas já usam. */
export type QuandoDoExtra = 'ARMA' | 'CORPO_A_CORPO' | 'FURTIVO'
/** Faixas: nível → quantos. -1 é sem limite. */
export type UsosDaRegra = {
  base: number; faixas: Record<string, number>; atributo: Atributo | null; vezesONivel: number
  curtoDesde: number | null; descanso: 'CURTO' | 'LONGO'
}
/** Uma característica como as regras guardam. O formulário edita o simples e leva o resto junto. */
export type RegraDeCaracteristica = {
  codigo: string | null
  nome: string
  nivel: number
  descricao: string
  efeitos: { nivel: number; efeitos: Efeito[] }[]
  usos: UsosDaRegra | null
  ativavel?: boolean
  danoExtra: { quando: QuandoDoExtra; tipo: TipoDeDano | null; dados: Record<string, string>; sempre: boolean } | null
}
export type DadosDeSubclasse = {
  classe: string; descricao: string; caracteristicas: RegraDeCaracteristica[]; magias: Record<string, string[]>; soNaLista: boolean
}
export type DadosDeTalento = {
  descricao: string; minimos: Partial<Record<Atributo, number>>; conjura: boolean
  usos: UsosDaRegra | null; ativavel: boolean
  /** "FOR 13, conjurar uma magia", ou vazio. */
  preRequisitos: string
}
/** "ensina" são os idiomas e as ferramentas, já escritos. */
export type DadosDeRaca = Omit<Raca, 'codigo' | 'nome'> & { ensina: string }
export type DadosDeAntecedente = Omit<Antecedente, 'codigo' | 'nome'> & { ensina: string }
export type DadosPorTipo = {
  ITEM: DadosDeItem; MONSTRO: DadosDeMonstro; MAGIA: DadosDeMagia; SUBCLASSE: DadosDeSubclasse; TALENTO: DadosDeTalento
  RACA: DadosDeRaca; ANTECEDENTE: DadosDeAntecedente
}
export type Conteudo<D> = {
  id: number
  tipo: TipoDeConteudo
  codigo: string
  nome: string
  origem: OrigemDoConteudo
  fonte: string
  dados: D
  efeitos: Efeito[]
}
/** PENDENTE: a mesa ainda não vê, falta o mestre aprovar. */
export type SituacaoNaCampanha = 'PENDENTE' | 'APROVADO'
/** Uma campanha minha e como está o meu conteúdo nela; null é não liberado. */
export type CampanhaDoConteudo = { campanhaId: number; campanha: string; souMestre: boolean; situacao: SituacaoNaCampanha | null }
type DadosDoOp = {
  ORIGEM: OrigemDoAgente; PODER: PoderDoAgente; TRILHA: TrilhaDoAgente; RITUAL: Ritual; ARMA: ArmaDoAgente; EQUIPAMENTO: ItemDoAgente; AMEACA: Ameaca
}
type DeCadaTipo<D> = { [T in keyof D & TipoDeConteudo]: Conteudo<D[T]> & { tipo: T } }[keyof D & TipoDeConteudo]
/** Qualquer conteúdo, de qualquer sistema: o tipo diz o formato dos dados. */
export type QualquerConteudo = DeCadaTipo<DadosPorTipo> | DeCadaTipo<DadosDoOp>
/** Um campo que mudou. "antes" vazio: não existia; "depois" vazio: foi tirado. */
export type Mudanca = { campo: string; antes: string; depois: string }
/** "mudancas": o que o dono editou depois de o mestre aprovar. */
export type ConteudoDaCampanha = { conteudo: QualquerConteudo; dono: string; situacao: SituacaoNaCampanha; mudancas: Mudanca[] }
export type ArquivoDeConteudo = { formato: string; versao: number; conteudos: { nome: string }[] }
export type Importacao = { criados: { id: number; nome: string }[]; jaTinha: string[] }
export type PedidoDeConteudo = { nome: string; fonte: string; dados: Record<string, unknown>; efeitos: Efeito[] }

// Personagem
export type Referencia = { codigo: string; nome: string }
/** O sistema de RPG: decide as regras e o tema visual da tela. */
export type Sistema = 'DND_5E' | 'OP'
/** Um sistema na tela de escolha, com o que a pessoa já tem nele. */
export type SistemaNaEscolha = { sistema: Sistema; nome: string; personagens: number; campanhas: number }
export type Personagem = {
  id: number
  sistema: Sistema
  nome: string
  raca: Referencia
  classe: Referencia
  /** "Guerreiro" ou "Guerreiro 3 / Mago 2". */
  nomeDasClasses: string
  classes: { codigo: string; nome: string; nivel: number }[]
  antecedente: Referencia
  nivel: number
  atributos: Atributos
  pericias: Pericia[]
  pvAtual: number
}
/** O que a primeira tela mostra além da lista: vem pronto da API, só do que é de quem pediu. */
export type Inicio = {
  personagens: {
    personagemId: number
    pvMaximo: number
    faixa: FaixaDePv
    temRetrato: boolean
    campanhas: { id: number; nome: string }[]
  }[]
  continuar: {
    campanhaId: number
    nome: string
    sistema: Sistema
    meuPapel: Papel
    personagem: string | null
    proxima: { id: number; titulo: string; agendadaPara: string } | null
  } | null
}
export type PersonagemPronto = { codigo: string; nome: string; raca: string; classe: string; resumo: string }
/** Os avisos dizem o que não veio como estava e precisa ser escolhido de novo. */
export type PersonagemImportado = { personagem: Personagem; conteudosNovos: string[]; avisos: string[] }
export type PedidoDePersonagem = {
  nome: string
  raca: string
  classe: string
  antecedente: string
  metodo: MetodoDeAtributos
  atributos: Atributos
  rolagemDeAtributosId?: number
  periciasDaClasse: Pericia[]
  periciasDaRaca: Pericia[]
  atributosDaRaca: Atributo[]
  /** Sem isto, o personagem começa de mochila vazia. */
  equipamento?: { classe: EscolhaDeEquipamento[]; antecedente: EscolhaDeEquipamento[] }
}
export type PedidoDePrevia = {
  raca?: string
  classe?: string
  antecedente?: string
  atributos: Partial<Atributos>
  pericias: Pericia[]
  atributosDaRaca: Atributo[]
}
/** A ficha de quem ainda está sendo criado: o que não dá para saber vem null ou não vem. */
export type Previa = {
  bonusDaRaca: Partial<Record<Atributo, number>>
  atributos: Partial<Record<Atributo, { valor: number; modificador: number; teste: number }>>
  numeros: { pvMaximo: number; classeDeArmadura: number; iniciativa: number; percepcaoPassiva: number; bonusDeProficiencia: number } | null
  deslocamento: number | null
  salvaguardas: Atributo[]
  pericias: { pericia: Pericia; valor: number | null }[]
  ganhos: string[]
}
type ItemContado = { codigo: string; quantidade: number }
export type OpcaoDeEquipamento = {
  itens: ItemContado[]
  livre: { quantidade: number; nome: string; codigos: string[] } | null
  seSouberUsar: boolean
}
export type EquipamentoInicial = { itens: ItemContado[]; po: number; escolhas: OpcaoDeEquipamento[][] }
export type EscolhaDeEquipamento = { opcao: number; livres: string[] }
export type ValorRolado = { dados: number[]; descartado: number; valor: number }
export type RolagemDeAtributos = { id: number; valores: number[]; detalhes: ValorRolado[] }

export type Bonus = { valor: number; proficiente: boolean; especialista: boolean }
export type Ficha = {
  nivel: number
  bonusDeProficiencia: number
  atributos: Record<Atributo, { valor: number; modificador: number; teste: number }>
  salvaguardas: Record<Atributo, Bonus>
  pericias: Record<Pericia, Bonus>
  percepcaoPassiva: number
  iniciativa: number
  classeDeArmadura: number
  pvMaximo: number
  deslocamento: number
  desvantagemEmFurtividade: boolean
  resistencias: TipoDeDano[]
}
export type ProximoNivel = { nivel: number; daAumentoDeAtributo: boolean; ganhos: string[] }
export type FichaCompleta = { personagem: Personagem; ficha: Ficha; proximoNivel: ProximoNivel | null }
export type SubidaDeNivel = {
  personagem: Personagem
  nivel: number
  pvDoDado: number
  pvGanhos: number
  pvMaximoAntes: number
  pvMaximoDepois: number
  bonusDeProficiencia: number
  proficienciaSubiu: boolean
  ganhos: string[]
}

export type Avanco = 'MARCOS' | 'XP'
export type OpcaoDeNivel = {
  codigo: string
  nome: string
  dadoDeVida: number
  nivelNaClasse: number
  nova: boolean
  daAumentoDeAtributo: boolean
  ganhos: string[]
  periciasAEscolher: number
  opcoesDePericia: Referencia[]
  /** Por que não pode entrar nesta classe; vazio se pode. */
  motivos: string[]
}
export type Nivel = {
  nivel: number
  avanco: Avanco
  xp: number
  xpDoProximo: number | null
  podeSubir: boolean
  podeDesfazer: boolean
  opcoes: OpcaoDeNivel[]
}
export type PedidoDeSubida = {
  metodoDePv: MetodoDePv
  classe: string
  aumento?: Partial<Record<Atributo, number>>
  talento?: string
  pericias?: string[]
}

// Idiomas e ferramentas
/** de: de onde veio ("Anão da Colina"); null no que a pessoa escolheu. */
export type Saber = { codigo: string; nome: string; de: string | null }
export type OpcaoDeSaber = { codigo: string; nome: string; grupo: string | null; sugerida: boolean }
export type Saberes = {
  idiomas: Saber[]
  idiomasFaltando: number
  opcoesDeIdioma: OpcaoDeSaber[]
  ferramentas: (Saber & { especialista: boolean; testes: Record<Atributo, number> })[]
  ferramentasFaltando: number
  opcoesDeFerramenta: OpcaoDeSaber[]
}

// Dados
export type DadoRolado = { faces: number; valor: number; sinal: number; descartado: boolean }
export type Rolagem = {
  id: number
  personagemId: number | null
  descricao: string | null
  expressao: string
  modo: Modo
  dados: DadoRolado[]
  bonus: number
  total: number
  vinteNatural: boolean
  umNatural: boolean
  criadoEm: string
}

// Ataques
export type JeitoDeAtacar = 'CORPO_A_CORPO' | 'DUAS_MAOS' | 'ARREMESSO' | 'DISPARO'
export type FormaDeAtaque = {
  jeito: JeitoDeAtacar
  atributo: Atributo
  bonus: number
  /** Já com o bônus: "1d8+3". null se a arma não causa dano. */
  dano: string | null
  danoCritico: string | null
  danoSegundaMao: string | null
  danoCriticoSegundaMao: string | null
  tipoDeDano: TipoDeDano | null
  alcance: number
  alcanceLongo: number | null
}
export type Ataque = {
  codigo: string
  nome: string
  proficiente: boolean
  modo: Modo
  segundaMao: boolean
  propriedades: string[]
  especial: string | null
  avisos: string[]
  formas: FormaDeAtaque[]
  criticoEm: number
  /** Danos a mais que cabem nesta arma. Os que não são de sempre, a pessoa marca. */
  extras: { chave: string; nome: string; dados: string; tipo: TipoDeDano | null; sempre: boolean; jeitos: JeitoDeAtacar[] }[]
  /** Em quais jeitos de atacar cabe a Destruição Divina. */
  jeitosDaDestruicao: JeitoDeAtacar[]
}
export type Ataques = { porAcao: number; modo: Modo; incapacitado: boolean; ataques: Ataque[]
  /** Os espaços que o Paladino ainda tem para gastar depois de acertar; null para quem não tem a característica. */
  destruicaoDivina: { circulo: number; dePacto: boolean; disponiveis: number; dano: string }[] | null
}
export type PedidoDeAtaque = { jeito: JeitoDeAtacar; modo: Modo; segundaMao?: boolean; longe?: boolean; extras?: string[] }
export type AtaqueRolado = {
  nome: string
  ataque: Rolagem
  dano: Rolagem | null
  danoTotal: number | null
  tipoDeDano: TipoDeDano | null
  critico: boolean
  extras: { nome: string; rolagem: Rolagem | null; total: number; tipo: TipoDeDano | null }[]
  /** O dano da arma com os extras. */
  soma: number | null
}

/** Uma linha do histórico compartilhado da campanha. */
export type RolagemNaMesa = { quem: string; personagem: string | null; secreta: boolean; rolagem: Rolagem }

// Inventário
export type Bolsa = { pc: number; pp: number; pe: number; po: number; pl: number }
export type LinhaDoInventario = {
  codigo: string
  nome: string
  categoria: CategoriaDeItem
  quantidade: number
  pesoUnitario: number
  pesoTotal: number
  /** Vestido, empunhado ou carregado do jeito que ele pede. */
  vestido: boolean
  /** Pôr em uso muda alguma coisa na ficha. */
  usavel: boolean
  sintonizado: boolean
  grupo: GrupoDeItem | null
  descricao: string | null
  magico: ItemMagico | null
  efeitos: Efeito[]
  /** Tem itens dentro, para tirar. */
  pacote: boolean
  cargas: { restantes: number; total: number; recarga: string | null } | null
}
/** "pvRecuperados" pode ser menos do que rolou: o PV não passa do máximo. */
export type PocaoBebida = { nome: string; rolagem: Rolagem | null; pvRecuperados: number; inventario: Inventario }
/** "avisos": quem ficou sem alguma parte, e por quê. */
export type Recompensa = { entregas: EntregaDeTesouro[]; avisos: string[] }
export type PedidoDeRecompensa = { membros: number[]; xp: number; inspiracao: boolean; descricao: string }
export type Inventario = {
  itens: LinhaDoInventario[]
  bolsa: Bolsa
  valorEmPc: number
  unidade: UnidadeDePeso
  peso: { valor: number; texto: string }
  carga: {
    estado: EstadoDeCarga
    capacidade: number
    limiteDeEmpurrar: number
    cabeAinda: number
    deslocamento: number
    desvantagem: boolean
    regraVariante: boolean
  }
  armaduraVestida: string | null
  escudo: boolean
  sintonias: { usadas: number; maximo: number }
}

// Magias
export type EscolaDeMagia =
  | 'ABJURACAO' | 'ADIVINHACAO' | 'CONJURACAO' | 'ENCANTAMENTO' | 'EVOCACAO' | 'ILUSAO' | 'NECROMANCIA' | 'TRANSMUTACAO'
export type Salvaguarda = { atributo: Atributo; aoPassar: 'METADE' | 'NADA' | 'OUTRO' }
export type OQueRola = 'DANO' | 'CURA' | 'PV_TEMPORARIOS' | 'PV_MAXIMOS' | 'PV_AFETADOS'
/** O que toda magia mostra para ler, no compêndio e na ficha. A área vem em pés. */
export type TextoDeMagia = {
  circulo: number
  escola: EscolaDeMagia
  concentracao: boolean
  ritual: boolean
  tempo: string | null
  alcance: string | null
  duracao: string | null
  componentes: string | null
  material: string | null
  descricao: string
  emCirculosMaiores: string | null
  ataque: 'CORPO_A_CORPO' | 'A_DISTANCIA' | null
  salvaguarda: Salvaguarda | null
  area: { forma: 'ESFERA' | 'CUBO' | 'CONE' | 'LINHA' | 'CILINDRO'; tamanho: number } | null
  rolaDepois: boolean
}
export type DadosDeMagia = TextoDeMagia & {
  classes: string[]
  rolagens: { oQue: OQueRola; dados: string; aMais: string | null; aCada: number; somaAtributo: boolean; tipo: TipoDeDano | null }[]
  projeteis: { base: number; aMais: number } | null
}
/** O que a magia rola num círculo, já com as contas do personagem. */
export type FormaDeMagia = {
  circulo: number
  vezes: number
  rolagens: { oQue: OQueRola; dados: string; tipo: TipoDeDano | null }[]
}
export type MagiaConhecida = TextoDeMagia & { codigo: string; nome: string; formas: FormaDeMagia[] }
export type Magias = {
  /** As classes dele que conjuram; esta lista é a de uma delas. */
  classes: Referencia[]
  classe: string
  atributo: Atributo
  cd: number
  bonusDeAtaque: number
  prepara: boolean
  limiteDeTruques: number
  limiteDeMagias: number
  truques: MagiaConhecida[]
  magias: MagiaConhecida[]
  /** Vêm das características e não contam no limite. */
  sempre: MagiaConhecida[]
  /** Códigos das que saem sem gastar espaço, pedindo círculo 0. */
  semEspaco: string[]
  /** Códigos que a subclasse põe na lista da classe. */
  naLista: string[]
  espacos: { circulo: number; maximo: number; disponiveis: number }[]
  dePacto: boolean
  /** Os espaços de pacto de quem também tem os comuns. */
  pacto: { circulo: number; maximo: number; disponiveis: number } | null
  circuloMaximo: number
  concentrandoEm: MagiaConhecida | null
}
export type MagiaRolada = {
  codigo: string
  nome: string
  cd: number | null
  salvaguarda: Salvaguarda | null
  golpes: {
    ataque: Rolagem | null
    critico: boolean
    /** Sem rolagem, o valor é fixo. "metade" só vem quando passar na salvaguarda corta o dano ao meio. */
    valores: { oQue: OQueRola; tipo: TipoDeDano | null; rolagem: Rolagem | null; total: number; metade: number | null }[]
  }[]
}
export type Conjuracao = {
  magias: Magias
  circuloGasto: number
  concentracaoEncerrada: Referencia | null
  rolada: MagiaRolada | null
}

// Características
export type ContadorDeUso = {
  chave: string
  nome: string
  /** null: sem limite. */
  total: number | null
  restantes: number | null
  pontos: boolean
  descanso: 'CURTO' | 'LONGO'
  ativavel: boolean
  ativa: boolean
}
export type Caracteristica = {
  chave: string
  nome: string
  nivel: number
  descricao: string
  daSubclasse: boolean
  contadores: ContadorDeUso[]
  escolha: {
    tipo: 'OPCAO' | 'PERICIA' | 'ESPECIALIZACAO' | 'MAGIA'; quantas: number; faltam: number
    escolhidas: { codigo: string; nome: string; descricao: string }[]
  } | null
}
export type CaracteristicasDaClasse = {
  classe: Referencia
  nivel: number
  nomeDaSubclasse: string
  subclasseNoNivel: number
  subclasse: { codigo: string; nome: string; descricao: string } | null
  escolherSubclasse: boolean
  caracteristicas: Caracteristica[]
}
export type Caracteristicas = {
  classes: CaracteristicasDaClasse[]
  talentos: Caracteristica[]
  /** O que a raça e o antecedente criados por alguém fazem. */
  daOrigem: Caracteristica[]
  pendencias: string[]
  foraDaConta: string[]
}
export type OpcoesDaCaracteristica = {
  chave: string
  nome: string
  quantas: number
  opcoes: { codigo: string; nome: string; descricao: string; circulo: number | null; escolhida: boolean; motivo: string | null }[]
}

// Estado (PV, condições, descansos)
export type Estado = {
  pv: {
    atual: number
    maximo: number
    temporarios: number
    caido: boolean
    estavel: boolean
    morto: boolean
    sucessosContraMorte: number
    falhasContraMorte: number
  }
  /** Um por tamanho de dado: quem tem mais de uma classe pode ter dois. */
  dadosDeVida: { faces: number; total: number; disponiveis: number }[]
  condicoes: { codigo: Condicao; nome: string }[]
  exaustao: number
  incapacitado: boolean
  deslocamento: number
  modos: {
    ataques: Modo
    testes: Modo
    ataquesContraDePerto: Modo
    ataquesContraDeLonge: Modo
    acertoDePertoViraCritico: boolean
  }
  inspiracao: boolean
}
export type ResultadoDoDano = {
  estado: Estado
  salvaguardaDeConcentracao: Rolagem | null
  concentracaoEncerrada: Referencia | null
}
export type TesteContraMorte = { estado: Estado; rolagem: Rolagem }
export type DescansoCurto = { estado: Estado; rolagens: number[]; pvRecuperados: number }

// Diário
export type Anotacao = { id: number; titulo: string; texto: string; criadoEm: string; atualizadoEm: string }

// Campanhas
export type Papel = 'MESTRE' | 'JOGADOR'
export type ResumoDeCampanha = {
  id: number
  nome: string
  sistema: Sistema
  meuPapel: Papel
  mestre: string
  jogadores: number
}
export type FaixaDePv = 'CHEIO' | 'BAIXO' | 'CRITICO' | 'CAIDO' | 'MORTO'
/** Os números só chegam para o mestre e para o dono do personagem; para os outros vêm null. */
export type PvNaMesa = { faixa: FaixaDePv; atual: number | null; maximo: number | null; temporarios: number | null }
export type PersonagemNaMesa = {
  id: number
  nome: string
  raca: string
  classe: string
  codigoDaClasse: string
  nivel: number
  classeDeArmadura: number
  pv: PvNaMesa
  condicoes: string[]
  temRetrato: boolean
}
export type MembroDaCampanha = {
  id: number
  nome: string
  papel: Papel
  souEu: boolean
  personagem: PersonagemNaMesa | null
}
/** Uma linha do Escudo do Mestre. */
export type LinhaDoEscudo = {
  membroId: number
  jogador: string
  personagemId: number
  nome: string
  classe: string
  codigoDaClasse: string
  nivel: number
  pvAtual: number
  pvMaximo: number
  pvTemporarios: number
  faixa: FaixaDePv
  classeDeArmadura: number
  iniciativa: number
  deslocamento: number
  percepcaoPassiva: number
  /** null se a classe não conjura. */
  cdDeMagia: number | null
  condicoes: string[]
  /** O que ele usa, criado por alguém, e o mestre não aprovou. É só um aviso. */
  semAprovacao: { tipo: QualquerConteudo['tipo']; nome: string; pendente: boolean }[]
}
export type Escudo = { grupo: LinhaDoEscudo[] }
/** Uma sessão da campanha. As notas do mestre só chegam para o mestre (para os outros vêm null). */
export type Sessao = {
  id: number
  titulo: string
  agendadaPara: string | null
  resumo: string
  notasDoMestre: string | null
  atualizadoEm: string
}
export type PedidoDeSessao = { titulo: string; agendadaPara: string | null; resumo: string; notasDoMestre: string }
/** Um monstro do SRD (codigo) ou da campanha (id). O deslocamento vem em pés. */
export type TipoDeDefesa = 'VULNERAVEL' | 'RESISTENTE' | 'IMUNE'
export type QuandoDefende =
  | 'SEMPRE' | 'SO_NAO_MAGICO' | 'SO_NAO_MAGICO_NEM_DE_PRATA' | 'SO_NAO_MAGICO_NEM_DE_ADAMANTE' | 'SO_DE_MAGIA'
  | 'SO_MAGICO_DE_CRIATURA_BOA'
export type Defesa = { tipo: TipoDeDefesa; danos: TipoDeDano[]; quando: QuandoDefende }
/** SEMPRE soma; SALVAGUARDA é só para quem falha; ALTERNATIVA troca o primeiro (duas mãos); EXTRA só em certos casos. */
export type QuandoDoDano = 'SEMPRE' | 'SALVAGUARDA' | 'ALTERNATIVA' | 'EXTRA'
/** Tipo null: o mesmo da arma. */
export type DanoDaHabilidade = { dados: string; tipo: TipoDeDano | null; quando: QuandoDoDano }
export type SalvaguardaDaHabilidade = { atributo: Atributo; cd: number; aoPassar: 'METADE' | 'NADA' }
/** Um traço ou uma ação de monstro. */
export type Habilidade = {
  nome: string
  onde: 'TRACO' | 'ACAO' | 'REACAO' | 'LENDARIA'
  uso: string | null
  descricao: string
  ataque: number | null
  salvaguarda: SalvaguardaDaHabilidade | null
  danos: DanoDaHabilidade[]
}
export type Monstro = {
  codigo: string | null
  id: number | null
  /** O id na tabela de conteúdo, que todos têm. */
  conteudoId?: number
  proprio: boolean
  origem: OrigemDoConteudo
  nome: string
  tamanho: string
  tipo: string
  alinhamento: string
  classeDeArmadura: number
  pv: number
  dadosDeVida: string
  deslocamento: number
  atributos: Atributos
  nd: string
  xp: number
  /** Texto livre: só nos monstros de quem não separou as ações. */
  acoes?: string | null
  /** De onde vem a CA: "couro, escudo". */
  armadura?: string | null
  /** Em pés, como o deslocamento; sem isto, o monstro não voa, não nada... */
  voo?: number | null
  paira?: boolean
  natacao?: number | null
  escalada?: number | null
  escavacao?: number | null
  /** Só as que têm bônus próprio. */
  salvaguardas?: Partial<Record<Atributo, number>> | null
  pericias?: Partial<Record<Pericia, number>> | null
  defesas?: Defesa[] | null
  /** Códigos das condições. */
  condicoesImunes?: string[] | null
  imuneAExaustao?: boolean
  sentidos?: string | null
  percepcaoPassiva?: number | null
  idiomas?: string | null
  descricao?: string | null
  habilidades?: Habilidade[] | null
  /** "SRD 5.1", ou de onde o mestre tirou (pode ser vazia). */
  fonte: string
}
/** Os mesmos campos da ficha, com os atributos soltos. */
export type PedidoDeMonstro = Omit<Monstro, 'codigo' | 'id' | 'conteudoId' | 'proprio' | 'origem' | 'xp' | 'atributos'> & Atributos
export type Dificuldade = 'FACIL' | 'BAIXA' | 'MODERADA' | 'ALTA'
export type Avaliacao = {
  xpTotal: number
  orcamento: { baixa: number; moderada: number; alta: number }
  dificuldade: Dificuldade
}
export type CriaturaDoEncontro = {
  codigo: string | null
  monstroId: number | null
  nome: string
  nd: string
  xp: number
  quantidade: number
}
/** Quantos de qual monstro: do SRD (codigo) ou da campanha (monstroId). */
export type PedidoDeCriatura = { codigo: string | null; monstroId: number | null; quantidade: number }
export type Encontro = {
  id: number | null
  nome: string
  criaturas: CriaturaDoEncontro[]
  xpTotal: number
  /** null se ainda não há personagens na mesa. */
  avaliacao: Avaliacao | null
}
export type Combatente = {
  id: number
  nome: string
  tipo: 'MONSTRO' | 'PERSONAGEM'
  personagemId: number | null
  iniciativa: number | null
  /** Só o mestre (e o dono, no personagem) recebe os números. */
  pvAtual: number | null
  pvMaximo: number | null
  faixa: FaixaDePv
  /** Só o mestre recebe. */
  classeDeArmadura: number | null
  condicoes: string[]
  codigosDasCondicoes: string[]
  /** Na ordem das condições: quantos turnos faltam; null se não tem prazo. */
  rodadasDasCondicoes: (number | null)[]
  /** O nome da magia. A do monstro só o mestre recebe. */
  concentracao: string | null
  /** O personagem é de quem está vendo: é ele quem rola a iniciativa. */
  meu: boolean
  /** Só o mestre recebe: o monstro tem ficha para abrir e ações para rolar. */
  temFicha?: boolean
}
export type HabilidadeRolada = {
  combatenteId: number
  nome: string
  ataque: Rolagem | null
  critico: boolean
  /** 1 natural: o dano nem é rolado. */
  errou: boolean
  salvaguarda: SalvaguardaDaHabilidade | null
  danos: { tipo: TipoDeDano | null; quando: QuandoDoDano; expressao: string; valor: number; rolagem: Rolagem | null }[]
}
export type QualidadeDoGolpe = 'MAGICO' | 'PRATA' | 'ADAMANTE' | 'DE_MAGIA' | 'DE_CRIATURA_BOA'
export type PedidoDeDano = {
  alvos: { combatenteId: number; metade: boolean; ajuste: TipoDeDefesa | null }[]
  danos: { valor: number; tipo: TipoDeDano | null; metade: boolean }[]
  golpe: QualidadeDoGolpe[]
  critico: boolean
}
/** A conta de cada alvo, para a mesa entender o número. */
export type DanoNoAlvo = {
  combatenteId: number
  nome: string
  danos: { valor: number; tipo: TipoDeDano | null; sofrido: number; defesas: TipoDeDefesa[] }[]
  total: number
  salvaguardaDeConcentracao: Rolagem | null
  concentracaoEncerrada: string | null
  /** O monstro se concentrava: o mestre rola a salvaguarda de Constituição dele. */
  concentracaoDoMonstro: { magia: string; cd: number } | null
}
export type DanoAplicado = { combate: Combate; alvos: DanoNoAlvo[] }
export type Combate = { ativo: boolean; rodada: number; turnoAtualId: number | null; combatentes: Combatente[] }
export type MudancaDeCombatente = { iniciativa?: number; pvAtual?: number; concentracao?: string }
/** Uma linha do registro. "secreta" só o mestre vê; "desfazivel" vale quando ela é a última. */
export type LinhaDoRegistro = { id: number; rodada: number; texto: string; secreta: boolean; desfazivel: boolean; criadoEm: string }
/** "avisos": quem não voltou, porque a ficha mudou depois. */
export type CombateDesfeito = { combate: Combate; texto: string; avisos: string[] }
export type TipoDeEntrada = 'NPC' | 'LUGAR' | 'FACCAO' | 'EVENTO'
/** Uma página da wiki. As notas do mestre só chegam para o mestre. */
export type EntradaDaWiki = {
  id: number
  tipo: TipoDeEntrada
  titulo: string
  texto: string
  notasDoMestre: string | null
  revelada: boolean
  quando: string
  ordem: number | null
  atualizadoEm: string
}
export type PedidoDeEntrada = {
  tipo: TipoDeEntrada
  titulo: string
  texto: string
  notasDoMestre: string
  revelada: boolean
  quando: string
  ordem: number | null
}
export type EntregaDeTesouro = { id: number; personagem: string; descricao: string; entregue: string; criadoEm: string }
export type PedidoDeTesouro = {
  descricao: string
  entregas: {
    membroId: number
    pc: number
    pp: number
    pe: number
    po: number
    pl: number
    itens: { codigo: string; quantidade: number }[]
  }[]
}
export type Tabela = { codigo: string; titulo: string; nota: string; colunas: string[]; linhas: string[][] }
export type Gerador = { codigo: string; nome: string }
export type Convite = { campanhaId: number; nome: string; mestre: string; sistema: Sistema; jaParticipo: boolean }
export type Campanha = {
  id: number
  nome: string
  descricao: string
  sistema: Sistema
  meuPapel: Papel
  /** Só o mestre recebe. */
  codigoDeConvite: string | null
  membros: MembroDaCampanha[]
}

/** Uma mensagem do chat da mesa. */
export type MensagemDoChat = { id: number; quem: string; souEu: boolean; texto: string; criadoEm: string }

/** Um handout do mestre; o jogador só recebe os já revelados. */
export type Handout = {
  id: number
  titulo: string
  texto: string
  temImagem: boolean
  revelado: boolean
  reveladoEm: string | null
  criadoEm: string
}

export type DiaDaSemana = 'MONDAY' | 'TUESDAY' | 'WEDNESDAY' | 'THURSDAY' | 'FRIDAY' | 'SATURDAY' | 'SUNDAY'
export type Periodo = 'MANHA' | 'TARDE' | 'NOITE'
export type Horario = { dia: DiaDaSemana; periodo: Periodo }
/** O que a mesa marcou: celulas só traz os horários em que alguém pode; melhores são os de mais gente. */
export type Agenda = {
  meus: Horario[]
  celulas: { horario: Horario; quem: string[]; todos: boolean }[]
  totalDeMembros: number
  melhores: Horario[]
}

/** Uma ficha no mapa: personagem de alguém ou marca do mestre. A casa (0,0) é o canto de cima à esquerda. */
export type FichaNoMapa = {
  id: number
  nome: string
  tipo: 'PERSONAGEM' | 'MONSTRO' | 'MARCA'
  personagemId: number | null
  dono: string | null
  x: number
  y: number
  podeMover: boolean
  /** Em casas de lado: um monstro Grande tem 2. */
  tamanho: number
  /** Só nos monstros. */
  faixa: FaixaDePv | null
  daVez: boolean
  /** Está na névoa: só o mestre recebe (e o dono, no próprio personagem). */
  escondida: boolean
}
/** O jogador só recebe o que já foi revelado. "imagem" é a versão dela, para saber quando buscar de novo. */
export type Mapa = {
  largura: number
  altura: number
  metrosPorCasa: number
  fichas: FichaNoMapa[]
  foraDoMapa: { personagemId: number; nome: string; dono: string; meu: boolean }[]
  /** Só o mestre recebe. */
  monstrosFora: { combatenteId: number; nome: string }[]
  nevoa: boolean
  /** Uma casa por letra, linha por linha: 1 revelada, 0 escondida; null sem névoa. */
  reveladas: string | null
  imagem: number | null
}
export type AreaDoMapa = { x1: number; y1: number; x2: number; y2: number }
export type PedidoDeNevoa = { ligada?: boolean; revelar?: boolean; area?: AreaDoMapa }

/** Gasta um espaço de magia no golpe que acabou de acertar. */
export type PedidoDeDestruicao = {
  circulo: number
  dePacto: boolean
  mortoVivoOuInfero: boolean
  critico: boolean
  jeito: JeitoDeAtacar
}

// ---------- Baú do grupo e lojas ----------

export type LinhaDoBau = { codigo: string; nome: string; quantidade: number; descricao: string | null }
export type Bau = {
  moedas: Bolsa
  itens: LinhaDoBau[]
  /** O que o personagem de quem está olhando carrega; null para o mestre. */
  comigo: { nome: string; bolsa: Bolsa; itens: LinhaDoBau[] } | null
}
export type PedidoDoBau = Partial<Bolsa> & { descricao?: string; itens?: { codigo: string; quantidade: number }[] }
export type PedidoDeSorteio = { valorEmPo: number; objetos: boolean; magicos: number; raridades: Raridade[] }
export type TesouroSorteado = { moedas: Bolsa; itens: { codigo: string; nome: string; quantidade: number }[] }

export type Prateleira = { id: number; codigo: string; nome: string; descricao: string | null; preco: Preco; estoque: number | null }
export type Loja = {
  id: number
  nome: string
  descricao: string
  aberta: boolean
  /** Quantos % do preço ela paga; 0 = não compra. */
  compraPor: number
  itens: Prateleira[]
  /** O que o personagem carrega e esta loja compra. */
  vende: { codigo: string; nome: string; quantidade: number; paga: string }[]
}
export type Lojas = { lojas: Loja[]; personagem: string | null; bolsa: Bolsa | null }
export type PedidoDeLoja = { nome: string; descricao: string; aberta: boolean; compraPor: number }
export type PedidoDePrateleira = { codigo: string; preco?: Preco; estoque: number | null }

// ---------- Preparação ----------

/** Uma tabela aleatória de quem está logado. "faces" é o dado dela: 8 = d8. */
export type TabelaAleatoria = { id: number; nome: string; texto: string; faces: number }
export type Sorteado = { dado: number; faces: number; texto: string }

export type DataDoMundo = { ano: number; mes: number; dia: number }
export type MesDoMundo = { nome: string; dias: number }
export type NotaDoCalendario = { id: number; data: DataDoMundo; texto: string; revelada: boolean }
export type Calendario = {
  /** Falso enquanto o mestre não montou: os meses e a semana são só uma sugestão. */
  montado: boolean
  meses: MesDoMundo[]
  semana: string[]
  hoje: DataDoMundo
  hojeEscrito: string
  /** "comecaEm" é o dia da semana do dia 1, a partir de 0; −1 sem semana. */
  vendo: { ano: number; mes: number; nome: string; dias: number; comecaEm: number; anterior: DataDoMundo | null; proximo: DataDoMundo | null }
  notas: NotaDoCalendario[]
}
