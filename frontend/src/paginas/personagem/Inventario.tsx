import { useState } from 'react'
import { compendio, inventario as api } from '../../api/fly'
import type { Bolsa, Inventario as InventarioDoPersonagem, Moeda, UnidadeDePeso } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { CARGAS, CATEGORIAS, formatarNumero, metros, MOEDAS } from '../../util/formato'
import { useAcao, useCarregar } from '../../util/usarDados'
import { useDoPersonagem } from './contexto'
import { useSalvamento } from './contextoDoSalvamento'
import secoes from './Secoes.module.css'

const BOLSA_VAZIA: Bolsa = { pc: 0, pp: 0, pe: 0, po: 0, pl: 0 }

export function Inventario() {
  const { id, recarregarFicha } = useDoPersonagem()
  const [unidade, setUnidade] = useState<UnidadeDePeso>('KG')
  const [regraVariante, setRegraVariante] = useState(false)
  const inventario = useCarregar(() => api.ver(id, unidade, regraVariante), `inventario-${id}-${unidade}-${regraVariante}`)
  const itens = useCarregar(() => compendio.itens(unidade), `itens-${unidade}`)
  const armaduras = useCarregar(compendio.armaduras, 'armaduras')
  const acao = useAcao()
  const { salvar } = useSalvamento()

  const [codigo, setCodigo] = useState('')
  const [quantidade, setQuantidade] = useState(1)
  const [proprio, setProprio] = useState({ nome: '', peso: '', quantidade: 1 })
  const [moedas, setMoedas] = useState<Bolsa | null>(null)
  const [pagamento, setPagamento] = useState<{ quantidade: number; moeda: Moeda }>({ quantidade: 1, moeda: 'PO' })
  const [recado, setRecado] = useState<string | null>(null)

  const atual = inventario.dados
  if (!atual) return inventario.erro ? <Erro erro={inventario.erro} /> : <Carregando />

  /** Toda mudança volta o inventário em kg; recarrego na unidade escolhida. */
  async function mudar(fazer: () => Promise<InventarioDoPersonagem>, mensagem?: string) {
    setRecado(null)
    const ok = await acao.executar(fazer)
    if (ok) {
      inventario.recarregar()
      if (mensagem) setRecado(mensagem)
    }
    return ok
  }

  const bolsa = moedas ?? atual.bolsa

  /** As moedas salvam sozinhas quando o jogador sai do campo. */
  async function guardarMoedas() {
    if (!moedas) return
    const ok = await salvar(() => api.trocarMoedas(id, moedas))
    if (ok) {
      setMoedas(null)
      inventario.recarregar()
    }
  }
  const itemEscolhido = itens.dados?.find((i) => i.codigo === codigo)
  const codigosDeArmadura = new Map((armaduras.dados ?? []).map((a) => [a.codigo, a]))
  const armadurasNoInventario = atual.itens.filter((i) => codigosDeArmadura.get(i.codigo)?.tipo !== 'ESCUDO' && codigosDeArmadura.has(i.codigo))
  const temEscudo = atual.itens.some((i) => codigosDeArmadura.get(i.codigo)?.tipo === 'ESCUDO')
  const nomeDaUnidade = unidade === 'KG' ? 'kg' : 'lb'

  return (
    <div className={secoes.secao}>
      <Erro erro={acao.erro} />
      {recado && (
        <p className={secoes.resultado} role="status">
          {recado}
        </p>
      )}

      <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-carga">
        <div className={secoes.titulo}>
          <h2 id="titulo-carga">Carga</h2>
          <div className={secoes.linhaDeFormulario}>
            <label className={`campo ${secoes.estreito}`}>
              <span>Peso em</span>
              <select value={unidade} onChange={(e) => setUnidade(e.target.value as UnidadeDePeso)}>
                <option value="KG">quilos</option>
                <option value="LB">libras</option>
              </select>
            </label>
            <label style={{ display: 'flex', gap: 8, alignItems: 'center', minHeight: 42 }}>
              <input type="checkbox" checked={regraVariante} onChange={(e) => setRegraVariante(e.target.checked)} />
              Regra variante de carga
            </label>
          </div>
        </div>
        <p>
          Carregando <strong>{atual.peso.texto}</strong> de {formatarNumero(atual.carga.capacidade)} {nomeDaUnidade}.{' '}
          <strong>{CARGAS[atual.carga.estado]}</strong>
          {atual.carga.desvantagem && ', com desvantagem em testes, ataques e salvaguardas de Força, Destreza e Constituição'}. Deslocamento{' '}
          {metros(atual.carga.deslocamento)}.
        </p>
      </section>

      <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-itens">
        <h2 id="titulo-itens">Itens</h2>
        {atual.itens.length === 0 ? (
          <p className="discreto">A mochila está vazia. Adicione itens abaixo.</p>
        ) : (
          <table className={secoes.tabela}>
            <thead>
              <tr>
                <th scope="col">Item</th>
                <th scope="col">Tipo</th>
                <th scope="col" className={secoes.numeroNaTabela}>
                  Qtd.
                </th>
                <th scope="col" className={secoes.numeroNaTabela}>
                  Peso ({nomeDaUnidade})
                </th>
                <th scope="col">
                  <span className="so-leitor">Ações</span>
                </th>
              </tr>
            </thead>
            <tbody>
              {atual.itens.map((item) => (
                <tr key={item.codigo}>
                  <td>
                    {item.nome}
                    {item.vestido && <strong> (vestido)</strong>}
                  </td>
                  <td>{CATEGORIAS[item.categoria]}</td>
                  <td className={secoes.numeroNaTabela}>{item.quantidade}</td>
                  <td className={secoes.numeroNaTabela}>{formatarNumero(item.pesoTotal)}</td>
                  <td>
                    <div className={secoes.acoes}>
                      <button
                        type="button"
                        className="botao botao-contorno botao-pequeno"
                        disabled={acao.ocupado}
                        aria-label={`Tirar 1 ${item.nome}`}
                        onClick={() => void mudar(() => api.remover(id, item.codigo, 1)).then((ok) => ok && item.vestido && recarregarFicha())}
                      >
                        −1
                      </button>
                      {item.quantidade > 1 && (
                        <button
                          type="button"
                          className="botao botao-contorno botao-pequeno"
                          disabled={acao.ocupado}
                          onClick={() => void mudar(() => api.remover(id, item.codigo, item.quantidade))}
                        >
                          Tirar todos
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}

        <form
          className={secoes.linhaDeFormulario}
          onSubmit={(e) => {
            e.preventDefault()
            if (itemEscolhido) void mudar(() => api.ganhar(id, codigo, quantidade), `Ganhou ${quantidade} ${itemEscolhido.nome}.`)
          }}
        >
          <label className="campo" style={{ flexBasis: 260 }}>
            <span>Item do SRD</span>
            <select value={codigo} onChange={(e) => setCodigo(e.target.value)}>
              <option value="">Escolha</option>
              {itens.dados?.map((i) => (
                <option key={i.codigo} value={i.codigo}>
                  {i.nome}
                  {i.preco ? ` (${i.preco.quantidade} ${i.preco.moeda})` : ''}
                </option>
              ))}
            </select>
          </label>
          <label className={`campo ${secoes.estreito}`}>
            <span>Quantidade</span>
            <input type="number" min={1} value={quantidade} onChange={(e) => setQuantidade(Math.max(1, Number(e.target.value)))} />
          </label>
          <button className="botao botao-contorno" disabled={!itemEscolhido || acao.ocupado}>
            Ganhar
          </button>
          <button
            type="button"
            className="botao"
            disabled={!itemEscolhido?.preco || acao.ocupado}
            title={itemEscolhido && !itemEscolhido.preco ? 'Este item ainda não tem preço' : undefined}
            onClick={() => itemEscolhido && void mudar(() => api.comprar(id, codigo, quantidade), `Comprou ${quantidade} ${itemEscolhido.nome}.`)}
          >
            Comprar
          </button>
        </form>

        <form
          className={secoes.linhaDeFormulario}
          onSubmit={(e) => {
            e.preventDefault()
            void mudar(
              () => api.ganharProprio(id, proprio.nome, Number(proprio.peso || 0), unidade, proprio.quantidade),
              `Adicionou ${proprio.nome}.`,
            ).then((ok) => ok && setProprio({ nome: '', peso: '', quantidade: 1 }))
          }}
        >
          <label className="campo" style={{ flexBasis: 220 }}>
            <span>Item próprio</span>
            <input value={proprio.nome} onChange={(e) => setProprio({ ...proprio, nome: e.target.value })} placeholder="Mapa do tesouro" />
          </label>
          <label className={`campo ${secoes.estreito}`}>
            <span>Peso ({nomeDaUnidade})</span>
            <input type="number" min={0} step="0.1" value={proprio.peso} onChange={(e) => setProprio({ ...proprio, peso: e.target.value })} />
          </label>
          <label className={`campo ${secoes.estreito}`}>
            <span>Quantidade</span>
            <input
              type="number"
              min={1}
              value={proprio.quantidade}
              onChange={(e) => setProprio({ ...proprio, quantidade: Math.max(1, Number(e.target.value)) })}
            />
          </label>
          <button className="botao botao-contorno" disabled={!proprio.nome.trim() || acao.ocupado}>
            Adicionar
          </button>
        </form>
      </section>

      <div className={secoes.grade2}>
        <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-armadura">
          <h2 id="titulo-armadura">Armadura</h2>
          {armadurasNoInventario.length === 0 && !temEscudo ? (
            <p className="discreto">Nenhuma armadura no inventário. Ganhe uma na lista de itens para poder vestir.</p>
          ) : (
            <form
              className={secoes.secao}
              onSubmit={(e) => {
                e.preventDefault()
                const dados = new FormData(e.currentTarget)
                const armadura = (dados.get('armadura') as string) || null
                void mudar(() => api.vestir(id, armadura, dados.get('escudo') === 'sim'), 'Equipamento trocado.').then(
                  (ok) => ok && recarregarFicha(),
                )
              }}
            >
              <label className="campo">
                <span>Vestindo</span>
                <select name="armadura" defaultValue={atual.armaduraVestida ?? ''} key={atual.armaduraVestida ?? 'nenhuma'}>
                  <option value="">Nenhuma armadura</option>
                  {armadurasNoInventario.map((i) => (
                    <option key={i.codigo} value={i.codigo}>
                      {i.nome}
                    </option>
                  ))}
                </select>
              </label>
              {temEscudo && (
                <label style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
                  <input type="checkbox" name="escudo" value="sim" defaultChecked={atual.escudo} key={String(atual.escudo)} /> Usando escudo
                </label>
              )}
              <div>
                <button className="botao botao-contorno" disabled={acao.ocupado}>
                  Vestir
                </button>
              </div>
            </form>
          )}
        </section>

        <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-moedas">
          <h2 id="titulo-moedas">Moedas</h2>
          <div className={secoes.linhaDeFormulario}>
            {MOEDAS.map((m) => (
              <label key={m.codigo} className={`campo ${secoes.estreito}`} style={{ flexBasis: 72 }}>
                <span title={m.nome}>{m.codigo}</span>
                <input
                  type="number"
                  min={0}
                  aria-label={`Peças de ${m.nome.toLowerCase()}`}
                  value={bolsa[m.chave]}
                  onChange={(e) => setMoedas({ ...(moedas ?? atual.bolsa ?? BOLSA_VAZIA), [m.chave]: Math.max(0, Number(e.target.value)) })}
                  onBlur={() => void guardarMoedas()}
                  onKeyDown={(e) => e.key === 'Enter' && e.currentTarget.blur()}
                />
              </label>
            ))}
          </div>
          <form
            className={secoes.linhaDeFormulario}
            onSubmit={(e) => {
              e.preventDefault()
              void mudar(() => api.pagar(id, pagamento), `Pagou ${pagamento.quantidade} ${pagamento.moeda}.`).then(
                (ok) => ok && setMoedas(null),
              )
            }}
          >
            <label className={`campo ${secoes.estreito}`}>
              <span>Pagar</span>
              <input
                type="number"
                min={1}
                value={pagamento.quantidade}
                onChange={(e) => setPagamento({ ...pagamento, quantidade: Math.max(1, Number(e.target.value)) })}
              />
            </label>
            <label className={`campo ${secoes.estreito}`}>
              <span>Moeda</span>
              <select value={pagamento.moeda} onChange={(e) => setPagamento({ ...pagamento, moeda: e.target.value as Moeda })}>
                {MOEDAS.map((m) => (
                  <option key={m.codigo} value={m.codigo}>
                    {m.codigo}
                  </option>
                ))}
              </select>
            </label>
            <button className="botao" disabled={acao.ocupado}>
              Pagar
            </button>
          </form>
          <p className="discreto">Paga com as moedas que tiver, da maior para a menor, e recebe o troco em ouro, prata e cobre.</p>
        </section>
      </div>
    </div>
  )
}
