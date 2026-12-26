import { useEffect, useState } from 'react'
import { useParams } from 'react-router'
import { campanhas, compendio, encontros, monstrosDaCampanha } from '../../api/fly'
import type { Dificuldade, Encontro, Monstro, PedidoDeConteudo } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { rascunhoNovo, type Rascunho } from '../../componentes/conteudo/campos'
import { FormularioDeConteudo } from '../../componentes/conteudo/FormularioDeConteudo'
import { etiquetaDe } from '../../componentes/conteudo/origem'
import { CAMPOS_DO_MONSTRO, chaveDoMonstro as chaveDe, paraMonstro } from '../../componentes/conteudo/monstros'
import { Erro } from '../../componentes/Erro'
import { formatarNumero } from '../../util/formato'
import { NDS, normalizar } from '../../util/monstros'
import { comoErro, useAcao, useCarregar } from '../../util/usarDados'
import type { ErroDaApi } from '../../api/cliente'
import folha from './Campanha.module.css'
import estilo from './Encontros.module.css'
import { CriaturasDoEncontro, EncontrosSalvos, SalvarEncontro } from './PartesDoEncontro'

const DIFICULDADES: Record<Dificuldade, string> = {
  FACIL: 'Fácil',
  BAIXA: 'Baixa',
  MODERADA: 'Moderada',
  ALTA: 'Alta',
}

type Linha = { monstro: Monstro; quantidade: number }

const pedidoDe = (l: Linha) => ({ codigo: l.monstro.codigo, monstroId: l.monstro.id, quantidade: l.quantidade })

/** O construtor de encontros: escolha os monstros e veja a dificuldade para o grupo da mesa. */
export function Encontros() {
  const campanhaId = Number(useParams().id)
  const campanha = useCarregar(() => campanhas.ver(campanhaId), `campanha-${campanhaId}`)
  const srd = useCarregar(compendio.monstros, 'monstros-srd')
  const proprios = useCarregar(() => monstrosDaCampanha.listar(campanhaId), `monstros-${campanhaId}`)
  const salvos = useCarregar(() => encontros.listar(campanhaId), `encontros-${campanhaId}`)
  const acao = useAcao()

  const [busca, setBusca] = useState('')
  const [linhas, setLinhas] = useState<Linha[]>([])
  const [novo, setNovo] = useState<Rascunho | null>(null)
  const criacao = useAcao()
  const [medido, setMedido] = useState<Encontro | null>(null)
  const [erroDaMedida, setErroDaMedida] = useState<ErroDaApi | null>(null)

  // Mede de novo sempre que o mestre muda as criaturas
  useEffect(() => {
    if (linhas.length === 0) return
    let vale = true
    encontros.avaliar(campanhaId, linhas.map(pedidoDe)).then(
      (m) => {
        if (!vale) return
        setMedido(m)
        setErroDaMedida(null)
      },
      (e: unknown) => vale && setErroDaMedida(comoErro(e)),
    )
    return () => {
      vale = false
    }
  }, [campanhaId, linhas])

  const erro = campanha.erro ?? srd.erro ?? proprios.erro ?? salvos.erro
  if (erro) return <Erro erro={erro} />
  if (!srd.dados || !proprios.dados || !salvos.dados) return <Carregando />

  const termo = normalizar(busca.trim())
  const candidatos = [...proprios.dados, ...srd.dados]
    .filter((m) => termo && normalizar(m.nome).includes(termo))
    .sort((a, b) => NDS.indexOf(a.nd) - NDS.indexOf(b.nd))
    .slice(0, 8)

  function adicionar(m: Monstro) {
    setLinhas((atual) => {
      const ja = atual.find((l) => chaveDe(l.monstro) === chaveDe(m))
      return ja
        ? atual.map((l) => (l === ja ? { ...l, quantidade: Math.min(50, l.quantidade + 1) } : l))
        : [...atual, { monstro: m, quantidade: 1 }]
    })
    setBusca('')
  }

  /** O monstro novo já entra no encontro que estava sendo montado. */
  async function criar(pedido: PedidoDeConteudo) {
    const criado = await criacao.executar(() => monstrosDaCampanha.criar(campanhaId, paraMonstro(pedido)))
    if (!criado) return
    setNovo(null)
    adicionar(criado)
    proprios.recarregar()
  }

  function comecarACriar(nomeDele: string) {
    criacao.limparErro()
    setNovo(rascunhoNovo(CAMPOS_DO_MONSTRO, nomeDele))
  }

  function mudar(chave: string, quantidade: number) {
    setLinhas((atual) =>
      atual.filter((l) => chaveDe(l.monstro) !== chave || quantidade > 0).map((l) => (chaveDe(l.monstro) === chave ? { ...l, quantidade: Math.min(50, quantidade) } : l)),
    )
  }

  async function salvar(nome: string) {
    const salvo = await acao.executar(() => encontros.criar(campanhaId, nome, linhas.map(pedidoDe)))
    if (!salvo) return false
    setLinhas([])
    setMedido(null)
    salvos.recarregar()
    return true
  }

  const atual = linhas.length > 0 ? medido : null

  return (
    <div className={folha.pagina}>
      <div className={folha.cabecalho}>
        <h2>Encontros</h2>
      </div>

      <div className={folha.colunas}>
        <section className={`ds-folha ${folha.folha}`} aria-labelledby="montar">
          <h2 id="montar" className="ds-titulo">
            Montar um encontro
          </h2>
          {novo ? (
            <FormularioDeConteudo
              key={novo.valores.nome}
              singular="monstro"
              campos={CAMPOS_DO_MONSTRO}
              inicial={novo}
              aoSalvar={(pedido) => void criar(pedido)}
              cancelar={() => setNovo(null)}
              ocupado={criacao.ocupado}
              erro={criacao.erro}
            />
          ) : (
            <div className={estilo.busca}>
              <label className="ds-campo">
                <span>Adicionar monstro</span>
                <input value={busca} onChange={(e) => setBusca(e.target.value)} placeholder="Digite o nome: goblin, lobo..." autoComplete="off" />
              </label>
              <button type="button" className="ds-botao ds-botao--contorno" onClick={() => comecarACriar(candidatos.length === 0 ? busca.trim() : '')}>
                {termo && candidatos.length === 0 ? `Criar "${busca.trim()}"` : 'Criar monstro'}
              </button>
            </div>
          )}
          {!novo && termo && candidatos.length === 0 && <p className="ds-rotulo">Nenhum monstro com esse nome.</p>}
          {!novo && candidatos.length > 0 && (
            <ul className={estilo.candidatos} aria-label="Resultados">
              {candidatos.map((m) => (
                <li key={chaveDe(m)}>
                  <button type="button" className={estilo.candidato} onClick={() => adicionar(m)}>
                    <span>{m.nome}</span>
                    <span className="ds-rotulo">
                      ND {m.nd} · {formatarNumero(m.xp)} XP{m.origem !== 'SRD' && ` · ${etiquetaDe(m.origem, m.fonte)}`}
                    </span>
                  </button>
                </li>
              ))}
            </ul>
          )}

          {linhas.length === 0 ? !novo && (
            <p>Busque um monstro acima para começar. A dificuldade aparece conforme você adiciona.</p>
          ) : (
            <CriaturasDoEncontro
              linhas={linhas.map((l) => ({
                chave: chaveDe(l.monstro), nome: l.monstro.nome, quantidade: l.quantidade, nota: `${formatarNumero(l.monstro.xp * l.quantidade)} XP`,
              }))}
              mudar={mudar}
            />
          )}

          <Erro erro={erroDaMedida ?? acao.erro} />
          {atual && <Dificuldade encontro={atual} />}

          {linhas.length > 0 && <SalvarEncontro salvar={salvar} ocupado={acao.ocupado} exemplo="Emboscada na estrada" />}
        </section>

        <EncontrosSalvos
          campanhaId={campanhaId} salvos={salvos} nota={(e) => ` · ${formatarNumero(e.xpTotal)} XP`}
          etiqueta={(e) => e.avaliacao && <span className="ds-etiqueta">{DIFICULDADES[e.avaliacao.dificuldade]}</span>}
        />
      </div>
    </div>
  )
}

function Dificuldade({ encontro }: { encontro: Encontro }) {
  if (!encontro.avaliacao) {
    return (
      <p className={estilo.aviso} role="status">
        {formatarNumero(encontro.xpTotal)} XP de monstros. Ainda não há personagens na mesa, então não dá para medir a dificuldade.
      </p>
    )
  }
  const { dificuldade, orcamento } = encontro.avaliacao
  return (
    <div className={estilo.medida} data-dificuldade={dificuldade} role="status">
      <span className="ds-numero">{formatarNumero(encontro.xpTotal)} XP</span>
      <strong>Dificuldade: {DIFICULDADES[dificuldade]}</strong>
      <span className="ds-rotulo">
        Para o grupo: baixa {formatarNumero(orcamento.baixa)} · moderada {formatarNumero(orcamento.moderada)} · alta {formatarNumero(orcamento.alta)} XP
      </span>
    </div>
  )
}
