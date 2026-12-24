import { useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router'
import { campanhas, conteudos, tesouros } from '../../api/fly'
import type { Conteudo, DadosDeItem } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { EscolherBase } from '../../componentes/conteudo/EscolherBase'
import { ehFamilia } from '../../componentes/conteudo/itens'
import { Erro } from '../../componentes/Erro'
import { temaDoSistema, useTema } from '../../tema/tema'
import { MOEDAS, quando as formatarQuando } from '../../util/formato'
import { normalizar } from '../../util/monstros'
import { dividir } from '../../util/tesouro'
import { useAcao, useCarregar } from '../../util/usarDados'
import { Recompensar } from './Recompensar'
import folha from './Campanha.module.css'
import estilo from './Tesouros.module.css'

type Moedas = Record<'pc' | 'pp' | 'pe' | 'po' | 'pl', number>
const SEM_MOEDAS: Moedas = { pc: 0, pp: 0, pe: 0, po: 0, pl: 0 }

/** Tesouros e recompensas: o mestre entrega, a mesa vê o registro. */
export function Tesouros() {
  const campanhaId = Number(useParams().id)
  const campanha = useCarregar(() => campanhas.ver(campanhaId), `campanha-${campanhaId}`)
  const registro = useCarregar(() => tesouros.listar(campanhaId), `tesouros-${campanhaId}`)
  const catalogo = useCarregar(() => conteudos.listar('ITEM'), 'conteudos-ITEM')
  const acao = useAcao()
  useTema(temaDoSistema(campanha.dados?.sistema))

  const [descricao, setDescricao] = useState('')
  const [moedas, setMoedas] = useState<Moedas>(SEM_MOEDAS)
  const [quemRecebe, setQuemRecebe] = useState<number[]>([])
  const [quemLevaOsItens, setQuemLevaOsItens] = useState<number | ''>('')
  const [itens, setItens] = useState<{ codigo: string; nome: string; quantidade: number }[]>([])
  const [busca, setBusca] = useState('')
  /** Um item mágico que ainda precisa da arma ou armadura de que é feito. */
  const [semBase, setSemBase] = useState<Conteudo<DadosDeItem> | null>(null)
  const [base, setBase] = useState('')

  const erro = campanha.erro ?? registro.erro ?? catalogo.erro
  if (erro) return <Erro erro={erro} />
  if (!campanha.dados || !registro.dados) return <Carregando />
  const souMestre = campanha.dados.meuPapel === 'MESTRE'
  const jogadores = campanha.dados.membros.filter((m) => m.papel === 'JOGADOR' && m.personagem)

  const termo = normalizar(busca.trim())
  const candidatos = (catalogo.dados ?? []).filter((i) => termo && !ehFamilia(i.dados) && normalizar(i.nome).includes(termo)).slice(0, 6)

  function alternar(membroId: number) {
    setQuemRecebe((atual) => (atual.includes(membroId) ? atual.filter((id) => id !== membroId) : [...atual, membroId]))
  }

  function somar(codigo: string, nome: string) {
    setItens((atual) =>
      atual.some((x) => x.codigo === codigo)
        ? atual.map((x) => (x.codigo === codigo ? { ...x, quantidade: x.quantidade + 1 } : x))
        : [...atual, { codigo, nome, quantidade: 1 }],
    )
    setBusca('')
    setSemBase(null)
  }

  function escolher(item: Conteudo<DadosDeItem>) {
    const bases = item.dados.magico?.bases ?? []
    if (bases.length === 0) return somar(item.codigo, item.nome)
    setSemBase(item)
    setBase(bases[0]!)
    setBusca('')
  }

  const nomes = new Map((catalogo.dados ?? []).map((i) => [i.codigo, i.nome]))

  async function entregar(evento: FormEvent) {
    evento.preventDefault()
    const levaItens = itens.length > 0 ? (quemLevaOsItens === '' ? quemRecebe[0] : quemLevaOsItens) : undefined
    const porMoeda = Object.fromEntries(
      (Object.keys(moedas) as (keyof Moedas)[]).map((k) => [k, dividir(moedas[k], quemRecebe.length)]),
    ) as Record<keyof Moedas, number[]>

    const feito = await acao.executar(() =>
      tesouros.entregar(campanhaId, {
        descricao,
        entregas: quemRecebe.map((membroId, i) => ({
          membroId,
          pc: porMoeda.pc[i]!,
          pp: porMoeda.pp[i]!,
          pe: porMoeda.pe[i]!,
          po: porMoeda.po[i]!,
          pl: porMoeda.pl[i]!,
          itens: membroId === levaItens ? itens.map((i) => ({ codigo: i.codigo, quantidade: i.quantidade })) : [],
        })),
      }),
    )
    if (feito) {
      setDescricao('')
      setMoedas(SEM_MOEDAS)
      setItens([])
      setQuemRecebe([])
      setQuemLevaOsItens('')
      registro.recarregar()
    }
  }

  const algoParaEntregar = quemRecebe.length > 0 && (itens.length > 0 || Object.values(moedas).some((v) => v > 0))

  return (
    <div className={folha.pagina}>
      <div className={folha.cabecalho}>
        <h1>Tesouros</h1>
        <Link to={`/campanhas/${campanhaId}`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
          Voltar à campanha
        </Link>
      </div>

      <div className={folha.colunas}>
        {souMestre && (
          <div className={estilo.doMestre}>
          <form className={`ds-folha ${folha.folha}`} onSubmit={(e) => void entregar(e)} aria-labelledby="entregar">
            <h2 id="entregar" className="ds-titulo">
              Entregar tesouro
            </h2>
            <label className="ds-campo">
              <span>De onde veio</span>
              <input value={descricao} maxLength={120} onChange={(e) => setDescricao(e.target.value)} placeholder="Baú da cripta" />
            </label>

            <fieldset className={estilo.grupo}>
              <legend className="ds-rotulo">Quem recebe</legend>
              {jogadores.length === 0 ? (
                <p>Nenhum jogador escolheu personagem ainda.</p>
              ) : (
                jogadores.map((m) => (
                  <label key={m.id} className={estilo.marcar}>
                    <input type="checkbox" checked={quemRecebe.includes(m.id)} onChange={() => alternar(m.id)} />
                    {m.personagem!.nome} <span className="ds-rotulo">({m.nome})</span>
                  </label>
                ))
              )}
            </fieldset>

            <fieldset className={estilo.grupo}>
              <legend className="ds-rotulo">Moedas (divididas igualmente entre quem recebe)</legend>
              <div className={estilo.moedas}>
                {[...MOEDAS].reverse().map((m) => (
                  <label key={m.codigo} className="ds-campo">
                    <span>{m.nome}</span>
                    <input
                      type="number"
                      min={0}
                      max={1000000}
                      value={moedas[m.chave] || ''}
                      placeholder="0"
                      onChange={(e) => setMoedas({ ...moedas, [m.chave]: Math.max(0, Number(e.target.value) || 0) })}
                    />
                  </label>
                ))}
              </div>
            </fieldset>

            <fieldset className={estilo.grupo}>
              <legend className="ds-rotulo">Itens</legend>
              <label className="ds-campo">
                <span>Buscar item do catálogo</span>
                <input value={busca} onChange={(e) => setBusca(e.target.value)} placeholder="corda, tocha, espada..." autoComplete="off" />
              </label>
              {candidatos.length > 0 && (
                <ul className={estilo.candidatos} aria-label="Itens encontrados">
                  {candidatos.map((i) => (
                    <li key={i.codigo}>
                      <button
                        type="button"
                        onClick={() => escolher(i)}
                      >
                        {i.nome}
                      </button>
                    </li>
                  ))}
                </ul>
              )}
              {semBase && (
                <div className={estilo.base}>
                  <strong>{semBase.nome}</strong>
                  <EscolherBase bases={semBase.dados.magico!.bases} nomes={nomes} valor={base} aoMudar={setBase} />
                  <button
                    type="button"
                    className="ds-botao ds-botao--contorno"
                    onClick={() => somar(`${semBase.codigo}:${base}`, `${semBase.nome} (${nomes.get(base)?.toLowerCase()})`)}
                  >
                    Pôr na lista
                  </button>
                </div>
              )}
              {itens.length > 0 && (
                <>
                  <ul className={estilo.itens} aria-label="Itens a entregar">
                    {itens.map((i) => (
                      <li key={i.codigo}>
                        <span>
                          {i.quantidade}× {i.nome}
                        </span>
                        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => setItens(itens.filter((x) => x !== i))}>
                          Tirar
                        </button>
                      </li>
                    ))}
                  </ul>
                  <label className="ds-campo">
                    <span>Quem leva os itens</span>
                    <select value={quemLevaOsItens} onChange={(e) => setQuemLevaOsItens(e.target.value === '' ? '' : Number(e.target.value))}>
                      <option value="">O primeiro marcado</option>
                      {jogadores
                        .filter((m) => quemRecebe.includes(m.id))
                        .map((m) => (
                          <option key={m.id} value={m.id}>
                            {m.personagem!.nome}
                          </option>
                        ))}
                    </select>
                  </label>
                </>
              )}
            </fieldset>

            <Erro erro={acao.erro} />
            <button className="ds-botao" disabled={acao.ocupado || !algoParaEntregar}>
              Entregar
            </button>
          </form>
            <Recompensar campanhaId={campanhaId} jogadores={jogadores} aoRecompensar={registro.recarregar} />
          </div>
        )}

        <section className={`ds-folha ${folha.folha}`} aria-labelledby="registro">
          <h2 id="registro" className="ds-titulo">
            O que a mesa já recebeu
          </h2>
          {registro.dados.length === 0 ? (
            <p>Nenhum tesouro entregue ainda.</p>
          ) : (
            <ul className={folha.linhas}>
              {registro.dados.map((e) => (
                <li key={e.id}>
                  <div className={folha.principal}>
                    <strong>{e.personagem}</strong>
                    <span>{e.entregue}</span>{' '}
                    <span className="ds-rotulo">
                      {e.descricao && `${e.descricao} · `}
                      {formatarQuando(e.criadoEm)}
                    </span>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>
    </div>
  )
}
