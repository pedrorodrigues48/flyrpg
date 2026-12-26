import { useState } from 'react'
import { ataques as api, conteudos, inventario } from '../../api/fly'
import type {
  Ataque, AtaqueRolado, Ataques as DadosDosAtaques, Caracteristicas, FormaDeAtaque, JeitoDeAtacar, Modo, PedidoDeAtaque, PedidoDeConteudo, TipoDeEfeito,
} from '../../api/tipos'
import { camposDoItem, rascunhoNovo, type Rascunho } from '../../componentes/conteudo/campos'
import { FormularioDeConteudo } from '../../componentes/conteudo/FormularioDeConteudo'
import { Erro } from '../../componentes/Erro'
import { IconeD20 } from '../../componentes/icones/Icones'
import { useBandeja } from '../../dados/contexto'
import { danoEscrito, metros, sinal } from '../../util/formato'
import { useAcao, useCarregar } from '../../util/usarDados'
import { useDoPersonagem } from './contexto'
import estilo from './Ataques.module.css'

const JEITOS: Record<JeitoDeAtacar, string> = {
  CORPO_A_CORPO: 'corpo a corpo',
  DUAS_MAOS: 'com as duas mãos',
  ARREMESSO: 'arremessada',
  DISPARO: 'disparo',
}
const MODOS: Partial<Record<Modo, string | null>> = { NORMAL: null, VANTAGEM: 'Vantagem', DESVANTAGEM: 'Desvantagem' }

/** As armas do inventário prontas para usar: um clique rola o ataque e o dano. */
export function Ataques() {
  const { id, estado, caracteristicas, recarregarMagias } = useDoPersonagem()
  const bandeja = useBandeja()
  // As condições mudam a vantagem e uma Fúria muda o dano: quando mudam, os ataques carregam de novo
  const condicoes = [...(estado?.condicoes.map((c) => c.codigo) ?? []), estado?.exaustao].join()
  const lista = useCarregar(() => api.ver(id), `ataques-${id}-${condicoes}-${oQueVale(caracteristicas.dados)}`)
  const acao = useAcao()
  const [rolado, setRolado] = useState<{ codigo: string; jeito: JeitoDeAtacar; resultado: AtaqueRolado } | null>(null)
  const [criando, setCriando] = useState(false)
  /** Os danos a mais marcados, por arma: "adaga ladino/ataque-furtivo". */
  const [marcados, setMarcados] = useState<string[]>([])
  const marca = (ataque: Ataque, chave: string) => `${ataque.codigo} ${chave}`

  async function atacar(ataque: Ataque, forma: Omit<PedidoDeAtaque, 'modo'>) {
    const extras = ataque.extras
      .filter((e) => marcados.includes(marca(ataque, e.chave)) && e.jeitos.includes(forma.jeito))
      .map((e) => e.chave)
    const pedido = extras.length ? { ...forma, extras } : forma
    const resultado = await acao.executar(() => api.rolar(id, ataque.codigo, { ...pedido, modo: bandeja.modo }))
    if (!resultado) return
    setRolado({ codigo: ataque.codigo, jeito: forma.jeito, resultado })
    // O ataque entra por último: é ele que aparece em destaque, com o 20 dourado
    for (const extra of resultado.extras) if (extra.rolagem) bandeja.registrar(extra.rolagem)
    if (resultado.dano) bandeja.registrar(resultado.dano)
    bandeja.registrar(resultado.ataque)
  }

  const dados = lista.dados
  return (
    <section aria-labelledby="titulo-ataques" className={estilo.ataques}>
      <div className={estilo.titulo}>
        <h2 id="titulo-ataques" className="ds-titulo">
          Ataques
        </h2>
        {dados && dados.porAcao > 1 && <span className="ds-rotulo">{dados.porAcao} por ação</span>}
      </div>
      <Erro erro={lista.erro ?? acao.erro} />
      {dados?.incapacitado && <p className={estilo.aviso}>Incapacitado: não dá para atacar.</p>}
      <ul className="ds-lista">
        {dados?.ataques.map((ataque) => (
          <li key={ataque.codigo} className={estilo.ataque}>
            {ataque.formas.map((forma) => (
              <Forma
                key={forma.jeito}
                ataque={ataque}
                forma={forma}
                varias={ataque.formas.length > 1}
                parado={acao.ocupado || dados.incapacitado}
                atacar={(pedido) => void atacar(ataque, pedido)}
              />
            ))}
            {ataque.extras.length > 0 && (
              <div className={estilo.danosAMais}>
                {ataque.extras.map((e) => {
                  const texto = `${e.nome} ${danoEscrito(e.dados, e.tipo)}`
                  return e.sempre ? (
                    <span key={e.chave}>+ {texto}</span>
                  ) : (
                    <label key={e.chave}>
                      <input
                        type="checkbox"
                        className="ds-marca"
                        checked={marcados.includes(marca(ataque, e.chave))}
                        onChange={(evento) => {
                          const { checked } = evento.target
                          setMarcados((m) => (checked ? [...m, marca(ataque, e.chave)] : m.filter((x) => x !== marca(ataque, e.chave))))
                        }}
                      />
                      {texto}
                    </label>
                  )
                })}
              </div>
            )}
            {ataque.criticoEm < 20 && <p className={estilo.detalhe}>Crítico com {ataque.criticoEm} ou mais</p>}
            {(ataque.propriedades.length > 0 || MODOS[ataque.modo]) && (
              <p className={estilo.detalhe}>
                {MODOS[ataque.modo] && <strong>{MODOS[ataque.modo]}. </strong>}
                {ataque.propriedades.join(', ')}
              </p>
            )}
            {ataque.avisos.map((aviso) => (
              <p key={aviso} className={estilo.aviso}>
                {aviso}
              </p>
            ))}
            {ataque.especial && (
              <details className={estilo.detalhe}>
                <summary>Regra especial</summary>
                {ataque.especial}
              </details>
            )}
            <div role="status">{rolado?.codigo === ataque.codigo && <Resultado de={rolado.resultado} />}</div>
            {rolado?.codigo === ataque.codigo && dados.destruicaoDivina && podeDestruir(ataque, rolado) && (
              <DestruicaoDivina
                key={rolado.resultado.ataque.id}
                espacos={dados.destruicaoDivina}
                gastar={async (escolha) => {
                  const dano = await acao.executar(() =>
                    api.destruicaoDivina(id, ataque.codigo, { ...escolha, critico: rolado.resultado.critico, jeito: rolado.jeito }),
                  )
                  if (!dano) return null
                  bandeja.registrar(dano)
                  lista.recarregar()
                  recarregarMagias()
                  return dano.total
                }}
                ocupado={acao.ocupado}
              />
            )}
          </li>
        ))}
      </ul>
      {dados?.ataques.length === 1 && !criando && (
        <p className="ds-rotulo">Sem armas no inventário. Ganhe uma na aba Inventário ou crie a sua.</p>
      )}
      {criando ? (
        <CriarArma
          id={id}
          fechar={() => setCriando(false)}
          pronta={() => {
            setCriando(false)
            lista.recarregar()
          }}
        />
      ) : (
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => setCriando(true)}>
          Criar arma
        </button>
      )}
    </section>
  )
}

/** A API diz em quais golpes cabe; o 1 natural sempre erra. */
function podeDestruir(ataque: Ataque, { jeito, resultado }: { jeito: JeitoDeAtacar; resultado: AtaqueRolado }): boolean {
  return ataque.jeitosDaDestruicao.includes(jeito) && !resultado.ataque.umNatural
}

type PropsDaDestruicao = {
  espacos: NonNullable<DadosDosAtaques['destruicaoDivina']>
  /** Devolve o dano, ou null se a API recusou. */
  gastar: (escolha: { circulo: number; dePacto: boolean; mortoVivoOuInfero: boolean }) => Promise<number | null>
  ocupado: boolean
}

/** Aparece depois do golpe: o Paladino decide sabendo que acertou, uma vez por golpe. */
function DestruicaoDivina({ espacos, gastar, ocupado }: PropsDaDestruicao) {
  const [mortoVivoOuInfero, setMortoVivoOuInfero] = useState(false)
  const [dano, setDano] = useState<number | null>(null)
  if (dano !== null) {
    return (
      <p className={estilo.resultado} role="status">
        Destruição Divina: mais <b>{dano}</b> radiante
      </p>
    )
  }
  const livres = espacos.filter((e) => e.disponiveis > 0)
  return (
    <div className={estilo.destruicao} role="group" aria-label="Destruição Divina">
      <strong>Destruição Divina</strong>
      {livres.length === 0 ? (
        <span>Sem espaços de magia. Voltam no descanso longo.</span>
      ) : (
        <>
          <span>Se acertou, gaste um espaço:</span>
          <div className={estilo.espacos}>
            {livres.map((e) => (
              <button
                key={`${e.circulo}-${e.dePacto}`}
                type="button"
                className="ds-botao ds-botao--pequeno"
                disabled={ocupado}
                onClick={() => void gastar({ circulo: e.circulo, dePacto: e.dePacto, mortoVivoOuInfero }).then(setDano)}
              >
                {e.circulo}º{e.dePacto && ' de pacto'}: {e.dano} (resta{e.disponiveis > 1 && 'm'} {e.disponiveis})
              </button>
            ))}
          </div>
          <label>
            <input type="checkbox" className="ds-marca" checked={mortoVivoOuInfero} onChange={(e) => setMortoVivoOuInfero(e.target.checked)} />
            O alvo é morto-vivo ou ínfero (+1d8)
          </label>
        </>
      )}
    </div>
  )
}

/** O que nas características muda um ataque sem sair desta aba. */
function oQueVale(dados: Caracteristicas | undefined): string {
  const todas = dados ? [...dados.classes.flatMap((c) => c.caracteristicas), ...dados.daOrigem, ...dados.talentos] : []
  const ativas = todas.flatMap((c) => c.contadores).filter((c) => c.ativa)
  return [...ativas.map((c) => c.chave), dados?.foraDaConta.length ?? 0].join()
}

type PropsDaForma = {
  ataque: Ataque
  forma: FormaDeAtaque
  varias: boolean
  parado: boolean
  atacar: (pedido: Omit<PedidoDeAtaque, 'modo'>) => void
}

function Forma({ ataque, forma, varias, parado, atacar }: PropsDaForma) {
  const { jeito } = forma
  const principal = ataque.formas[0] === forma
  const alcance = forma.alcanceLongo || forma.alcance > 5 ? metros(forma.alcance) : null
  return (
    <div className={estilo.forma}>
      <button
        type="button"
        className={estilo.rolar}
        disabled={parado}
        aria-label={`Atacar com ${ataque.nome}${varias ? `, ${JEITOS[jeito]}` : ''}`}
        onClick={() => atacar({ jeito })}
      >
        <span className={principal ? estilo.nome : estilo.jeito}>
          {principal ? ataque.nome : JEITOS[jeito]}
          {alcance && <small> {alcance}</small>}
        </span>
        <span className={estilo.bonus}>{sinal(forma.bonus)}</span>
        <span className={estilo.dano}>{forma.dano ? danoEscrito(forma.dano, forma.tipoDeDano) : 'sem dano'}</span>
        <IconeD20 className="ds-bonus__dado" />
      </button>
      {(forma.alcanceLongo || (principal && forma.danoSegundaMao)) && (
        <span className={estilo.extras}>
          {principal && forma.danoSegundaMao && (
            <button type="button" disabled={parado} onClick={() => atacar({ jeito, segundaMao: true })}>
              Segunda mão
            </button>
          )}
          {forma.alcanceLongo && (
            <button type="button" disabled={parado} onClick={() => atacar({ jeito, longe: true })}>
              Longe, até {metros(forma.alcanceLongo)}
            </button>
          )}
        </span>
      )}
    </div>
  )
}

function Resultado({ de: r }: { de: AtaqueRolado }) {
  return (
    <p className={estilo.resultado} data-critico={r.critico || undefined}>
      {r.critico && <strong>Crítico! </strong>}
      Ataque <b>{r.ataque.total}</b>
      {r.ataque.umNatural && ' · 1 natural, errou'}
      {r.danoTotal !== null && (
        <>
          {' '}
          · Dano <b>{r.danoTotal}</b> {r.tipoDeDano && danoEscrito('', r.tipoDeDano).trim()}
        </>
      )}
      {r.extras.map((e) => (
        <span key={e.nome}>
          {' '}
          · {e.nome} <b>{e.total}</b> {e.tipo && danoEscrito('', e.tipo).trim()}
        </span>
      ))}
      {r.extras.length > 0 && r.soma !== null && (
        <>
          {' '}
          · Tudo <b>{r.soma}</b>
        </>
      )}
    </p>
  )
}

/** Numa arma, o mais comum é o bônus de ataque e o de dano: vêm primeiro. */
const CAMPOS = camposDoItem('KG')
  .filter((c) => c.chave !== 'categoria')
  .map((c) => (c.tipo === 'efeitos' ? { ...c, efeitos: [...new Set<TipoDeEfeito>(['ATAQUE', 'DANO', ...c.efeitos!])] } : c))

function armaNova(): Rascunho {
  const rascunho = rascunhoNovo(CAMPOS, '')
  return { ...rascunho, valores: { ...rascunho.valores, categoria: 'ARMA' } }
}

/** Cria a arma e já põe no inventário: quem cria aqui quer usar agora. */
function CriarArma({ id, fechar, pronta }: { id: number; fechar: () => void; pronta: () => void }) {
  const acao = useAcao()
  const [inicial] = useState(armaNova)

  async function salvar(pedido: PedidoDeConteudo) {
    const feito = await acao.executar(async () => {
      const arma = await conteudos.criar('ITEM', pedido)
      return inventario.ganhar(id, arma.codigo, 1)
    })
    if (feito) pronta()
  }

  return (
    <FormularioDeConteudo
      singular="arma"
      campos={CAMPOS}
      inicial={inicial}
      aoSalvar={(pedido) => void salvar(pedido)}
      cancelar={fechar}
      ocupado={acao.ocupado}
      erro={acao.erro}
    />
  )
}
