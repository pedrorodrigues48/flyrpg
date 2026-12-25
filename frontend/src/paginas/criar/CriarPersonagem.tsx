import { Fragment, useState, type ReactNode } from 'react'
import { useNavigate } from 'react-router'
import { compendio, personagens } from '../../api/fly'
import type {
  Atributo, Atributos, Classe, Conteudo, DadosDeAntecedente, DadosDeRaca, MetodoDeAtributos, Opcao, Pericia, RolagemDeAtributos,
} from '../../api/tipos'
import { DetalheDaRaca, DetalheDoAntecedente } from '../../componentes/conteudo/DetalheDaOrigem'
import { ListaComCriar } from '../../componentes/conteudo/ListaComCriar'
import {
  camposDaRaca, camposDoAntecedente, entradaDeAntecedente, entradaDeRaca, nomesDasPericias,
} from '../../componentes/conteudo/origens'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { ATRIBUTOS, infoDoAtributo, PERICIAS } from '../../util/formato'
import { ANTECEDENTES, CLASSES, RACAS } from '../../sistemas/dnd5e/explicacoes'
import { PONTOS_DA_COMPRA, pontosGastos, VALORES_PADRAO } from '../../util/regras'
import { useAcao, useCarregar } from '../../util/usarDados'
import { useTema } from '../../tema/tema'
import { useCabeAoLado } from '../../util/usarJanela'
import estilo from './CriarPersonagem.module.css'
import { FichaEmFormacao } from './FichaEmFormacao'
import { PassoAtributos, type Distribuicao } from './PassoAtributos'
import { PassoEquipamento, type Respostas } from './PassoEquipamento'

const PASSOS = ['Raça', 'Classe', 'Antecedente', 'Atributos', 'Perícias', 'Equipamento', 'Nome']
const TAMANHO_MAXIMO_DO_NOME = 60
const COMPRA_INICIAL: Atributos = { forca: 8, destreza: 8, constituicao: 8, inteligencia: 8, sabedoria: 8, carisma: 8 }

type Compendio = { classes: Classe[]; idiomas: Opcao[]; ferramentas: Opcao[] }

async function carregarCompendio(): Promise<Compendio> {
  const [classes, idiomas, ferramentas] = await Promise.all([compendio.classes(), compendio.idiomas(), compendio.ferramentas()])
  return { classes, idiomas, ferramentas }
}

/** Criação de personagem em sete passos; a API confere tudo de novo ao criar. */
export function CriarPersonagem() {
  // Por enquanto todo personagem novo é de D&D 5e: a criação já usa o tema dele
  useTema('dnd5e')
  const navegar = useNavigate()
  const dados = useCarregar(carregarCompendio, 'compendio-de-criacao')
  const criacao = useAcao()
  const rolagemDeAtributos = useAcao()

  const [passo, setPasso] = useState(0)
  const [conteudoDaRaca, setConteudoDaRaca] = useState<Conteudo<DadosDeRaca> | null>(null)
  const [codigoDaClasse, setCodigoDaClasse] = useState('')
  const [conteudoDoAntecedente, setConteudoDoAntecedente] = useState<Conteudo<DadosDeAntecedente> | null>(null)
  const [metodo, setMetodo] = useState<MetodoDeAtributos>('VALORES_PADRAO')
  const [distribuicao, setDistribuicao] = useState<Distribuicao>({})
  const [compra, setCompra] = useState<Atributos>(COMPRA_INICIAL)
  const [rolagem, setRolagem] = useState<RolagemDeAtributos | null>(null)
  const [atributosDaRaca, setAtributosDaRaca] = useState<Atributo[]>([])
  const [periciasDaClasse, setPericiasDaClasse] = useState<Pericia[]>([])
  const [periciasDaRaca, setPericiasDaRaca] = useState<Pericia[]>([])
  const [comEquipamento, setComEquipamento] = useState(true)
  const [daClasse, setDaClasse] = useState<Respostas | null>(null)
  const [doAntecedente, setDoAntecedente] = useState<Respostas | null>(null)
  const [nome, setNome] = useState('')
  const cabeAoLado = useCabeAoLado()
  const [lugarDaExplicacao, setLugarDaExplicacao] = useState<HTMLElement | null>(null)

  // Os valores a distribuir mudam com o método.
  const valores = metodo === 'ROLAGEM' ? (rolagem?.valores ?? []) : VALORES_PADRAO
  const base: Partial<Atributos> = {}
  for (const a of ATRIBUTOS) {
    if (metodo === 'COMPRA_DE_PONTOS') base[a.chave] = compra[a.chave]
    else {
      const indice = distribuicao[a.codigo]
      if (indice !== undefined) base[a.chave] = valores[indice]
    }
  }
  const pedido = {
    raca: conteudoDaRaca?.codigo, classe: codigoDaClasse || undefined, antecedente: conteudoDoAntecedente?.codigo,
    atributos: base, pericias: [...periciasDaClasse, ...periciasDaRaca], atributosDaRaca,
  }
  const previa = useCarregar(() => personagens.previa(pedido), JSON.stringify(pedido))

  if (!dados.dados) {
    return dados.erro ? <Erro erro={dados.erro} /> : <Carregando />
  }

  const { classes, idiomas, ferramentas } = dados.dados
  const raca = conteudoDaRaca ? { ...conteudoDaRaca.dados, codigo: conteudoDaRaca.codigo, nome: conteudoDaRaca.nome } : undefined
  const classe = classes.find((c) => c.codigo === codigoDaClasse)
  const antecedente = conteudoDoAntecedente
    ? { ...conteudoDoAntecedente.dados, codigo: conteudoDoAntecedente.codigo, nome: conteudoDoAntecedente.nome } : undefined

  const atributosCompletos = ATRIBUTOS.every((a) => base[a.chave] !== undefined)

  const periciasProntas = new Set<Pericia>([...(raca?.pericias ?? []), ...(antecedente?.pericias ?? [])])
  const escolhidas = new Set<Pericia>([...periciasDaClasse, ...periciasDaRaca])
  // Quem já sabe quase tudo da lista da classe escolhe qualquer perícia no lugar; a API confere
  const livres = classe?.opcoesDePericia.filter((p) => !periciasProntas.has(p)).length ?? 0
  const opcoesDaClasse = classe && livres >= classe.periciasAEscolher ? classe.opcoesDePericia : (Object.keys(PERICIAS) as Pericia[])

  // Quem criou o próprio antecedente não disse o que ele carrega
  const antecedenteTemLista = conteudoDoAntecedente?.origem === 'SRD'

  const faltando: string[][] = [
    raca ? [] : ['Escolha uma raça.'],
    classe ? [] : ['Escolha uma classe.'],
    antecedente ? [] : ['Escolha um antecedente.'],
    [
      ...(metodo === 'ROLAGEM' && !rolagem ? ['Role os atributos.'] : []),
      ...(atributosCompletos ? [] : ['Dê um valor a cada atributo.']),
      ...(metodo === 'COMPRA_DE_PONTOS' && pontosGastos(compra) > PONTOS_DA_COMPRA ? ['Gaste no máximo 27 pontos.'] : []),
      ...(raca && atributosDaRaca.length !== raca.atributosAEscolher
        ? [`Marque ${raca.atributosAEscolher} atributos para o +1 da raça.`]
        : []),
    ],
    [
      ...(classe && periciasDaClasse.length !== classe.periciasAEscolher
        ? [`Escolha ${classe.periciasAEscolher} perícias da classe.`]
        : []),
      ...(raca && periciasDaRaca.length !== raca.periciasAEscolher
        ? [`Escolha ${raca.periciasAEscolher} perícias da raça.`]
        : []),
    ],
    !comEquipamento || (respondeu(daClasse) && (!antecedenteTemLista || respondeu(doAntecedente))) ? [] : ['Responda todas as escolhas.'],
    nome.trim() ? [] : ['Dê um nome ao personagem.'],
  ]
  const passoPronto = (indice: number) => faltando[indice]!.length === 0
  const podeIrPara = (indice: number) => faltando.slice(0, indice).every((f) => f.length === 0)

  /** As perícias que passam a vir prontas mudam o que sobra para escolher. */
  function escolherRaca(escolhida: Conteudo<DadosDeRaca>) {
    setConteudoDaRaca(escolhida)
    setAtributosDaRaca([])
    setPericiasDaRaca([])
    setPericiasDaClasse([])
  }

  function escolherAntecedente(escolhido: Conteudo<DadosDeAntecedente>) {
    setConteudoDoAntecedente(escolhido)
    setDoAntecedente(null)
    setPericiasDaRaca([])
    setPericiasDaClasse([])
  }

  function escolherClasse(codigo: string) {
    setCodigoDaClasse(codigo)
    setDaClasse(null)
    setPericiasDaClasse([])
  }

  async function rolar() {
    const resultado = await rolagemDeAtributos.executar(personagens.rolarAtributos)
    if (resultado) {
      setRolagem(resultado)
      setDistribuicao({})
    }
  }

  function trocarMetodo(novo: MetodoDeAtributos) {
    setMetodo(novo)
    setDistribuicao({})
  }

  function alternar<T>(lista: T[], item: T, marcado: boolean): T[] {
    return marcado ? [...lista, item] : lista.filter((x) => x !== item)
  }

  async function criar() {
    if (!raca || !classe || !antecedente || !atributosCompletos) return
    const criado = await criacao.executar(() =>
      personagens.criar({
        nome: nome.trim(),
        raca: raca.codigo,
        classe: classe.codigo,
        antecedente: antecedente.codigo,
        metodo,
        atributos: base as Atributos,
        rolagemDeAtributosId: metodo === 'ROLAGEM' ? rolagem?.id : undefined,
        periciasDaClasse,
        periciasDaRaca,
        atributosDaRaca,
        equipamento: comEquipamento
          ? { classe: prontas(daClasse), antecedente: antecedenteTemLista ? prontas(doAntecedente) : [] }
          : undefined,
      }),
    )
    if (criado) navegar(`/personagens/${criado.id}`)
  }

  const ficha = (
    <FichaEmFormacao
      nome={nome.trim()}
      raca={raca?.nome}
      classe={classe}
      antecedente={antecedente?.nome}
      previa={previa.dados}
    />
  )
  // No computador o painel fica ao lado; no celular ele abre embaixo da escolha
  const aoLado = cabeAoLado ? lugarDaExplicacao : undefined
  const fichaEmbaixo = !cabeAoLado && ficha
  const sobreAClasse = classe && (
    <>
      <h3>{classe.nome}</h3>
      <p>{CLASSES[classe.codigo]}</p>
      <p className="discreto">
        Dado de vida d{classe.dadoDeVida}. Escolhe {classe.periciasAEscolher} perícias.
      </p>
    </>
  )

  const ultimo = passo === PASSOS.length - 1

  return (
    <div className={estilo.pagina}>
      <h1>Criar personagem</h1>

      <ol className={estilo.passos}>
        {PASSOS.map((titulo, i) => (
          <li key={titulo}>
            <button
              type="button"
              className={estilo.botaoDoPasso}
              aria-current={i === passo ? 'step' : undefined}
              data-pronto={i !== passo && passoPronto(i) && podeIrPara(i) ? true : undefined}
              disabled={!podeIrPara(i)}
              onClick={() => setPasso(i)}
            >
              <span className={estilo.numeroDoPasso}>{i + 1}</span>
              <span className={estilo.nomeDoPasso}>{titulo}</span>
            </button>
          </li>
        ))}
      </ol>

      <div className={estilo.lados}>
        <section className={`folha ${estilo.conteudo}`} aria-labelledby="titulo-do-passo">
          <h2 id="titulo-do-passo">{PASSOS[passo]}</h2>

          {passo === 0 && (
            <Escolha nome={raca?.nome}>
              <ListaComCriar
                tipo="RACA"
                singular="raça"
                campos={camposDaRaca(idiomas, ferramentas)}
                entrada={entradaDeRaca}
                detalhe={(r) => (
                  <div className={estilo.explicacao}>
                    {cabeAoLado && <h3>{r.nome}</h3>}
                    {RACAS[r.codigo] && <p>{RACAS[r.codigo]}</p>}
                    <DetalheDaRaca raca={r} />
                    {fichaEmbaixo}
                  </div>
                )}
                abertaDeInicio={raca?.codigo}
                aoLado={aoLado}
                aoAbrir={(r) => r.codigo !== raca?.codigo && escolherRaca(r)}
                aoSalvar={(r, nova) => (nova || r.codigo === raca?.codigo) && escolherRaca(r)}
              />
            </Escolha>
          )}

          {passo === 1 && (
            <fieldset className={estilo.opcoes}>
              <legend className="so-leitor">Classe</legend>
              {classes.map((c) => (
                <Fragment key={c.codigo}>
                  <label className={estilo.opcao} data-escolhida={c.codigo === codigoDaClasse || undefined}>
                    <input type="radio" name="classe" checked={c.codigo === codigoDaClasse} onChange={() => escolherClasse(c.codigo)} />
                    <span className={estilo.nomeDaOpcao}>{c.nome}</span>
                    <span>Dado de vida d{c.dadoDeVida}</span>
                    <span className="discreto">
                      Salvaguardas de {c.salvaguardas.map((a) => infoDoAtributo(a).nome).join(' e ')}. Escolhe{' '}
                      {c.periciasAEscolher} perícias.
                    </span>
                  </label>
                  {!cabeAoLado && c.codigo === codigoDaClasse && (
                    <div className={`${estilo.explicacao} ${estilo.embaixo}`} aria-live="polite">
                      {sobreAClasse}
                      {ficha}
                    </div>
                  )}
                </Fragment>
              ))}
            </fieldset>
          )}

          {passo === 2 && (
            <Escolha nome={antecedente?.nome}>
              <ListaComCriar
                tipo="ANTECEDENTE"
                singular="antecedente"
                campos={camposDoAntecedente(idiomas, ferramentas)}
                entrada={entradaDeAntecedente}
                detalhe={(a) => (
                  <div className={estilo.explicacao}>
                    {cabeAoLado && <h3>{a.nome}</h3>}
                    {ANTECEDENTES[a.codigo] && <p>{ANTECEDENTES[a.codigo]}</p>}
                    <DetalheDoAntecedente antecedente={a} />
                    {fichaEmbaixo}
                  </div>
                )}
                abertaDeInicio={antecedente?.codigo}
                aoLado={aoLado}
                aoAbrir={(a) => a.codigo !== antecedente?.codigo && escolherAntecedente(a)}
                aoSalvar={(a, novo) => (novo || a.codigo === antecedente?.codigo) && escolherAntecedente(a)}
              />
            </Escolha>
          )}

          {passo === 3 && (
            <PassoAtributos
              raca={raca}
              metodo={metodo}
              trocarMetodo={trocarMetodo}
              valores={valores}
              distribuicao={distribuicao}
              distribuir={(atributo, indice) => setDistribuicao((d) => ({ ...d, [atributo]: indice }))}
              compra={compra}
              comprar={(atributo, valor) => setCompra((c) => ({ ...c, [infoDoAtributo(atributo).chave]: valor }))}
              rolagem={rolagem}
              rolar={rolar}
              rolando={rolagemDeAtributos.ocupado}
              erroDaRolagem={rolagemDeAtributos.erro}
              escolhidosDaRaca={atributosDaRaca}
              escolherDaRaca={(atributo, marcado) => setAtributosDaRaca((l) => alternar(l, atributo, marcado))}
              base={base}
              previa={previa.dados}
            />
          )}

          {passo === 4 && classe && (
            <div className={estilo.passo}>
              {periciasProntas.size > 0 && (
                <p>
                  Já vêm prontas: <strong>{nomesDasPericias([...periciasProntas])}</strong>.
                </p>
              )}
              <GrupoDePericias
                titulo={`Da classe: escolha ${classe.periciasAEscolher}`}
                opcoes={opcoesDaClasse}
                marcadas={periciasDaClasse}
                limite={classe.periciasAEscolher}
                bloqueadas={(p) => periciasProntas.has(p) || (escolhidas.has(p) && !periciasDaClasse.includes(p))}
                alternar={(p, marcado) => setPericiasDaClasse((l) => alternar(l, p, marcado))}
              />
              {raca && raca.periciasAEscolher > 0 && (
                <GrupoDePericias
                  titulo={`Da raça: escolha ${raca.periciasAEscolher}`}
                  opcoes={Object.keys(PERICIAS) as Pericia[]}
                  marcadas={periciasDaRaca}
                  limite={raca.periciasAEscolher}
                  bloqueadas={(p) => periciasProntas.has(p) || (escolhidas.has(p) && !periciasDaRaca.includes(p))}
                  alternar={(p, marcado) => setPericiasDaRaca((l) => alternar(l, p, marcado))}
                />
              )}
            </div>
          )}

          {passo === 5 && classe && antecedente && (
            <div className={estilo.passo}>
              <label className={estilo.marcar}>
                <input type="checkbox" checked={comEquipamento} onChange={(e) => setComEquipamento(e.target.checked)} />
                Começar com o equipamento da classe e do antecedente
              </label>
              {comEquipamento ? (
                <>
                  <PassoEquipamento de={classe.codigo} nome={classe.nome} respostas={daClasse ?? []} responder={setDaClasse} />
                  {antecedenteTemLista ? (
                    <PassoEquipamento
                      de={antecedente.codigo}
                      nome={antecedente.nome}
                      respostas={doAntecedente ?? []}
                      responder={setDoAntecedente}
                    />
                  ) : (
                    <p className="discreto">{antecedente.nome} não tem lista de equipamento: acrescente o que faltar no inventário.</p>
                  )}
                </>
              ) : (
                <p className="discreto">Ele começa de mochila vazia. Você compra e acrescenta tudo no inventário.</p>
              )}
            </div>
          )}

          {passo === 6 && (
            <div className={estilo.passo}>
              <label className="campo">
                <span>Nome do personagem</span>
                <input value={nome} maxLength={TAMANHO_MAXIMO_DO_NOME} onChange={(e) => setNome(e.target.value)} />
              </label>
              <dl className={estilo.resumo}>
                <dt>Raça</dt>
                <dd>{raca?.nome}</dd>
                <dt>Classe</dt>
                <dd>{classe?.nome}</dd>
                <dt>Antecedente</dt>
                <dd>{antecedente?.nome}</dd>
                <dt>Perícias</dt>
                <dd>{nomesDasPericias([...periciasProntas, ...periciasDaClasse, ...periciasDaRaca])}</dd>
              </dl>
              <Erro erro={criacao.erro} />
            </div>
          )}

          {passo > 2 && fichaEmbaixo}

          <div className={estilo.rodape}>
            {faltando[passo]!.length > 0 && <p className="discreto">{faltando[passo]!.join(' ')}</p>}
            <div className={estilo.botoes}>
              {passo > 0 && (
                <button type="button" className="botao botao-contorno" onClick={() => setPasso(passo - 1)}>
                  Voltar
                </button>
              )}
              {ultimo ? (
                <button
                  type="button"
                  className="botao"
                  disabled={!faltando.every((f) => f.length === 0) || criacao.ocupado}
                  onClick={() => void criar()}
                >
                  {criacao.ocupado ? 'Criando…' : 'Criar personagem'}
                </button>
              ) : (
                <button type="button" className="botao" disabled={!passoPronto(passo)} onClick={() => setPasso(passo + 1)}>
                  Continuar
                </button>
              )}
            </div>
          </div>
        </section>
        {cabeAoLado && (
          <aside className={`folha ${estilo.painel}`} aria-label="Sua escolha e a ficha">
            <div ref={setLugarDaExplicacao} className={estilo.explicacao} aria-live="polite">
              {passo === 1 && sobreAClasse}
            </div>
            {ficha}
          </aside>
        )}
      </div>
    </div>
  )
}

/** null: a pessoa ainda não abriu as escolhas. */
const respondeu = (respostas: Respostas | null) =>
  respostas !== null && respostas.length > 0 && respostas.every((r) => r !== undefined && r.livres.every(Boolean))
const prontas = (respostas: Respostas | null) => (respostas ?? []).flatMap((r) => (r ? [r] : []))

/** O que já foi escolhido fica à vista enquanto a pessoa lê as outras opções. */
function Escolha({ nome, children }: { nome?: string; children: ReactNode }) {
  return (
    <div className={estilo.passo}>
      <p role="status">
        Escolha: <strong>{nome ?? 'nenhuma ainda'}</strong>
      </p>
      {children}
    </div>
  )
}

function GrupoDePericias(props: {
  titulo: string
  opcoes: Pericia[]
  marcadas: Pericia[]
  limite: number
  bloqueadas: (pericia: Pericia) => boolean
  alternar: (pericia: Pericia, marcado: boolean) => void
}) {
  const cheio = props.marcadas.length >= props.limite
  const ordenadas = [...props.opcoes].sort((a, b) => PERICIAS[a].nome.localeCompare(PERICIAS[b].nome, 'pt-BR'))
  return (
    <fieldset className={estilo.pericias}>
      <legend>
        {props.titulo} <span className="discreto">({props.marcadas.length} marcadas)</span>
      </legend>
      {ordenadas.map((p) => {
        const marcada = props.marcadas.includes(p)
        return (
          <label key={p} className={marcada ? 'grifado' : undefined}>
            <input
              type="checkbox"
              checked={marcada}
              disabled={!marcada && (cheio || props.bloqueadas(p))}
              onChange={(e) => props.alternar(p, e.target.checked)}
            />
            {PERICIAS[p].nome}
            <span className="discreto"> ({infoDoAtributo(PERICIAS[p].atributo).sigla})</span>
          </label>
        )
      })}
    </fieldset>
  )
}
