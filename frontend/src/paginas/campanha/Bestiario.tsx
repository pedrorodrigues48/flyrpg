import { useState } from 'react'
import { Link, useParams } from 'react-router'
import { campanhas, compendio, monstrosDaCampanha } from '../../api/fly'
import type { Atributos, Monstro, PedidoDeConteudo, PedidoDeMonstro } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { CAMPOS_DO_MONSTRO, rascunhoDe, rascunhoNovo, type Rascunho } from '../../componentes/conteudo/campos'
import { FormularioDeConteudo } from '../../componentes/conteudo/FormularioDeConteudo'
import { ListaDeConteudo, type Entrada } from '../../componentes/conteudo/ListaDeConteudo'
import { Erro } from '../../componentes/Erro'
import { temaDoSistema, useTema } from '../../tema/tema'
import { ATRIBUTOS, formatarNumero, metros, sinal } from '../../util/formato'
import { NDS } from '../../util/monstros'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from './Bestiario.module.css'
import folha from './Campanha.module.css'

const chaveDe = (m: Monstro) => m.codigo ?? `p${m.id}`

const entradaDe = (m: Monstro): Entrada<Monstro> => ({
  chave: chaveDe(m),
  nome: m.nome,
  origem: m.proprio ? 'MEU' : 'SRD',
  fonte: m.fonte,
  resumo: `${m.tipo} · ${m.tamanho}`,
  destaque: `ND ${m.nd}`,
  valor: m,
})

/** Os monstros da campanha têm uma rota própria, com os atributos soltos. */
function paraMonstro({ nome, fonte, dados }: PedidoDeConteudo): PedidoDeMonstro {
  const { atributos, ...resto } = dados as { atributos: Atributos } & Omit<PedidoDeMonstro, keyof Atributos | 'nome' | 'fonte'>
  return { ...resto, ...atributos, nome, fonte }
}

/** O bestiário da campanha: monstros do SRD e os do mestre, com busca. */
export function Bestiario() {
  const campanhaId = Number(useParams().id)
  const campanha = useCarregar(() => campanhas.ver(campanhaId), `campanha-${campanhaId}`)
  const srd = useCarregar(compendio.monstros, 'monstros-srd')
  const proprios = useCarregar(() => monstrosDaCampanha.listar(campanhaId), `monstros-${campanhaId}`)
  const acao = useAcao()
  useTema(temaDoSistema(campanha.dados?.sistema))

  const [busca, setBusca] = useState('')
  const [aberto, setAberto] = useState<Monstro | null>(null)
  const [rascunho, setRascunho] = useState<Rascunho | null>(null)

  const erro = campanha.erro ?? srd.erro ?? proprios.erro
  if (erro) return <Erro erro={erro} />
  if (!srd.dados || !proprios.dados) return <Carregando />

  const todos = [...proprios.dados, ...srd.dados].sort(
    (a, b) => NDS.indexOf(a.nd) - NDS.indexOf(b.nd) || a.nome.localeCompare(b.nome, 'pt'),
  )

  function comecar(novo: Rascunho | null) {
    acao.limparErro()
    setRascunho(novo)
  }

  const copiaDe = (m: Monstro) => rascunhoDe(CAMPOS_DO_MONSTRO, { nome: m.nome, fonte: m.fonte, dados: m }, null, `${m.nome} (variação)`)
  const edicaoDe = (m: Monstro) => rascunhoDe(CAMPOS_DO_MONSTRO, { nome: m.nome, fonte: m.fonte, dados: m }, m.id)

  async function salvar(pedido: PedidoDeConteudo) {
    if (!rascunho) return
    const { id } = rascunho
    const monstro = paraMonstro(pedido)
    const salvo = await acao.executar(() =>
      id === null ? monstrosDaCampanha.criar(campanhaId, monstro) : monstrosDaCampanha.editar(campanhaId, id, monstro),
    )
    if (salvo) {
      setRascunho(null)
      setAberto(salvo)
      proprios.recarregar()
    }
  }

  async function apagar(m: Monstro) {
    if (m.id === null || !window.confirm(`Apagar ${m.nome} do bestiário? Os encontros salvos continuam com ele.`)) return
    const id = m.id
    const feito = await acao.executar(async () => {
      await monstrosDaCampanha.apagar(campanhaId, id)
      return true
    })
    if (feito) {
      setAberto(null)
      proprios.recarregar()
    }
  }

  return (
    <div className={folha.pagina}>
      <div className={folha.cabecalho}>
        <h1>Bestiário</h1>
        <Link to={`/campanhas/${campanhaId}`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
          Voltar à campanha
        </Link>
      </div>

      <div className={estilo.colunas}>
        <section className={`ds-folha ${folha.folha}`} aria-labelledby="lista-monstros">
          <h2 id="lista-monstros" className="ds-titulo">
            Monstros
          </h2>
          <ListaDeConteudo
            singular="monstro"
            entradas={todos.map(entradaDe)}
            busca={busca}
            aoBuscar={setBusca}
            exemplo="goblin, morto-vivo..."
            aberta={aberto && chaveDe(aberto)}
            aoAbrir={(chave) => {
              setAberto(todos.find((m) => chaveDe(m) === chave) ?? null)
              comecar(null)
            }}
            aoCriar={(nome) => comecar(rascunhoNovo(CAMPOS_DO_MONSTRO, nome))}
          />
        </section>

        <div className={folha.pilha}>
          {rascunho && (
            <section className={`ds-folha ${folha.folha}`}>
              <FormularioDeConteudo
                key={`${rascunho.id}-${rascunho.valores.nome}`}
                singular="monstro"
                campos={CAMPOS_DO_MONSTRO}
                inicial={rascunho}
                aoSalvar={(pedido) => void salvar(pedido)}
                cancelar={() => comecar(null)}
                ocupado={acao.ocupado}
                erro={acao.erro}
              />
            </section>
          )}
          {!rascunho && aberto && (
            <Ficha
              monstro={aberto}
              copiar={() => comecar(copiaDe(aberto))}
              editar={() => comecar(edicaoDe(aberto))}
              apagar={() => void apagar(aberto)}
            />
          )}
          {!rascunho && <Erro erro={acao.erro} />}
          {!rascunho && !aberto && (
            <section className={`ds-folha ${folha.folha}`}>
              <p>Escolha um monstro na lista para ver a ficha dele.</p>
            </section>
          )}
        </div>
      </div>
    </div>
  )
}

function Ficha({ monstro: m, copiar, editar, apagar }: { monstro: Monstro; copiar: () => void; editar: () => void; apagar: () => void }) {
  return (
    <section className={`ds-folha ${folha.folha}`} aria-labelledby="ficha-monstro">
      <div>
        <h2 id="ficha-monstro" className="ds-titulo">
          {m.nome}
        </h2>
        <p className="ds-rotulo">
          {m.tamanho} {m.tipo.toLowerCase()}
          {m.alinhamento && `, ${m.alinhamento.toLowerCase()}`}
        </p>
      </div>
      <dl className={estilo.destaques}>
        <div>
          <dd className="ds-numero">{m.classeDeArmadura}</dd>
          <dt className="ds-rotulo">CA</dt>
        </div>
        <div>
          <dd className="ds-numero">{m.pv}</dd>
          <dt className="ds-rotulo">PV {m.dadosDeVida && `(${m.dadosDeVida})`}</dt>
        </div>
        <div>
          <dd className="ds-numero">{metros(m.deslocamento)}</dd>
          <dt className="ds-rotulo">Deslocamento</dt>
        </div>
        <div>
          <dd className="ds-numero">{m.nd}</dd>
          <dt className="ds-rotulo">ND ({formatarNumero(m.xp)} XP)</dt>
        </div>
      </dl>
      <ul className={estilo.atributos} aria-label="Atributos">
        {ATRIBUTOS.map((a) => (
          <li key={a.codigo}>
            <span className="ds-rotulo">{a.sigla}</span>
            <span className="ds-numero">{m.atributos[a.chave]}</span>
            <span className="ds-rotulo">{sinal(Math.floor((m.atributos[a.chave] - 10) / 2))}</span>
          </li>
        ))}
      </ul>
      <div className={estilo.acoes}>
        {m.acoes.split('\n\n').map((trecho, i) => (
          <p key={i}>{trecho}</p>
        ))}
      </div>
      {m.fonte && <p className="ds-rotulo">Fonte: {m.fonte}</p>}
      <div className={folha.acoes}>
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={copiar}>
          Criar variação
        </button>
        {m.proprio && (
          <>
            <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={editar}>
              Editar
            </button>
            <button type="button" className="ds-botao ds-botao--perigo ds-botao--pequeno" onClick={apagar}>
              Apagar
            </button>
          </>
        )}
      </div>
    </section>
  )
}
