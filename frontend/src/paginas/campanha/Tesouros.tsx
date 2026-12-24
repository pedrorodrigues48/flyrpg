import { useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router'
import { bau, campanhas, conteudos, tesouros } from '../../api/fly'
import type { Bolsa } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { useAoVivo } from '../../mesa/contextoDaMesa'
import { ProvedorDaMesa } from '../../mesa/ProvedorDaMesa'
import { temaDoSistema, useTema } from '../../tema/tema'
import { quando as formatarQuando } from '../../util/formato'
import { dividir, SEM_MOEDAS, temMoedas } from '../../util/tesouro'
import { useAcao, useCarregar } from '../../util/usarDados'
import { BauDoGrupo } from './BauDoGrupo'
import { CamposDeMoedas } from './CamposDeMoedas'
import { EscolherItem } from './EscolherItem'
import { Recompensar } from './Recompensar'
import { SortearTesouro } from './SortearTesouro'
import folha from './Campanha.module.css'
import estilo from './Tesouros.module.css'

/** Tesouros e recompensas: o mestre entrega, a mesa vê o registro. */
export function Tesouros() {
  const campanhaId = Number(useParams().id)
  return (
    <ProvedorDaMesa campanhaId={campanhaId}>
      <TesourosDaMesa campanhaId={campanhaId} />
    </ProvedorDaMesa>
  )
}

function TesourosDaMesa({ campanhaId }: { campanhaId: number }) {
  const campanha = useCarregar(() => campanhas.ver(campanhaId), `campanha-${campanhaId}`)
  const registro = useCarregar(() => tesouros.listar(campanhaId), `tesouros-${campanhaId}`)
  const catalogo = useCarregar(() => conteudos.listar('ITEM'), 'conteudos-ITEM')
  const acao = useAcao()
  useTema(temaDoSistema(campanha.dados?.sistema))
  useAoVivo(['tesouro', 'reconectou'], registro.recarregar)

  const [descricao, setDescricao] = useState('')
  const [moedas, setMoedas] = useState<Bolsa>(SEM_MOEDAS)
  /** Sobe quando o mestre põe algo no baú, para ele buscar de novo. */
  const [vezesNoBau, setVezesNoBau] = useState(0)
  const [quemRecebe, setQuemRecebe] = useState<number[]>([])
  const [quemLevaOsItens, setQuemLevaOsItens] = useState<number | ''>('')
  const [itens, setItens] = useState<{ codigo: string; nome: string; quantidade: number }[]>([])

  const erro = campanha.erro ?? registro.erro ?? catalogo.erro
  if (erro) return <Erro erro={erro} />
  if (!campanha.dados || !registro.dados) return <Carregando />
  const souMestre = campanha.dados.meuPapel === 'MESTRE'
  const jogadores = campanha.dados.membros.filter((m) => m.papel === 'JOGADOR' && m.personagem)

  function alternar(membroId: number) {
    setQuemRecebe((atual) => (atual.includes(membroId) ? atual.filter((id) => id !== membroId) : [...atual, membroId]))
  }

  function somar(codigo: string, nome: string) {
    setItens((atual) =>
      atual.some((x) => x.codigo === codigo)
        ? atual.map((x) => (x.codigo === codigo ? { ...x, quantidade: x.quantidade + 1 } : x))
        : [...atual, { codigo, nome, quantidade: 1 }],
    )
  }

  function limpar() {
    setDescricao('')
    setMoedas(SEM_MOEDAS)
    setItens([])
    setQuemRecebe([])
    setQuemLevaOsItens('')
    registro.recarregar()
  }

  async function porNoBau() {
    const pedido = { ...moedas, descricao, itens: itens.map((i) => ({ codigo: i.codigo, quantidade: i.quantidade })) }
    if (await acao.executar(() => bau.mudar(campanhaId, 'colocar', pedido))) {
      limpar()
      setVezesNoBau((v) => v + 1)
    }
  }

  async function entregar(evento: FormEvent) {
    evento.preventDefault()
    const levaItens = itens.length > 0 ? (quemLevaOsItens === '' ? quemRecebe[0] : quemLevaOsItens) : undefined
    const porMoeda = Object.fromEntries(
      (Object.keys(moedas) as (keyof Bolsa)[]).map((k) => [k, dividir(moedas[k], quemRecebe.length)]),
    ) as Record<keyof Bolsa, number[]>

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
    if (feito) limpar()
  }

  const temAlgo = itens.length > 0 || temMoedas(moedas)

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
              <CamposDeMoedas valor={moedas} aoMudar={setMoedas} />
            </fieldset>

            <fieldset className={estilo.grupo}>
              <legend className="ds-rotulo">Itens</legend>
              <EscolherItem catalogo={catalogo.dados ?? []} aoEscolher={somar} />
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
            <div className={folha.acoes}>
              <button className="ds-botao" disabled={acao.ocupado || !temAlgo || quemRecebe.length === 0}>
                Entregar
              </button>
              <button type="button" className="ds-botao ds-botao--contorno" disabled={acao.ocupado || !temAlgo} onClick={() => void porNoBau()}>
                Pôr no baú do grupo
              </button>
            </div>
          </form>
            <SortearTesouro
              campanhaId={campanhaId}
              aoSortear={(t) => {
                setMoedas(t.moedas)
                setItens(t.itens)
              }}
            />
            <Recompensar campanhaId={campanhaId} jogadores={jogadores} aoRecompensar={registro.recarregar} />
          </div>
        )}

        <div className={estilo.doMestre}>
        <BauDoGrupo key={vezesNoBau} campanhaId={campanhaId} souMestre={souMestre} aoMudar={registro.recarregar} />
        <section className={`ds-folha ${folha.folha}`} aria-labelledby="registro">
          <h2 id="registro" className="ds-titulo">
            Registro da mesa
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
    </div>
  )
}
