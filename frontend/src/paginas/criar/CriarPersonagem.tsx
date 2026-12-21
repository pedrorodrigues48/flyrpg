import { useState } from 'react'
import { useNavigate } from 'react-router'
import { compendio, personagens } from '../../api/fly'
import type {
  Antecedente, Atributo, Atributos, Classe, MetodoDeAtributos, Pericia, Raca, RolagemDeAtributos,
} from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { ATRIBUTOS, infoDoAtributo, metros, PERICIAS, sinal } from '../../util/formato'
import { PONTOS_DA_COMPRA, pontosGastos, VALORES_PADRAO } from '../../util/regras'
import { useAcao, useCarregar } from '../../util/usarDados'
import { useTema } from '../../tema/tema'
import estilo from './CriarPersonagem.module.css'
import { PassoAtributos, type Distribuicao } from './PassoAtributos'

const PASSOS = ['Raça', 'Classe', 'Antecedente', 'Atributos', 'Perícias', 'Nome']
const TAMANHO_MAXIMO_DO_NOME = 60
const COMPRA_INICIAL: Atributos = { forca: 8, destreza: 8, constituicao: 8, inteligencia: 8, sabedoria: 8, carisma: 8 }

type Compendio = { racas: Raca[]; classes: Classe[]; antecedentes: Antecedente[] }

async function carregarCompendio(): Promise<Compendio> {
  const [racas, classes, antecedentes] = await Promise.all([
    compendio.racas(),
    compendio.classes(),
    compendio.antecedentes(),
  ])
  return { racas, classes, antecedentes }
}

function bonusDaRaca(raca: Raca): string {
  const partes = Object.entries(raca.bonusDeAtributo).map(
    ([atributo, valor]) => `${sinal(valor)} ${infoDoAtributo(atributo as Atributo).nome}`,
  )
  if (raca.atributosAEscolher) partes.push(`+1 em ${raca.atributosAEscolher} à escolha`)
  return partes.join(', ')
}

function nomesDasPericias(pericias: Pericia[]): string {
  return pericias.map((p) => PERICIAS[p].nome).join(', ')
}

/** Criação de personagem em seis passos; a API confere tudo de novo ao criar. */
export function CriarPersonagem() {
  // Por enquanto todo personagem novo é de D&D 5e: a criação já usa o tema dele
  useTema('dnd5e')
  const navegar = useNavigate()
  const dados = useCarregar(carregarCompendio, 'compendio-de-criacao')
  const criacao = useAcao()
  const rolagemDeAtributos = useAcao()

  const [passo, setPasso] = useState(0)
  const [codigoDaRaca, setCodigoDaRaca] = useState('')
  const [codigoDaClasse, setCodigoDaClasse] = useState('')
  const [codigoDoAntecedente, setCodigoDoAntecedente] = useState('')
  const [metodo, setMetodo] = useState<MetodoDeAtributos>('VALORES_PADRAO')
  const [distribuicao, setDistribuicao] = useState<Distribuicao>({})
  const [compra, setCompra] = useState<Atributos>(COMPRA_INICIAL)
  const [rolagem, setRolagem] = useState<RolagemDeAtributos | null>(null)
  const [atributosDaRaca, setAtributosDaRaca] = useState<Atributo[]>([])
  const [periciasDaClasse, setPericiasDaClasse] = useState<Pericia[]>([])
  const [periciasDaRaca, setPericiasDaRaca] = useState<Pericia[]>([])
  const [nome, setNome] = useState('')

  if (!dados.dados) {
    return dados.erro ? <Erro erro={dados.erro} /> : <Carregando />
  }

  const { racas, classes, antecedentes } = dados.dados
  const raca = racas.find((r) => r.codigo === codigoDaRaca)
  const classe = classes.find((c) => c.codigo === codigoDaClasse)
  const antecedente = antecedentes.find((a) => a.codigo === codigoDoAntecedente) ?? antecedentes[0]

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
  const atributosCompletos = ATRIBUTOS.every((a) => base[a.chave] !== undefined)

  const periciasProntas = new Set<Pericia>([...(raca?.pericias ?? []), ...(antecedente?.pericias ?? [])])
  const escolhidas = new Set<Pericia>([...periciasDaClasse, ...periciasDaRaca])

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
    nome.trim() ? [] : ['Dê um nome ao personagem.'],
  ]
  const passoPronto = (indice: number) => faltando[indice]!.length === 0
  const podeIrPara = (indice: number) => faltando.slice(0, indice).every((f) => f.length === 0)

  function escolherRaca(codigo: string) {
    setCodigoDaRaca(codigo)
    setAtributosDaRaca([])
    setPericiasDaRaca([])
  }

  function escolherClasse(codigo: string) {
    setCodigoDaClasse(codigo)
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
      }),
    )
    if (criado) navegar(`/personagens/${criado.id}`)
  }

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
              {titulo}
            </button>
          </li>
        ))}
      </ol>

      <section className={`folha ${estilo.conteudo}`} aria-labelledby="titulo-do-passo">
        <h2 id="titulo-do-passo">{PASSOS[passo]}</h2>

        {passo === 0 && (
          <fieldset className={estilo.opcoes}>
            <legend className="so-leitor">Raça</legend>
            {racas.map((r) => (
              <label key={r.codigo} className={estilo.opcao} data-escolhida={r.codigo === codigoDaRaca || undefined}>
                <input type="radio" name="raca" checked={r.codigo === codigoDaRaca} onChange={() => escolherRaca(r.codigo)} />
                <span className={estilo.nomeDaOpcao}>{r.nome}</span>
                <span>{bonusDaRaca(r)}</span>
                <span className="discreto">
                  Deslocamento {metros(r.deslocamento)}
                  {r.pericias.length > 0 && `. Já sabe ${nomesDasPericias(r.pericias)}`}
                  {r.periciasAEscolher > 0 && `. Escolhe ${r.periciasAEscolher} perícias`}
                  {r.pvExtraPorNivel > 0 && `. +${r.pvExtraPorNivel} PV por nível`}
                </span>
              </label>
            ))}
          </fieldset>
        )}

        {passo === 1 && (
          <fieldset className={estilo.opcoes}>
            <legend className="so-leitor">Classe</legend>
            {classes.map((c) => (
              <label key={c.codigo} className={estilo.opcao} data-escolhida={c.codigo === codigoDaClasse || undefined}>
                <input type="radio" name="classe" checked={c.codigo === codigoDaClasse} onChange={() => escolherClasse(c.codigo)} />
                <span className={estilo.nomeDaOpcao}>{c.nome}</span>
                <span>Dado de vida d{c.dadoDeVida}</span>
                <span className="discreto">
                  Salvaguardas de {c.salvaguardas.map((a) => infoDoAtributo(a).nome).join(' e ')}. Escolhe{' '}
                  {c.periciasAEscolher} perícias.
                </span>
              </label>
            ))}
          </fieldset>
        )}

        {passo === 2 && (
          <fieldset className={estilo.opcoes}>
            <legend className="so-leitor">Antecedente</legend>
            {antecedentes.map((a) => (
              <label key={a.codigo} className={estilo.opcao} data-escolhida={a.codigo === antecedente?.codigo || undefined}>
                <input
                  type="radio"
                  name="antecedente"
                  checked={a.codigo === antecedente?.codigo}
                  onChange={() => setCodigoDoAntecedente(a.codigo)}
                />
                <span className={estilo.nomeDaOpcao}>{a.nome}</span>
                <span className="discreto">Perícias: {nomesDasPericias(a.pericias)}</span>
              </label>
            ))}
            {antecedentes.length === 1 && (
              <p className="discreto">O SRD 5.1, o conteúdo livre de D&amp;D, traz só este antecedente.</p>
            )}
          </fieldset>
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
              opcoes={classe.opcoesDePericia}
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

        {passo === 5 && (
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
