import { useState } from 'react'
import { agentes, type AtributosDoOp, type ClasseDoOp, type PedidoDeAgente } from '../../api/op'
import { Carregando } from '../../componentes/Carregando'
import { ListaDeConteudo } from '../../componentes/conteudo/ListaDeConteudo'
import { Erro } from '../../componentes/Erro'
import { useNavigate } from '../../sistemas/navegacao'
import { MarcaDaClasse } from '../../sistemas/op/Cracha'
import { Passos } from '../../sistemas/op/Passos'
import { useAcao, useCarregar } from '../../util/usarDados'
import { useCabeAoLado } from '../../util/usarJanela'
import estilo from './CriarAgente.module.css'
import { DetalheDaArma, DetalheDaOrigem, DetalheDoItem, DetalheDoPoder, DetalheDoRitual } from './Detalhes'
import { entradaDeArma, entradaDeItem, entradaDeOrigem, entradaDePoder, entradaDeRitual } from './entradas'
import { Escolher } from './Escolher'
import { FichaEmBranco } from './FichaEmBranco'
import { MarcarPericias } from './MarcarPericias'
import { ATRIBUTOS_DO_OP, ELEMENTOS, nomeDaPericia, nomesDePericias, TIPOS_DE_ITEM } from './nomes'

const NOME_MAXIMO = 60
const CONCEITO_MAXIMO = 200
const COMECO: AtributosDoOp = { agilidade: 1, forca: 1, intelecto: 1, presenca: 1, vigor: 1 }
/** O que cada atributo faz, para quem nunca jogou. */
const PARA_QUE: Record<keyof AtributosDoOp, string> = {
  agilidade: 'Defesa, pontaria, reflexos e furtividade', forca: 'golpes, dano corpo a corpo e quanto carrega',
  intelecto: 'investigar, conhecimentos e mais perícias', presenca: 'pontos de Esforço, vontade, percepção e conversa',
  vigor: 'pontos de Vida e resistir ao corpo',
}
const GRUPOS_DE_ITEM = Object.fromEntries(Object.values(TIPOS_DE_ITEM).map((g) => [g, g]))

type Passo = 'Conceito' | 'Atributos' | 'Origem' | 'Classe' | 'Perícias' | 'Rituais' | 'Equipamento' | 'Nome'

/** Do conceito ao nome, com a ficha se preenchendo do lado. A API diz os números e confere tudo de novo ao criar. */
export function CriarAgente() {
  const navegar = useNavigate()
  const catalogo = useCarregar(agentes.catalogo, 'catalogo-do-op')
  const criacao = useAcao()
  const cabeAoLado = useCabeAoLado()
  const [lugar, setLugar] = useState<HTMLElement | null>(null)
  const [passo, setPasso] = useState<Passo>('Conceito')
  const [escolhas, setEscolhas] = useState<PedidoDeAgente>({ atributos: COMECO })
  const mudar = (parte: PedidoDeAgente) => setEscolhas((e) => ({ ...e, ...parte }))

  // O nome e o conceito não mudam número nenhum
  const doPedido: PedidoDeAgente = { ...escolhas, nome: undefined, conceito: undefined }
  const { dados: previa } = useCarregar(() => agentes.previa(doPedido), JSON.stringify(doPedido))

  if (!catalogo.dados) return catalogo.erro ? <Erro erro={catalogo.erro} /> : <Carregando />
  const cat = catalogo.dados
  const atributos = escolhas.atributos ?? COMECO
  const origem = cat.origens.find((o) => o.codigo === escolhas.origem)
  const classe = cat.classes.find((c) => c.codigo === escolhas.classe)
  const pericias = escolhas.pericias ?? []
  const peritas = escolhas.peritas ?? []
  const rituais = escolhas.rituais ?? []
  const itens = escolhas.itens ?? []
  const regras = previa?.pericias
  const jaTem = regras ? [...regras.daOrigem, ...regras.daClasse] : []
  const faltaUmaDe = regras?.escolhas.filter((grupo) => !grupo.some((p) => pericias.includes(p) || jaTem.includes(p))) ?? []
  const umaDe = (grupo: string[]) => grupo.map((p) => nomeDaPericia(cat, p)).join(' ou ')

  const passos: Passo[] = ['Conceito', 'Atributos', 'Origem', 'Classe', 'Perícias', ...(classe?.codigo === 'OCULTISTA' ? ['Rituais' as const] : []), 'Equipamento', 'Nome']
  const faltando: Record<Passo, string[]> = {
    Conceito: [],
    Atributos: previa?.errosDeAtributo ?? ['Distribua os pontos'],
    Origem: !origem ? ['Escolha a origem'] : previa?.pedePoderParanormal && !escolhas.poderParanormal ? ['Escolha o poder paranormal'] : [],
    Classe: classe ? [] : ['Escolha a classe'],
    Perícias: !regras ? ['Escolha as perícias'] : [
      ...(pericias.length === regras.total ? [] : [`Marque ${regras.total} perícias`]),
      ...faltaUmaDe.map((g) => `Uma delas precisa ser ${umaDe(g)}`),
      ...(peritas.length === (previa?.peritas ?? 0) ? [] : ['Marque as duas do Perito']),
    ],
    Rituais: rituais.length === (previa?.rituais ?? 0) ? [] : [`Escolha ${previa?.rituais} rituais`],
    // Daqui para a frente o resto já está certo: o que a API ainda reclama é do equipamento
    Equipamento: previa?.faltam ?? [],
    Nome: escolhas.nome?.trim() ? [] : ['Dê um nome ao agente'],
  }
  const podeIrPara = (alvo: Passo) => passos.slice(0, passos.indexOf(alvo)).every((p) => faltando[p].length === 0)
  const indice = passos.indexOf(passo)
  const ultimo = indice === passos.length - 1

  function ir(alvo: Passo) {
    setPasso(alvo)
    window.scrollTo(0, 0)
  }

  /** As perícias que já vêm mudam com a origem e a classe. */
  const semPericias: PedidoDeAgente = { pericias: undefined, peritas: undefined }

  function mudarItem(codigo: string, quantidade: number) {
    mudar({
      itens: quantidade === 0 ? itens.filter((i) => i.codigo !== codigo)
        : itens.some((i) => i.codigo === codigo) ? itens.map((i) => (i.codigo === codigo ? { ...i, quantidade } : i))
          : [...itens, { codigo, quantidade }],
    })
  }

  async function criar() {
    const criado = await criacao.executar(() => agentes.criar({ ...escolhas, nome: escolhas.nome?.trim() }))
    if (criado) navegar(`/personagens/${criado.id}`)
  }

  const aoLado = cabeAoLado ? lugar : undefined
  const ficha = <FichaEmBranco nome={escolhas.nome?.trim() ?? ''} origem={origem?.nome} classe={classe} atributos={atributos} previa={previa} catalogo={cat} />
  const nomeDoItem = (codigo: string) => (cat.armas.find((a) => a.codigo === codigo) ?? cat.itens.find((i) => i.codigo === codigo))?.nome ?? codigo

  return (
    <div className={estilo.pagina}>
      <h1>Criar agente</h1>
      <ol className={estilo.abas}>
        {passos.map((p, i) => (
          <li key={p}>
            <button type="button" aria-current={p === passo ? 'step' : undefined} disabled={!podeIrPara(p)} onClick={() => ir(p)}>
              <span>{i + 1}</span>
              <span className={estilo.nomeDoPasso}>{p}</span>
            </button>
          </li>
        ))}
      </ol>
      <div className={estilo.pasta}>
        <section className={`ds-folha ${estilo.folha}`} aria-labelledby="titulo-do-passo">
          <h2 id="titulo-do-passo">{passo}</h2>

          {passo === 'Conceito' && (
            <label className="ds-campo">
              <span>Quem é esta pessoa, em uma frase? Pode deixar para depois.</span>
              <textarea
                rows={3} maxLength={CONCEITO_MAXIMO} value={escolhas.conceito ?? ''} placeholder="Fotógrafa de casamentos que revelou um rosto a mais"
                onChange={(e) => mudar({ conceito: e.target.value })}
              />
            </label>
          )}

          {passo === 'Atributos' && (
            <>
              <p>
                Tudo começa em 1. Suba até 3, e um deles pode descer a 0 para devolver um ponto.{' '}
                <strong role="status">{previa ? sobram(previa.pontosDeAtributo) : ''}</strong>
              </p>
              <ul className={estilo.atributos}>
                {ATRIBUTOS_DO_OP.map((a) => (
                  <li key={a.codigo}>
                    <Passos rotulo={a.nome} valor={atributos[a.chave]} minimo={0} maximo={3} mudar={(v) => mudar({ atributos: { ...atributos, [a.chave]: v } })} />
                    <p>{PARA_QUE[a.chave]}</p>
                  </li>
                ))}
              </ul>
            </>
          )}

          {passo === 'Origem' && (
            <>
              <Escolher
                titulo="Origem" singular="origem" itens={cat.origens} entrada={entradaDeOrigem(cat)} exemplo="médica, polícia"
                detalhe={(o) => <DetalheDaOrigem origem={o} catalogo={cat} />} aoLado={aoLado}
                escolhidos={escolhas.origem ? [escolhas.origem] : []} mudar={([o]) => mudar({ origem: o, poderParanormal: undefined, ...semPericias })}
              />
              {previa?.pedePoderParanormal && (
                <Escolher
                  titulo="Poder paranormal da origem" singular="poder" itens={cat.poderes.filter((p) => p.tipo === 'PARANORMAL')} entrada={entradaDePoder}
                  detalhe={(p) => <DetalheDoPoder poder={p} />} grupos={ELEMENTOS} nomeDosGrupos="Elemento"
                  escolhidos={escolhas.poderParanormal ? [escolhas.poderParanormal] : []} mudar={([p]) => mudar({ poderParanormal: p })}
                />
              )}
            </>
          )}

          {passo === 'Classe' && (
            <fieldset className={estilo.classes}>
              <legend className="so-leitor">Classe</legend>
              {cat.classes.map((c) => (
                <label key={c.codigo} data-escolhida={c.codigo === escolhas.classe || undefined}>
                  <input
                    type="radio" name="classe" checked={c.codigo === escolhas.classe}
                    onChange={() => mudar({ classe: c.codigo as ClasseDoOp, rituais: undefined, ...semPericias })}
                  />
                  <MarcaDaClasse classe={c.codigo} />
                  <span className={estilo.nomeDaClasse}>{c.nome}</span>
                  <span>{c.descricao}</span>
                  <span>
                    Começa com {c.pv} de Vida mais o Vigor, {c.pe} de Esforço mais a Presença e {c.sanidade} de Sanidade.
                  </span>
                  <span>
                    <strong>{c.habilidade}.</strong> {c.oQueAHabilidadeFaz}
                  </span>
                </label>
              ))}
            </fieldset>
          )}

          {passo === 'Perícias' && regras && (
            <>
              {jaTem.length > 0 && (
                <p>
                  Já vêm com você: <strong>{nomesDePericias(cat, jaTem)}</strong>.
                </p>
              )}
              {regras.escolhas.map((g) => <p key={g.join()}>Uma das que marcar precisa ser {umaDe(g)}.</p>)}
              <MarcarPericias
                titulo="Perícias treinadas" catalogo={cat} opcoes={cat.pericias.map((p) => p.codigo).filter((p) => !jaTem.includes(p))} limite={regras.total}
                marcadas={pericias} mudar={(p) => mudar({ pericias: p, peritas: peritas.filter((x) => p.includes(x) || jaTem.includes(x)) })}
              />
              {previa.peritas > 0 && (
                <MarcarPericias
                  titulo="Do Perito: nestas você gasta Esforço para somar um dado" catalogo={cat} limite={previa.peritas} marcadas={peritas}
                  opcoes={[...jaTem, ...pericias].filter((p) => p !== 'LUTA' && p !== 'PONTARIA')} mudar={(p) => mudar({ peritas: p })}
                />
              )}
            </>
          )}

          {passo === 'Rituais' && (
            <Escolher
              titulo="Rituais" singular="ritual" itens={cat.rituais.filter((r) => r.circulo === 1)} entrada={entradaDeRitual} limite={previa?.rituais ?? 3}
              detalhe={(r) => <DetalheDoRitual ritual={r} />} grupos={ELEMENTOS} nomeDosGrupos="Elemento" aoLado={aoLado}
              escolhidos={rituais} mudar={(r) => mudar({ rituais: r })}
            />
          )}

          {passo === 'Equipamento' && (
            <>
              <p>
                {previa?.ficha && `Cabem ${previa.ficha.carga.limite} espaços sem pesar; você usou ${previa.ficha.carga.usada}. `}
                Como recruta, até {cat.patentes[0]!.porCategoria[0]} itens de categoria I. O que não pesa na categoria é livre.
              </p>
              {itens.length > 0 && (
                <ul className={estilo.levando} aria-label="O que está levando">
                  {itens.map((i) => (
                    <li key={i.codigo}>
                      <Passos rotulo={nomeDoItem(i.codigo)} valor={i.quantidade} minimo={0} maximo={20} mudar={(q) => mudarItem(i.codigo, q)} />
                    </li>
                  ))}
                </ul>
              )}
              <ListaDeEquipamento catalogo={cat} leva={itens.map((i) => i.codigo)} por={(codigo) => mudarItem(codigo, (itens.find((i) => i.codigo === codigo)?.quantidade ?? 0) + 1)} />
              <p>Vestimentas e utensílios ajudam numa perícia: escolha qual depois, no inventário.</p>
            </>
          )}

          {passo === 'Nome' && (
            <>
              <label className="ds-campo">
                <span>Nome do agente</span>
                <input value={escolhas.nome ?? ''} maxLength={NOME_MAXIMO} autoComplete="off" onChange={(e) => mudar({ nome: e.target.value })} />
              </label>
              <Erro erro={criacao.erro} />
            </>
          )}

          <div className={estilo.rodape}>
            {faltando[passo].length > 0 && <p>{faltando[passo].join('. ')}.</p>}
            <div>
              {indice > 0 && (
                <button type="button" className="ds-botao ds-botao--contorno" onClick={() => ir(passos[indice - 1]!)}>
                  Voltar
                </button>
              )}
              {ultimo ? (
                <button type="button" className="ds-botao" disabled={faltando.Nome.length > 0 || !podeIrPara('Nome') || criacao.ocupado} onClick={() => void criar()}>
                  {criacao.ocupado ? 'Criando…' : 'Criar agente'}
                </button>
              ) : (
                <button type="button" className="ds-botao" disabled={faltando[passo].length > 0} onClick={() => ir(passos[indice + 1]!)}>
                  Continuar
                </button>
              )}
            </div>
          </div>
        </section>

        <aside className={`ds-folha ${estilo.lado}`} aria-label="A ficha até aqui">
          {cabeAoLado && <div ref={setLugar} className={estilo.explicacao} aria-live="polite" />}
          {ficha}
        </aside>
      </div>
    </div>
  )
}

function sobram(pontos: number) {
  if (pontos === 0) return 'Todos os pontos no lugar.'
  if (pontos < 0) return `Passou ${-pontos}.`
  return pontos === 1 ? 'Sobra 1 ponto.' : `Sobram ${pontos} pontos.`
}

function ListaDeEquipamento({ catalogo, leva, por }: { catalogo: Parameters<typeof FichaEmBranco>[0]['catalogo']; leva: string[]; por: (codigo: string) => void }) {
  const [busca, setBusca] = useState('')
  const [aberta, setAberta] = useState<string | null>(null)
  return (
    <ListaDeConteudo
      singular="item" entradas={[...catalogo.armas.map(entradaDeArma), ...catalogo.itens.map(entradaDeItem)] as ReturnType<typeof entradaDeItem>[]}
      busca={busca} aoBuscar={setBusca} exemplo="lanterna, pistola" grupos={GRUPOS_DE_ITEM} nomeDosGrupos="O quê" aberta={aberta} aoAbrir={setAberta}
      detalhe={(item) => {
        const arma = catalogo.armas.find((a) => a.codigo === item.codigo)
        return (
          <>
            {arma ? <DetalheDaArma arma={arma} catalogo={catalogo} /> : <DetalheDoItem item={item} />}
            <div>
              <button type="button" className="ds-botao ds-botao--pequeno" onClick={() => por(item.codigo)}>
                {leva.includes(item.codigo) ? `Mais um: ${item.nome}` : `Levar ${item.nome}`}
              </button>
            </div>
          </>
        )
      }}
    />
  )
}
