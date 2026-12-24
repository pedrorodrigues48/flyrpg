import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { campanhas, compendio, encontros, monstrosDaCampanha } from '../../api/fly'
import type { Dificuldade, Encontro, Monstro, PedidoDeConteudo } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { rascunhoNovo, type Rascunho } from '../../componentes/conteudo/campos'
import { FormularioDeConteudo } from '../../componentes/conteudo/FormularioDeConteudo'
import { etiquetaDe } from '../../componentes/conteudo/origem'
import { CAMPOS_DO_MONSTRO, chaveDoMonstro as chaveDe, paraMonstro } from '../../componentes/conteudo/monstros'
import { Erro } from '../../componentes/Erro'
import { temaDoSistema, useTema } from '../../tema/tema'
import { formatarNumero } from '../../util/formato'
import { NDS, normalizar } from '../../util/monstros'
import { comoErro, useAcao, useCarregar } from '../../util/usarDados'
import type { ErroDaApi } from '../../api/cliente'
import estilo from './Encontros.module.css'
import folha from './Campanha.module.css'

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
  useTema(temaDoSistema(campanha.dados?.sistema))

  const [busca, setBusca] = useState('')
  const [nome, setNome] = useState('')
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

  function mudar(alvo: Linha, quantidade: number) {
    setLinhas((atual) =>
      quantidade < 1 ? atual.filter((l) => l !== alvo) : atual.map((l) => (l === alvo ? { ...l, quantidade: Math.min(50, quantidade) } : l)),
    )
  }

  async function salvar() {
    const salvo = await acao.executar(() => encontros.criar(campanhaId, nome, linhas.map(pedidoDe)))
    if (salvo) {
      setNome('')
      setLinhas([])
      setMedido(null)
      salvos.recarregar()
    }
  }

  async function apagar(e: Encontro) {
    if (e.id === null || !window.confirm(`Apagar o encontro "${e.nome}"?`)) return
    const id = e.id
    const feito = await acao.executar(async () => {
      await encontros.apagar(campanhaId, id)
      return true
    })
    if (feito) salvos.recarregar()
  }

  const atual = linhas.length > 0 ? medido : null

  return (
    <div className={folha.pagina}>
      <div className={folha.cabecalho}>
        <h1>Encontros</h1>
        <Link to={`/campanhas/${campanhaId}`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
          Voltar à campanha
        </Link>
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
            <ul className={estilo.linhas} aria-label="Criaturas do encontro">
              {linhas.map((l) => (
                <li key={chaveDe(l.monstro)}>
                  <span className={estilo.nomeDaLinha}>{l.monstro.nome}</span>
                  <span className="ds-rotulo">{formatarNumero(l.monstro.xp * l.quantidade)} XP</span>
                  <span className={estilo.quantidade}>
                    <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" aria-label={`Menos um ${l.monstro.nome}`} onClick={() => mudar(l, l.quantidade - 1)}>
                      −
                    </button>
                    <span className="ds-numero" aria-label={`Quantidade de ${l.monstro.nome}`}>
                      {l.quantidade}
                    </span>
                    <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" aria-label={`Mais um ${l.monstro.nome}`} onClick={() => mudar(l, l.quantidade + 1)}>
                      +
                    </button>
                  </span>
                </li>
              ))}
            </ul>
          )}

          <Erro erro={erroDaMedida ?? acao.erro} />
          {atual && <Dificuldade encontro={atual} />}

          {linhas.length > 0 && (
            <form
              className={estilo.salvar}
              onSubmit={(e) => {
                e.preventDefault()
                void salvar()
              }}
            >
              <label className="ds-campo">
                <span>Nome do encontro</span>
                <input value={nome} required maxLength={120} onChange={(e) => setNome(e.target.value)} placeholder="Emboscada na estrada" />
              </label>
              <button className="ds-botao" disabled={acao.ocupado}>
                Salvar encontro
              </button>
            </form>
          )}
        </section>

        <section className={`ds-folha ${folha.folha}`} aria-labelledby="salvos">
          <h2 id="salvos" className="ds-titulo">
            Encontros salvos
          </h2>
          {salvos.dados.length === 0 ? (
            <p>Nenhum encontro salvo ainda. Monte um acima e salve: ele aparece pronto na hora de começar o combate.</p>
          ) : (
            <ul className={folha.linhas}>
              {salvos.dados.map((e) => (
                <li key={e.id}>
                  <div className={folha.principal}>
                    <strong>{e.nome}</strong>
                    <span className="ds-rotulo">
                      {e.criaturas.map((c) => `${c.quantidade}× ${c.nome}`).join(', ')} · {formatarNumero(e.xpTotal)} XP
                    </span>
                  </div>
                  {e.avaliacao && <span className="ds-etiqueta">{DIFICULDADES[e.avaliacao.dificuldade]}</span>}
                  <button type="button" className="ds-botao ds-botao--perigo ds-botao--pequeno" onClick={() => void apagar(e)}>
                    Apagar
                  </button>
                </li>
              ))}
            </ul>
          )}
        </section>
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
