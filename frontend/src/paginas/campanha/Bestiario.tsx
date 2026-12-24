import { useState } from 'react'
import { Link, useParams } from 'react-router'
import { campanhas, compendio, monstrosDaCampanha } from '../../api/fly'
import type { Monstro, PedidoDeConteudo } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { AcoesDoConteudo } from '../../componentes/conteudo/AcoesDoConteudo'
import { rascunhoDe, rascunhoNovo, type Rascunho } from '../../componentes/conteudo/campos'
import { FichaDoMonstro } from '../../componentes/conteudo/FichaDoMonstro'
import { FormularioDeConteudo } from '../../componentes/conteudo/FormularioDeConteudo'
import { ImportarEExportar } from '../../componentes/conteudo/ImportarEExportar'
import { ListaDeConteudo, type Entrada } from '../../componentes/conteudo/ListaDeConteudo'
import { CAMPOS_DO_MONSTRO, chaveDoMonstro as chaveDe, paraMonstro, resumoDoMonstro } from '../../componentes/conteudo/monstros'
import { Erro } from '../../componentes/Erro'
import { temaDoSistema, useTema } from '../../tema/tema'
import { NDS } from '../../util/monstros'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from './Bestiario.module.css'
import folha from './Campanha.module.css'

const entradaDe = (m: Monstro): Entrada<Monstro> => ({
  chave: chaveDe(m),
  nome: m.nome,
  origem: m.origem,
  fonte: m.fonte,
  resumo: resumoDoMonstro(m),
  destaque: `ND ${m.nd}`,
  valor: m,
})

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

  const copiaDe = (m: Monstro) => rascunhoDe(CAMPOS_DO_MONSTRO, { nome: m.nome, fonte: m.fonte, dados: m }, null, `${m.nome} (cópia)`)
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
          <ImportarEExportar tipo="MONSTRO" singular="monstro" aoImportar={proprios.recarregar} />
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
      <h2 id="ficha-monstro" className="ds-titulo">
        {m.nome}
      </h2>
      <FichaDoMonstro monstro={m} />
      {m.fonte && <p className="ds-rotulo">Fonte: {m.fonte}</p>}
      <div className={folha.acoes}>
        <AcoesDoConteudo key={m.id} item={m} duplicar={copiar} editar={editar} apagar={apagar} />
      </div>
    </section>
  )
}
