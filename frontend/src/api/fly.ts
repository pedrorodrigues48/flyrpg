// Um atalho para cada endpoint da API do FlyRPG, agrupados como os pacotes do backend.
import { chamar, chamarArquivo } from './cliente'
import { esquecerPersonagem } from './guardado'
import type {
  Avanco, Caracteristicas, Nivel, OpcoesDaCaracteristica, PedidoDeSubida, Saberes,
  Anotacao, Conteudo, DadosPorTipo, PedidoDeConteudo, TipoDeConteudo, Bolsa, Campanha, Classe, Condicao, Conjuracao, Conta, Convite, DescansoCurto,
  Ataques, AtaqueRolado, PedidoDeAtaque, Escudo, Estado, FichaCompleta, Inventario, MagiaRolada, Magias, Modo, Opcao,
  Agenda, Gerador, Mapa, Handout, Horario, MensagemDoChat, Tabela, Combate, DanoAplicado, HabilidadeRolada, PedidoDeDano, EntradaDaWiki, EntregaDeTesouro, PedidoDeTesouro, PedidoDeEntrada, EquipamentoInicial, PocaoBebida, PedidoDeRecompensa, Recompensa, PedidoDeDestruicao, LinhaDoRegistro, CombateDesfeito, PedidoDeNevoa, TabelaAleatoria, Sorteado, Calendario, DataDoMundo, MesDoMundo, NotaDoCalendario, Bau, PedidoDoBau, PedidoDeSorteio, TesouroSorteado, Lojas, PedidoDeLoja, PedidoDePrateleira, GrupoDeItem, Encontro, MudancaDeCombatente, Monstro, PedidoDeCriatura, PedidoDeMonstro, PedidoDePersonagem, PedidoDePrevia, Previa, PedidoDeSessao, Sessao, Personagem, PersonagemImportado, PersonagemPronto, Preco, ResumoDeCampanha, ResultadoDoDano, Rolagem, RolagemDeAtributos, RolagemNaMesa, SubidaDeNivel,
  ArquivoDeConteudo, CampanhaDoConteudo, ConteudoDaCampanha, Importacao,
  Inicio, OQueSome, Sistema, SistemaNaEscolha, TesteContraMorte, TokenDeAcesso, UnidadeDePeso,
} from './tipos'

export const contas = {
  cadastrar: (nome: string, email: string, senha: string) =>
    chamar<Conta>('/contas', { metodo: 'POST', corpo: { nome, email, senha } }),
  entrar: (email: string, senha: string) =>
    chamar<TokenDeAcesso>('/contas/login', { metodo: 'POST', corpo: { email, senha } }),
  eu: () => chamar<Conta>('/contas/eu'),
  trocarSenha: (atual: string, nova: string) =>
    chamar<TokenDeAcesso>('/contas/eu/senha', { metodo: 'PUT', corpo: { atual, nova } }),
  meusDados: () => chamar<unknown>('/contas/eu/dados'),
  oQueSome: () => chamar<OQueSome>('/contas/eu/o-que-some'),
  apagar: (senha: string) => chamar<void>('/contas/eu/apagar', { metodo: 'POST', corpo: { senha } }),
}

export const ferramentas = {
  tabelas: () => chamar<Tabela[]>('/compendio/tabelas'),
  geradores: () => chamar<Gerador[]>('/compendio/geradores'),
  gerar: (tipo: string, quantidade = 5) => chamar<string[]>(`/compendio/geradores/${tipo}`, { consulta: { quantidade } }),
}

export const compendio = {
  monstros: () => chamar<Monstro[]>('/compendio/monstros'),
  classes: () => chamar<Classe[]>('/compendio/classes'),
  equipamentoInicial: (de: string) =>
    chamar<{ equipamento: EquipamentoInicial; nomes: Record<string, string> }>(`/compendio/equipamento-inicial/${de}`),
  idiomas: () => chamar<Opcao[]>('/compendio/idiomas'),
  ferramentas: () => chamar<Opcao[]>('/compendio/ferramentas'),
  pericias: () => chamar<Opcao[]>('/compendio/pericias'),
  condicoes: () => chamar<Opcao[]>('/compendio/condicoes'),
}

/** O compêndio de quem está logado: SRD, o que é meu e o das minhas campanhas, tudo junto. */
export const conteudos = {
  listar: <T extends keyof DadosPorTipo & TipoDeConteudo>(tipo: T) =>
    chamar<Conteudo<DadosPorTipo[T]>[]>('/conteudos', { consulta: { tipo } }),
  criar: <T extends keyof DadosPorTipo & TipoDeConteudo>(tipo: T, pedido: PedidoDeConteudo) =>
    chamar<Conteudo<DadosPorTipo[T]>>('/conteudos', { metodo: 'POST', consulta: { tipo }, corpo: pedido }),
  editar: <T extends keyof DadosPorTipo & TipoDeConteudo>(id: number, pedido: PedidoDeConteudo) =>
    chamar<Conteudo<DadosPorTipo[T]>>(`/conteudos/${id}`, { metodo: 'PUT', corpo: pedido }),
  apagar: (id: number) => chamar<void>(`/conteudos/${id}`, { metodo: 'DELETE' }),
  campanhas: (id: number) => chamar<CampanhaDoConteudo[]>(`/conteudos/${id}/campanhas`),
  liberar: (id: number, campanhaId: number) =>
    chamar<CampanhaDoConteudo[]>(`/conteudos/${id}/campanhas/${campanhaId}`, { metodo: 'PUT' }),
  retirar: (id: number, campanhaId: number) =>
    chamar<CampanhaDoConteudo[]>(`/conteudos/${id}/campanhas/${campanhaId}`, { metodo: 'DELETE' }),
  exportar: (tipo: TipoDeConteudo) => chamar<ArquivoDeConteudo>('/conteudos/exportacao', { consulta: { tipo } }),
  exportarUm: (id: number) => chamar<ArquivoDeConteudo>(`/conteudos/${id}/exportacao`),
  modelo: (tipo: TipoDeConteudo) => chamar<ArquivoDeConteudo>('/conteudos/modelo', { consulta: { tipo } }),
  importar: (tipo: TipoDeConteudo, arquivo: string) =>
    chamar<Importacao>('/conteudos/importacao', { metodo: 'POST', consulta: { tipo }, texto: arquivo }),
}

const doPersonagem = (id: number) => `/personagens/${id}`

export const inicio = {
  /** A escolha do sistema. */
  sistemas: () => chamar<SistemaNaEscolha[]>('/inicio/sistemas'),
  /** A primeira tela de um sistema: o que falta na lista de personagens e a campanha para continuar. */
  ver: (sistema: Sistema) => chamar<Inicio>('/inicio', { consulta: { sistema } }),
}

export const personagens = {
  listar: () => chamar<Personagem[]>('/personagens'),
  criar: (pedido: PedidoDePersonagem) => chamar<Personagem>('/personagens', { metodo: 'POST', corpo: pedido }),
  /** Os números da ficha com o que já foi escolhido. Não grava nada. */
  previa: ({ atributos, pericias, atributosDaRaca, ...origem }: PedidoDePrevia) =>
    chamar<Previa>('/personagens/previa', {
      consulta: { ...origem, ...atributos, pericias: pericias.join() || undefined, atributosDaRaca: atributosDaRaca.join() || undefined },
    }),
  ficha: (id: number) => chamar<FichaCompleta>(`${doPersonagem(id)}/ficha`),
  /** De que sistema é, para abrir no endereço certo. */
  sistema: (id: number) => chamar<{ sistema: Sistema }>(`${doPersonagem(id)}/sistema`),
  apagar: (id: number) => chamar<void>(doPersonagem(id), { metodo: 'DELETE' }).then(() => esquecerPersonagem(id)),
  prontos: () => chamar<PersonagemPronto[]>('/compendio/personagens-prontos'),
  criarPronto: (codigo: string, nome: string) =>
    chamar<Personagem>(`/personagens/prontos/${codigo}`, { metodo: 'POST', corpo: { nome } }),
  duplicar: (id: number, nome: string) => chamar<Personagem>(`${doPersonagem(id)}/copias`, { metodo: 'POST', corpo: { nome } }),
  exportar: (id: number) => chamar<unknown>(`${doPersonagem(id)}/exportacao`),
  importar: (arquivo: string) => chamar<PersonagemImportado>('/personagens/importacao', { metodo: 'POST', texto: arquivo }),
  rolarAtributos: () => chamar<RolagemDeAtributos>('/personagens/rolagens-de-atributos', { metodo: 'POST' }),
}

export const nivel = {
  ver: (id: number) => chamar<Nivel>(`${doPersonagem(id)}/nivel`),
  subir: (id: number, pedido: PedidoDeSubida) =>
    chamar<SubidaDeNivel>(`${doPersonagem(id)}/subir-de-nivel`, { metodo: 'POST', corpo: pedido }),
  desfazer: (id: number) => chamar<Nivel>(`${doPersonagem(id)}/desfazer-nivel`, { metodo: 'POST' }),
  mudarAvanco: (id: number, avanco: Avanco) => chamar<Nivel>(`${doPersonagem(id)}/avanco`, { metodo: 'PUT', corpo: { avanco } }),
  ganharXp: (id: number, quantidade: number) =>
    chamar<Nivel>(`${doPersonagem(id)}/xp`, { metodo: 'POST', corpo: { quantidade } }),
}

export const saberes = {
  ver: (id: number) => chamar<Saberes>(`${doPersonagem(id)}/saberes`),
  escolher: (id: number, idiomas: string[], ferramentas: string[]) =>
    chamar<Saberes>(`${doPersonagem(id)}/saberes`, { metodo: 'PUT', corpo: { idiomas, ferramentas } }),
}

export const inventario = {
  ver: (id: number, unidade: UnidadeDePeso, regraVariante: boolean) =>
    chamar<Inventario>(`${doPersonagem(id)}/inventario`, { consulta: { unidade, regraVariante } }),
  ganhar: (id: number, codigo: string, quantidade: number) =>
    chamar<Inventario>(`${doPersonagem(id)}/inventario/itens`, { metodo: 'POST', corpo: { codigo, quantidade } }),
  comprar: (id: number, codigo: string, quantidade: number) =>
    chamar<Inventario>(`${doPersonagem(id)}/inventario/compras`, { metodo: 'POST', corpo: { codigo, quantidade } }),
  remover: (id: number, codigo: string, quantidade: number) =>
    chamar<Inventario>(`${doPersonagem(id)}/inventario/itens/${encodeURIComponent(codigo)}`, {
      metodo: 'DELETE', consulta: { quantidade },
    }),
  trocarMoedas: (id: number, bolsa: Bolsa) =>
    chamar<Inventario>(`${doPersonagem(id)}/inventario/moedas`, { metodo: 'PUT', corpo: bolsa }),
  pagar: (id: number, preco: Preco) =>
    chamar<Inventario>(`${doPersonagem(id)}/inventario/pagamentos`, { metodo: 'POST', corpo: preco }),
  usar: (id: number, codigo: string, emUso: boolean, sintonizado: boolean) =>
    chamar<Inventario>(`${doPersonagem(id)}/inventario/itens/${encodeURIComponent(codigo)}/uso`, {
      metodo: 'PUT', corpo: { emUso, sintonizado },
    }),
  abrirPacote: (id: number, codigo: string) =>
    chamar<Inventario>(`${doPersonagem(id)}/inventario/itens/${encodeURIComponent(codigo)}/abrir`, { metodo: 'POST' }),
  beber: (id: number, codigo: string) =>
    chamar<PocaoBebida>(`${doPersonagem(id)}/inventario/itens/${encodeURIComponent(codigo)}/beber`, { metodo: 'POST' }),
  mudarCargas: (id: number, codigo: string, restantes: number) =>
    chamar<Inventario>(`${doPersonagem(id)}/inventario/itens/${encodeURIComponent(codigo)}/cargas`, { metodo: 'PUT', corpo: { restantes } }),
}

export const caracteristicas = {
  ver: (id: number) => chamar<Caracteristicas>(`${doPersonagem(id)}/caracteristicas`),
  escolherSubclasse: (id: number, subclasse: string) =>
    chamar<Caracteristicas>(`${doPersonagem(id)}/subclasse`, { metodo: 'PUT', corpo: { subclasse } }),
  opcoes: (id: number, chave: string) =>
    chamar<OpcoesDaCaracteristica>(`${doPersonagem(id)}/caracteristicas/opcoes`, { consulta: { chave } }),
  escolher: (id: number, chave: string, opcoes: string[]) =>
    chamar<Caracteristicas>(`${doPersonagem(id)}/caracteristicas/escolhas`, { metodo: 'PUT', corpo: { chave, opcoes } }),
  agir: (id: number, acao: 'usar' | 'devolver' | 'encerrar', chave: string, quantidade: number) =>
    chamar<Caracteristicas>(`${doPersonagem(id)}/caracteristicas/${acao}`, { metodo: 'POST', corpo: { chave, quantidade } }),
  /** Personagem antigo: o que a classe dá sozinha passa a mudar os números. */
  aplicar: (id: number) => chamar<Caracteristicas>(`${doPersonagem(id)}/caracteristicas/aplicar`, { metodo: 'POST' }),
}

export const ataques = {
  ver: (id: number) => chamar<Ataques>(`${doPersonagem(id)}/ataques`),
  rolar: (id: number, codigo: string, pedido: PedidoDeAtaque) =>
    chamar<AtaqueRolado>(`${doPersonagem(id)}/ataques/${encodeURIComponent(codigo)}/rolagens`, { metodo: 'POST', corpo: pedido }),
  destruicaoDivina: (id: number, codigo: string, pedido: PedidoDeDestruicao) =>
    chamar<Rolagem>(`${doPersonagem(id)}/ataques/${encodeURIComponent(codigo)}/destruicao-divina`, { metodo: 'POST', corpo: pedido }),
}

export const magias = {
  /** @param classe para quem tem mais de uma que conjura; sem ela, a primeira */
  ver: (id: number, classe?: string) => chamar<Magias>(`${doPersonagem(id)}/magias`, { consulta: { classe } }),
  escolher: (id: number, classe: string, truques: string[], escolhidas: string[]) =>
    chamar<Magias>(`${doPersonagem(id)}/magias`, { metodo: 'PUT', consulta: { classe }, corpo: { truques, magias: escolhidas } }),
  conjurar: (id: number, pedido: { magia: string; circulo: number; ritual: boolean; modo: Modo; classe: string; dePacto: boolean }) =>
    chamar<Conjuracao>(`${doPersonagem(id)}/magias/conjuracoes`, { metodo: 'POST', corpo: pedido }),
  /** Rola de novo uma magia que já está ativa, sem gastar espaço. */
  rolar: (id: number, magia: string, circulo: number, modo: Modo, classe: string) =>
    chamar<MagiaRolada>(`${doPersonagem(id)}/magias/${encodeURIComponent(magia)}/rolagens`, { metodo: 'POST', corpo: { circulo, modo, classe } }),
  encerrarConcentracao: (id: number, classe: string) =>
    chamar<Magias>(`${doPersonagem(id)}/magias/concentracao`, { metodo: 'DELETE', consulta: { classe } }),
}

export const estado = {
  ver: (id: number) => chamar<Estado>(`${doPersonagem(id)}/estado`),
  dano: (id: number, valor: number, critico: boolean) =>
    chamar<ResultadoDoDano>(`${doPersonagem(id)}/estado/dano`, { metodo: 'POST', corpo: { valor, critico } }),
  cura: (id: number, valor: number) => chamar<Estado>(`${doPersonagem(id)}/estado/cura`, { metodo: 'POST', corpo: { valor } }),
  pvTemporarios: (id: number, valor: number) =>
    chamar<Estado>(`${doPersonagem(id)}/estado/pv-temporarios`, { metodo: 'POST', corpo: { valor } }),
  perderTemporarios: (id: number, valor: number) =>
    chamar<Estado>(`${doPersonagem(id)}/estado/pv-temporarios/perder`, { metodo: 'POST', corpo: { valor } }),
  testeContraMorte: (id: number) =>
    chamar<TesteContraMorte>(`${doPersonagem(id)}/estado/testes-contra-morte`, { metodo: 'POST' }),
  estabilizar: (id: number) => chamar<Estado>(`${doPersonagem(id)}/estado/estabilizar`, { metodo: 'POST' }),
  adicionarCondicao: (id: number, condicao: Condicao) =>
    chamar<Estado>(`${doPersonagem(id)}/estado/condicoes`, { metodo: 'POST', corpo: { condicao } }),
  removerCondicao: (id: number, condicao: Condicao) =>
    chamar<Estado>(`${doPersonagem(id)}/estado/condicoes/${condicao}`, { metodo: 'DELETE' }),
  exaustao: (id: number, nivel: number) =>
    chamar<Estado>(`${doPersonagem(id)}/estado/exaustao`, { metodo: 'PUT', corpo: { nivel } }),
  /** @param porTamanho quantos dados de cada tamanho: { 10: 1, 6: 2 } */
  descansoCurto: (id: number, porTamanho: Record<number, number>) =>
    chamar<DescansoCurto>(`${doPersonagem(id)}/descansos/curto`, { metodo: 'POST', corpo: { porTamanho } }),
  inspiracao: (id: number, tem: boolean) =>
    chamar<Estado>(`${doPersonagem(id)}/estado/inspiracao`, { metodo: 'PUT', corpo: { tem } }),
  descansoLongo: (id: number) => chamar<Estado>(`${doPersonagem(id)}/descansos/longo`, { metodo: 'POST' }),
}

export const diario = {
  listar: (id: number) => chamar<Anotacao[]>(`${doPersonagem(id)}/diario`),
  criar: (id: number, titulo: string, texto: string) =>
    chamar<Anotacao>(`${doPersonagem(id)}/diario`, { metodo: 'POST', corpo: { titulo, texto } }),
  atualizar: (id: number, anotacaoId: number, titulo: string, texto: string) =>
    chamar<Anotacao>(`${doPersonagem(id)}/diario/${anotacaoId}`, { metodo: 'PUT', corpo: { titulo, texto } }),
  apagar: (id: number, anotacaoId: number) =>
    chamar<void>(`${doPersonagem(id)}/diario/${anotacaoId}`, { metodo: 'DELETE' }),
}

/** De onde a rolagem veio: é o que decide se ela aparece para alguma mesa. */
export type DestinoDaRolagem = { personagemId?: number; campanhaId?: number; secreta?: boolean }

export const rolagens = {
  rolar: (expressao: string, modo: Modo, descricao?: string, destino?: DestinoDaRolagem) =>
    chamar<Rolagem>('/rolagens', { metodo: 'POST', corpo: { expressao, modo, descricao, ...destino } }),
  daMesa: (campanhaId: number) => chamar<RolagemNaMesa[]>(`/campanhas/${campanhaId}/rolagens`),
  historico: (quantas = 20) => chamar<Rolagem[]>('/rolagens', { consulta: { quantas } }),
}

/** O retrato do personagem: a imagem vai e volta crua. ver() devolve null se ainda não tem. */
export const retrato = {
  ver: (id: number) => chamarArquivo(`${doPersonagem(id)}/retrato`),
  trocar: (id: number, imagem: Blob) => chamarArquivo(`${doPersonagem(id)}/retrato`, { metodo: 'PUT', arquivo: imagem }),
  tirar: (id: number) => chamarArquivo(`${doPersonagem(id)}/retrato`, { metodo: 'DELETE' }),
}

export const campanhas = {
  listar: () => chamar<ResumoDeCampanha[]>('/campanhas'),
  criar: (nome: string, descricao: string, sistema: Sistema) =>
    chamar<Campanha>('/campanhas', { metodo: 'POST', corpo: { nome, descricao, sistema } }),
  ver: (id: number) => chamar<Campanha>(`/campanhas/${id}`),
  editar: (id: number, nome: string, descricao: string) =>
    chamar<Campanha>(`/campanhas/${id}`, { metodo: 'PUT', corpo: { nome, descricao } }),
  apagar: (id: number) => chamar<void>(`/campanhas/${id}`, { metodo: 'DELETE' }),
  novoCodigo: (id: number) => chamar<Campanha>(`/campanhas/${id}/convite`, { metodo: 'POST' }),
  escolherPersonagem: (id: number, personagemId: number | null) =>
    chamar<Campanha>(`/campanhas/${id}/personagem`, { metodo: 'PUT', corpo: { personagemId } }),
  remover: (id: number, membroId: number) =>
    chamar<void>(`/campanhas/${id}/membros/${membroId}`, { metodo: 'DELETE' }),
  conteudos: (id: number) => chamar<ConteudoDaCampanha[]>(`/campanhas/${id}/conteudos`),
  aprovarConteudo: (id: number, conteudoId: number) =>
    chamar<ConteudoDaCampanha[]>(`/campanhas/${id}/conteudos/${conteudoId}`, { metodo: 'PUT' }),
  tirarConteudo: (id: number, conteudoId: number) =>
    chamar<ConteudoDaCampanha[]>(`/campanhas/${id}/conteudos/${conteudoId}`, { metodo: 'DELETE' }),
  escudo: (id: number) => chamar<Escudo>(`/campanhas/${id}/escudo`),
  fichaDoMembro: (id: number, membroId: number) => chamar<FichaCompleta>(`/campanhas/${id}/membros/${membroId}/ficha`),
  retratoNaMesa: (id: number, membroId: number) => chamarArquivo(`/campanhas/${id}/membros/${membroId}/retrato`),
  verConvite: (codigo: string) => chamar<Convite>(`/convites/${encodeURIComponent(codigo)}`),
  aceitarConvite: (codigo: string, personagemId: number | null) =>
    chamar<Campanha>(`/convites/${encodeURIComponent(codigo)}`, { metodo: 'POST', corpo: { personagemId } }),
}

export const sessoes = {
  rascunho: (campanhaId: number, id: number) => chamar<{ texto: string }>(`/campanhas/${campanhaId}/sessoes/${id}/rascunho`),
  listar: (campanhaId: number) => chamar<Sessao[]>(`/campanhas/${campanhaId}/sessoes`),
  criar: (campanhaId: number, pedido: PedidoDeSessao) =>
    chamar<Sessao>(`/campanhas/${campanhaId}/sessoes`, { metodo: 'POST', corpo: pedido }),
  editar: (campanhaId: number, id: number, pedido: PedidoDeSessao) =>
    chamar<Sessao>(`/campanhas/${campanhaId}/sessoes/${id}`, { metodo: 'PUT', corpo: pedido }),
  apagar: (campanhaId: number, id: number) =>
    chamar<void>(`/campanhas/${campanhaId}/sessoes/${id}`, { metodo: 'DELETE' }),
}

export const chat = {
  listar: (campanhaId: number) => chamar<MensagemDoChat[]>(`/campanhas/${campanhaId}/chat`),
  enviar: (campanhaId: number, texto: string) =>
    chamar<MensagemDoChat>(`/campanhas/${campanhaId}/chat`, { metodo: 'POST', corpo: { texto } }),
}

export const handouts = {
  listar: (campanhaId: number) => chamar<Handout[]>(`/campanhas/${campanhaId}/handouts`),
  criar: (campanhaId: number, titulo: string, texto: string) =>
    chamar<Handout>(`/campanhas/${campanhaId}/handouts`, { metodo: 'POST', corpo: { titulo, texto } }),
  revelar: (campanhaId: number, id: number) =>
    chamar<Handout>(`/campanhas/${campanhaId}/handouts/${id}/revelar`, { metodo: 'POST', corpo: {} }),
  esconder: (campanhaId: number, id: number) =>
    chamar<Handout>(`/campanhas/${campanhaId}/handouts/${id}/esconder`, { metodo: 'POST', corpo: {} }),
  apagar: (campanhaId: number, id: number) => chamar<void>(`/campanhas/${campanhaId}/handouts/${id}`, { metodo: 'DELETE' }),
  imagem: (campanhaId: number, id: number) => chamarArquivo(`/campanhas/${campanhaId}/handouts/${id}/imagem`),
  trocarImagem: (campanhaId: number, id: number, imagem: Blob) =>
    chamarArquivo(`/campanhas/${campanhaId}/handouts/${id}/imagem`, { metodo: 'PUT', arquivo: imagem }),
}

export const agenda = {
  ver: (campanhaId: number) => chamar<Agenda>(`/campanhas/${campanhaId}/agenda`),
  marcar: (campanhaId: number, horarios: Horario[]) =>
    chamar<Agenda>(`/campanhas/${campanhaId}/agenda`, { metodo: 'PUT', corpo: { horarios } }),
}

export const mapa = {
  ver: (campanhaId: number) => chamar<Mapa>(`/campanhas/${campanhaId}/mapa`),
  colocar: (campanhaId: number, pedido: { personagemId?: number; combatenteId?: number; nome?: string }) =>
    chamar<Mapa>(`/campanhas/${campanhaId}/mapa/fichas`, { metodo: 'POST', corpo: pedido }),
  mover: (campanhaId: number, fichaId: number, x: number, y: number) =>
    chamar<Mapa>(`/campanhas/${campanhaId}/mapa/fichas/${fichaId}`, { metodo: 'PUT', corpo: { x, y } }),
  tirar: (campanhaId: number, fichaId: number) =>
    chamar<Mapa>(`/campanhas/${campanhaId}/mapa/fichas/${fichaId}`, { metodo: 'DELETE' }),
  /** A do jogador já vem do servidor com a parte escondida coberta. */
  imagem: (campanhaId: number) => chamarArquivo(`/campanhas/${campanhaId}/mapa/imagem`),
  trocarImagem: (campanhaId: number, imagem: Blob) =>
    chamarArquivo(`/campanhas/${campanhaId}/mapa/imagem`, { metodo: 'PUT', arquivo: imagem }),
  tirarImagem: (campanhaId: number) => chamar<Mapa>(`/campanhas/${campanhaId}/mapa/imagem`, { metodo: 'DELETE' }),
  mudarGrade: (campanhaId: number, largura: number, altura?: number) =>
    chamar<Mapa>(`/campanhas/${campanhaId}/mapa/grade`, { metodo: 'PUT', corpo: { largura, altura } }),
  mudarNevoa: (campanhaId: number, pedido: PedidoDeNevoa) =>
    chamar<Mapa>(`/campanhas/${campanhaId}/mapa/nevoa`, { metodo: 'PUT', corpo: pedido }),
  marcarPonto: (campanhaId: number, x: number, y: number) =>
    chamar<void>(`/campanhas/${campanhaId}/mapa/ponto`, { metodo: 'POST', corpo: { x, y } }),
}

export const monstrosDaCampanha = {
  listar: (campanhaId: number) => chamar<Monstro[]>(`/campanhas/${campanhaId}/monstros`),
  criar: (campanhaId: number, pedido: PedidoDeMonstro) =>
    chamar<Monstro>(`/campanhas/${campanhaId}/monstros`, { metodo: 'POST', corpo: pedido }),
  editar: (campanhaId: number, id: number, pedido: PedidoDeMonstro) =>
    chamar<Monstro>(`/campanhas/${campanhaId}/monstros/${id}`, { metodo: 'PUT', corpo: pedido }),
  apagar: (campanhaId: number, id: number) =>
    chamar<void>(`/campanhas/${campanhaId}/monstros/${id}`, { metodo: 'DELETE' }),
}

export const encontros = {
  listar: (campanhaId: number) => chamar<Encontro[]>(`/campanhas/${campanhaId}/encontros`),
  avaliar: (campanhaId: number, criaturas: PedidoDeCriatura[]) =>
    chamar<Encontro>(`/campanhas/${campanhaId}/encontros/avaliar`, { metodo: 'POST', corpo: criaturas }),
  criar: (campanhaId: number, nome: string, criaturas: PedidoDeCriatura[]) =>
    chamar<Encontro>(`/campanhas/${campanhaId}/encontros`, { metodo: 'POST', corpo: { nome, criaturas } }),
  apagar: (campanhaId: number, id: number) =>
    chamar<void>(`/campanhas/${campanhaId}/encontros/${id}`, { metodo: 'DELETE' }),
}

export const combate = {
  ver: (campanhaId: number) => chamar<Combate>(`/campanhas/${campanhaId}/combate`),
  comecar: (campanhaId: number, encontroId: number | null, incluirGrupo: boolean) =>
    chamar<Combate>(`/campanhas/${campanhaId}/combate`, { metodo: 'POST', corpo: { encontroId, incluirGrupo } }),
  encerrar: (campanhaId: number) => chamar<void>(`/campanhas/${campanhaId}/combate`, { metodo: 'DELETE' }),
  rolarIniciativa: (campanhaId: number) =>
    chamar<Combate>(`/campanhas/${campanhaId}/combate/rolar-iniciativa`, { metodo: 'POST' }),
  proximoTurno: (campanhaId: number) =>
    chamar<Combate>(`/campanhas/${campanhaId}/combate/proximo-turno`, { metodo: 'POST' }),
  /** @param como no D&D, a vantagem; no OP, os dados a mais */
  minhaIniciativa: (campanhaId: number, como: { modo: Modo } | { dadosAMais: number }) =>
    chamar<Combate>(`/campanhas/${campanhaId}/combate/minha-iniciativa`, { metodo: 'POST', corpo: como }),
  registro: (campanhaId: number) => chamar<LinhaDoRegistro[]>(`/campanhas/${campanhaId}/combate/registro`),
  desfazer: (campanhaId: number) => chamar<CombateDesfeito>(`/campanhas/${campanhaId}/combate/desfazer`, { metodo: 'POST' }),
  /** @param rodadas null para durar até alguém tirar */
  darCondicao: (campanhaId: number, combatenteId: number, condicao: string, rodadas: number | null) =>
    chamar<Combate>(`/campanhas/${campanhaId}/combate/combatentes/${combatenteId}/condicoes/${condicao}`, { metodo: 'PUT', corpo: { rodadas } }),
  tirarCondicao: (campanhaId: number, combatenteId: number, condicao: string) =>
    chamar<Combate>(`/campanhas/${campanhaId}/combate/combatentes/${combatenteId}/condicoes/${condicao}`, { metodo: 'DELETE' }),
  mudar: (campanhaId: number, combatenteId: number, mudanca: MudancaDeCombatente) =>
    chamar<Combate>(`/campanhas/${campanhaId}/combate/combatentes/${combatenteId}`, { metodo: 'PUT', corpo: mudanca }),
  /** A ficha do monstro que está no combate: vale mesmo se ele saiu do bestiário. */
  monstro: (campanhaId: number, combatenteId: number) =>
    chamar<Monstro>(`/campanhas/${campanhaId}/combate/combatentes/${combatenteId}/monstro`),
  /** @param posicao o lugar da habilidade na ficha, a partir de 0 */
  rolar: (campanhaId: number, combatenteId: number, posicao: number, modo: Modo, naVistaDaMesa: boolean) =>
    chamar<HabilidadeRolada>(`/campanhas/${campanhaId}/combate/combatentes/${combatenteId}/habilidades/${posicao}/rolar`, {
      metodo: 'POST', corpo: { modo, naVistaDaMesa },
    }),
  aplicarDano: (campanhaId: number, pedido: PedidoDeDano) =>
    chamar<DanoAplicado>(`/campanhas/${campanhaId}/combate/dano`, { metodo: 'POST', corpo: pedido }),
  tirar: (campanhaId: number, combatenteId: number) =>
    chamar<Combate>(`/campanhas/${campanhaId}/combate/combatentes/${combatenteId}`, { metodo: 'DELETE' }),
}

export const wiki = {
  listar: (campanhaId: number) => chamar<EntradaDaWiki[]>(`/campanhas/${campanhaId}/wiki`),
  criar: (campanhaId: number, pedido: PedidoDeEntrada) =>
    chamar<EntradaDaWiki>(`/campanhas/${campanhaId}/wiki`, { metodo: 'POST', corpo: pedido }),
  editar: (campanhaId: number, id: number, pedido: PedidoDeEntrada) =>
    chamar<EntradaDaWiki>(`/campanhas/${campanhaId}/wiki/${id}`, { metodo: 'PUT', corpo: pedido }),
  apagar: (campanhaId: number, id: number) => chamar<void>(`/campanhas/${campanhaId}/wiki/${id}`, { metodo: 'DELETE' }),
}

export const tesouros = {
  listar: (campanhaId: number) => chamar<EntregaDeTesouro[]>(`/campanhas/${campanhaId}/tesouros`),
  entregar: (campanhaId: number, pedido: PedidoDeTesouro) =>
    chamar<EntregaDeTesouro[]>(`/campanhas/${campanhaId}/tesouros`, { metodo: 'POST', corpo: pedido }),
  recompensar: (campanhaId: number, pedido: PedidoDeRecompensa) =>
    chamar<Recompensa>(`/campanhas/${campanhaId}/tesouros/recompensas`, { metodo: 'POST', corpo: pedido }),
  sortear: (campanhaId: number, pedido: PedidoDeSorteio) =>
    chamar<TesouroSorteado>(`/campanhas/${campanhaId}/tesouros/sortear`, { metodo: 'POST', corpo: pedido }),
}

export const bau = {
  ver: (campanhaId: number) => chamar<Bau>(`/campanhas/${campanhaId}/bau`),
  /** "colocar" e "tirar" são do mestre; "guardar" e "pegar", do personagem de quem pede. */
  mudar: (campanhaId: number, acao: 'colocar' | 'tirar' | 'guardar' | 'pegar', pedido: PedidoDoBau) =>
    chamar<Bau>(`/campanhas/${campanhaId}/bau/${acao}`, { metodo: 'POST', corpo: pedido }),
  dividir: (campanhaId: number) => chamar<Bau>(`/campanhas/${campanhaId}/bau/dividir`, { metodo: 'POST' }),
}

export const lojas = {
  ver: (campanhaId: number) => chamar<Lojas>(`/campanhas/${campanhaId}/lojas`),
  criar: (campanhaId: number, pedido: PedidoDeLoja) => chamar<Lojas>(`/campanhas/${campanhaId}/lojas`, { metodo: 'POST', corpo: pedido }),
  editar: (campanhaId: number, lojaId: number, pedido: PedidoDeLoja) =>
    chamar<Lojas>(`/campanhas/${campanhaId}/lojas/${lojaId}`, { metodo: 'PUT', corpo: pedido }),
  apagar: (campanhaId: number, lojaId: number) => chamar<Lojas>(`/campanhas/${campanhaId}/lojas/${lojaId}`, { metodo: 'DELETE' }),
  porItem: (campanhaId: number, lojaId: number, pedido: PedidoDePrateleira) =>
    chamar<Lojas>(`/campanhas/${campanhaId}/lojas/${lojaId}/itens`, { metodo: 'PUT', corpo: pedido }),
  porGrupo: (campanhaId: number, lojaId: number, grupo: GrupoDeItem) =>
    chamar<Lojas>(`/campanhas/${campanhaId}/lojas/${lojaId}/itens/grupo`, { metodo: 'POST', corpo: { grupo } }),
  tirarItem: (campanhaId: number, lojaId: number, itemId: number) =>
    chamar<Lojas>(`/campanhas/${campanhaId}/lojas/${lojaId}/itens/${itemId}`, { metodo: 'DELETE' }),
  negociar: (campanhaId: number, lojaId: number, acao: 'compras' | 'vendas', codigo: string, quantidade: number) =>
    chamar<Lojas>(`/campanhas/${campanhaId}/lojas/${lojaId}/${acao}`, { metodo: 'POST', corpo: { codigo, quantidade } }),
}

export const tabelas = {
  listar: () => chamar<TabelaAleatoria[]>('/tabelas'),
  criar: (nome: string, texto: string) => chamar<TabelaAleatoria>('/tabelas', { metodo: 'POST', corpo: { nome, texto } }),
  editar: (id: number, nome: string, texto: string) => chamar<TabelaAleatoria>(`/tabelas/${id}`, { metodo: 'PUT', corpo: { nome, texto } }),
  apagar: (id: number) => chamar<void>(`/tabelas/${id}`, { metodo: 'DELETE' }),
  sortear: (id: number) => chamar<Sorteado>(`/tabelas/${id}/sorteio`, { metodo: 'POST' }),
}

type PedidoDeNota = Omit<NotaDoCalendario, 'id'>

export const calendario = {
  /** Sem data, o mês de hoje no mundo. */
  ver: (campanhaId: number, mes?: DataDoMundo | null) =>
    chamar<Calendario>(`/campanhas/${campanhaId}/calendario${mes ? `?ano=${mes.ano}&mes=${mes.mes}` : ''}`),
  montar: (campanhaId: number, pedido: { meses: MesDoMundo[]; semana: string[]; hoje: DataDoMundo }) =>
    chamar<Calendario>(`/campanhas/${campanhaId}/calendario`, { metodo: 'PUT', corpo: pedido }),
  avancar: (campanhaId: number, dias: number) =>
    chamar<Calendario>(`/campanhas/${campanhaId}/calendario/avanco`, { metodo: 'POST', corpo: { dias } }),
  anotar: (campanhaId: number, pedido: PedidoDeNota) =>
    chamar<void>(`/campanhas/${campanhaId}/calendario/notas`, { metodo: 'POST', corpo: pedido }),
  mudarNota: (campanhaId: number, id: number, pedido: PedidoDeNota) =>
    chamar<void>(`/campanhas/${campanhaId}/calendario/notas/${id}`, { metodo: 'PUT', corpo: pedido }),
  apagarNota: (campanhaId: number, id: number) =>
    chamar<void>(`/campanhas/${campanhaId}/calendario/notas/${id}`, { metodo: 'DELETE' }),
}
