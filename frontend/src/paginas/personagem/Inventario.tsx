import { useState } from 'react'
import { inventario as api } from '../../api/fly'
import type { Bolsa, Inventario as InventarioDoPersonagem, LinhaDoInventario, Moeda, UnidadeDePeso } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { AcoesDoConteudo } from '../../componentes/conteudo/AcoesDoConteudo'
import { camposDoItem } from '../../componentes/conteudo/campos'
import { DetalheDoItem } from '../../componentes/conteudo/DetalheDoItem'
import { FormularioDeConteudo } from '../../componentes/conteudo/FormularioDeConteudo'
import { ehFamilia, entradaDeItem, GRUPOS, precoDe, recargaEscrita, TIPOS_MAGICOS } from '../../componentes/conteudo/itens'
import { ImportarEExportar } from '../../componentes/conteudo/ImportarEExportar'
import { ListaDeConteudo } from '../../componentes/conteudo/ListaDeConteudo'
import { EscolherBase } from '../../componentes/conteudo/EscolherBase'
import { useConteudo } from '../../componentes/conteudo/usarConteudo'
import { Erro } from '../../componentes/Erro'
import { useBandeja } from '../../dados/contexto'
import { CARGAS, CATEGORIAS, formatarNumero, metros, MOEDAS } from '../../util/formato'
import { useAcao, useCarregar } from '../../util/usarDados'
import { useDoPersonagem } from './contexto'
import { useSalvamento } from './contextoDoSalvamento'
import secoes from './Secoes.module.css'

const BOLSA_VAZIA: Bolsa = { pc: 0, pp: 0, pe: 0, po: 0, pl: 0 }

export function Inventario() {
  const { id, recarregarFicha, recarregarEstado, recarregarMagias } = useDoPersonagem()
  const [unidade, setUnidade] = useState<UnidadeDePeso>('KG')
  const [regraVariante, setRegraVariante] = useState(false)
  const inventario = useCarregar(() => api.ver(id, unidade, regraVariante), `inventario-${id}-${unidade}-${regraVariante}`)
  const campos = camposDoItem(unidade)
  const itens = useConteudo('ITEM', campos)
  const [busca, setBusca] = useState('')
  const [detalhe, setDetalhe] = useState<string | null>(null)
  const acao = useAcao()
  const { salvar } = useSalvamento()
  const bandeja = useBandeja()

  const [quantidade, setQuantidade] = useState(1)
  /** A arma ou armadura escolhida para cada item mágico que pede uma. */
  const [bases, setBases] = useState<Record<string, string>>({})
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

  /** Um item em uso pode mexer na CA, no PV máximo e na CD das magias. */
  async function mudarAFicha(fazer: () => Promise<InventarioDoPersonagem>, mensagem?: string) {
    if (await mudar(fazer, mensagem)) {
      recarregarFicha()
      recarregarEstado()
      recarregarMagias()
    }
  }

  async function beber(item: LinhaDoInventario) {
    setRecado(null)
    const bebida = await acao.executar(() => api.beber(id, item.codigo))
    if (!bebida) return
    if (bebida.rolagem) bandeja.registrar(bebida.rolagem)
    setRecado(`Bebeu ${bebida.nome}: recuperou ${bebida.pvRecuperados} PV.`)
    inventario.recarregar()
    recarregarEstado()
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
  const nomes = new Map((itens.lista.dados ?? []).map((i) => [i.codigo, i.nome]))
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
            <label style={{ display: 'flex', gap: 8, alignItems: 'center', minHeight: 44 }}>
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
        <div className={secoes.titulo}>
          <h2 id="titulo-itens">Itens</h2>
          {(atual.sintonias.usadas > 0 || atual.itens.some((i) => i.magico?.sintonia)) && (
            <p className="ds-rotulo">
              Sintonia: {atual.sintonias.usadas} de {atual.sintonias.maximo}
            </p>
          )}
        </div>
        {atual.itens.length === 0 ? (
          <p className="discreto">A mochila está vazia. Adicione itens abaixo.</p>
        ) : (
          <ul className={secoes.itens}>
            {atual.itens.map((item) => (
              <li key={item.codigo}>
                <button
                  type="button"
                  className={secoes.item}
                  aria-expanded={detalhe === item.codigo}
                  onClick={() => setDetalhe(detalhe === item.codigo ? null : item.codigo)}
                >
                  <span className={secoes.nomeDoItem}>
                    {item.quantidade > 1 && `${item.quantidade}× `}
                    {item.nome}
                  </span>
                  <span className="ds-rotulo">
                    {[
                      estadoDoItem(item),
                      item.magico?.tipo ? TIPOS_MAGICOS[item.magico.tipo] : CATEGORIAS[item.categoria],
                      (item.pesoTotal > 0 || !item.magico) && `${formatarNumero(item.pesoTotal)} ${nomeDaUnidade}`,
                    ]
                      .filter(Boolean).join(' · ')}
                  </span>
                </button>
                <div className={secoes.acoes}>
                  {item.magico?.cura && (
                    <button
                      type="button"
                      className="botao botao-pequeno"
                      aria-label={`Beber ${item.nome}`}
                      disabled={acao.ocupado}
                      onClick={() => void beber(item)}
                    >
                      Beber
                    </button>
                  )}
                  {item.usavel && (
                    <button
                      type="button"
                      className={`botao botao-pequeno ${item.vestido ? '' : 'botao-contorno'}`}
                      aria-pressed={item.vestido}
                      aria-label={`${verboDeUso(item)} ${item.nome}`}
                      disabled={acao.ocupado}
                      onClick={() => void mudarAFicha(() => api.usar(id, item.codigo, !item.vestido, item.sintonizado))}
                    >
                      {verboDeUso(item)}
                    </button>
                  )}
                  {item.magico?.sintonia && (
                    <button
                      type="button"
                      className={`botao botao-pequeno ${item.sintonizado ? '' : 'botao-contorno'}`}
                      aria-pressed={item.sintonizado}
                      aria-label={`${item.sintonizado ? 'Encerrar a sintonia com' : 'Sintonizar'} ${item.nome}`}
                      disabled={acao.ocupado}
                      onClick={() => void mudarAFicha(() => api.usar(id, item.codigo, item.vestido, !item.sintonizado))}
                    >
                      {item.sintonizado ? 'Encerrar sintonia' : 'Sintonizar'}
                    </button>
                  )}
                  {item.pacote && (
                    <button
                      type="button"
                      className="botao botao-contorno botao-pequeno"
                      disabled={acao.ocupado}
                      onClick={() => void mudar(() => api.abrirPacote(id, item.codigo), `Abriu ${item.nome}.`)}
                    >
                      Abrir pacote
                    </button>
                  )}
                  <button
                    type="button"
                    className="botao botao-contorno botao-pequeno"
                    disabled={acao.ocupado}
                    aria-label={`Tirar 1 ${item.nome}`}
                    onClick={() => void mudarAFicha(() => api.remover(id, item.codigo, 1))}
                  >
                    −1
                  </button>
                  {item.quantidade > 1 && (
                    <button
                      type="button"
                      className="botao botao-contorno botao-pequeno"
                      disabled={acao.ocupado}
                      onClick={() => void mudarAFicha(() => api.remover(id, item.codigo, item.quantidade))}
                    >
                      Tirar todos
                    </button>
                  )}
                </div>
                {item.cargas && (
                  <div className={secoes.cargas} role="group" aria-label={`Cargas de ${item.nome}`}>
                    <button
                      type="button"
                      className="botao botao-contorno botao-pequeno"
                      aria-label="Gastar 1 carga"
                      disabled={acao.ocupado || item.cargas.restantes === 0}
                      onClick={() => void mudar(() => api.mudarCargas(id, item.codigo, item.cargas!.restantes - 1))}
                    >
                      −
                    </button>
                    <span>
                      <strong>{item.cargas.restantes}</strong> de {item.cargas.total} cargas
                    </span>
                    <button
                      type="button"
                      className="botao botao-contorno botao-pequeno"
                      aria-label="Devolver 1 carga"
                      disabled={acao.ocupado || item.cargas.restantes === item.cargas.total}
                      onClick={() => void mudar(() => api.mudarCargas(id, item.codigo, item.cargas!.restantes + 1))}
                    >
                      +
                    </button>
                    <span className="ds-rotulo">{recargaEscrita(item.cargas.recarga)}</span>
                  </div>
                )}
                {detalhe === item.codigo && (
                  <div className={secoes.detalheDoItem}>
                    {item.descricao || item.efeitos.length > 0 || item.magico ? (
                      <DetalheDoItem item={{ descricao: item.descricao, magico: item.magico }} efeitos={item.efeitos} />
                    ) : (
                      <p className="discreto">Esse item não tem descrição.</p>
                    )}
                  </div>
                )}
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className={`folha ${secoes.secao}`} aria-labelledby="titulo-adicionar">
        <h2 id="titulo-adicionar">Adicionar itens</h2>
        {itens.lista.erro && <Erro erro={itens.lista.erro} />}
        {itens.rascunho ? (
          <FormularioDeConteudo
            key={`${itens.rascunho.id}-${itens.rascunho.valores.nome}`}
            singular="item"
            campos={campos}
            inicial={itens.rascunho}
            aoSalvar={(pedido) => void itens.salvar(pedido).then((salvo) => salvo && setBusca(salvo.nome))}
            cancelar={itens.cancelar}
            ocupado={itens.ocupado}
            erro={itens.erro}
          />
        ) : (
          itens.lista.dados && (
            <>
              <Erro erro={itens.erro} />
              <ListaDeConteudo
                singular="item"
                entradas={itens.lista.dados.filter((i) => !ehFamilia(i.dados)).map((i) => entradaDeItem(i, unidade))}
                busca={busca}
                aoBuscar={setBusca}
                exemplo="corda, tocha, espada..."
                aberta={itens.aberta}
                aoAbrir={itens.abrir}
                aoCriar={itens.criar}
                porVez={8}
                grupos={GRUPOS}
                detalhe={(item) => (
                  <>
                    <form
                      className={secoes.linhaDeFormulario}
                      onSubmit={(e) => {
                        e.preventDefault()
                        void mudar(() => api.ganhar(id, item.dados.magico?.bases?.length ? `${item.codigo}:${bases[item.codigo] ?? item.dados.magico.bases[0]}` : item.codigo, quantidade), `Ganhou ${quantidade} ${item.nome}.`)
                      }}
                    >
                      <label className={`campo ${secoes.estreito}`}>
                        <span>Quantidade</span>
                        <input type="number" min={1} value={quantidade} onChange={(e) => setQuantidade(Math.max(1, Number(e.target.value)))} />
                      </label>
                      {!!item.dados.magico?.bases?.length && (
                        <EscolherBase
                          bases={item.dados.magico.bases}
                          nomes={nomes}
                          valor={bases[item.codigo] ?? item.dados.magico.bases[0]!}
                          aoMudar={(base) => setBases({ ...bases, [item.codigo]: base })}
                        />
                      )}
                      <button className="ds-botao" disabled={acao.ocupado}>
                        Ganhar
                      </button>
                      {item.dados.preco && (
                        <button
                          type="button"
                          className="ds-botao ds-botao--contorno"
                          disabled={acao.ocupado}
                          onClick={() => void mudar(() => api.comprar(id, item.codigo, quantidade), `Comprou ${quantidade} ${item.nome}.`)}
                        >
                          Comprar por {precoDe(item.dados.preco)}
                        </button>
                      )}
                    </form>
                    <DetalheDoItem item={item.dados} efeitos={item.efeitos} nomes={nomes} />
                    {item.origem !== 'SRD' && item.fonte && <p className="ds-rotulo">Fonte: {item.fonte}</p>}
                    <div className={secoes.acoesDoConteudo}>
                      <AcoesDoConteudo
                        item={item}
                        duplicar={() => itens.duplicar(item)}
                        editar={() => itens.editar(item)}
                        apagar={() => void itens.apagar(item)}
                        ocupado={itens.ocupado}
                      />
                    </div>
                  </>
                )}
              />
              <ImportarEExportar tipo="ITEM" singular="item" aoImportar={itens.lista.recarregar} />
            </>
          )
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
  )
}

/** "vestida", "em uso, sintonizado": o que vem antes do tipo, na linha do item. */
function estadoDoItem(item: LinhaDoInventario): string {
  const uso = item.vestido && (item.categoria === 'ARMADURA' ? 'Vestindo' : 'Em uso')
  return [uso, item.sintonizado && (uso ? 'sintonizado' : 'Sintonizado')].filter(Boolean).join(', ')
}

function verboDeUso(item: LinhaDoInventario): string {
  if (item.categoria === 'ARMADURA') return item.vestido ? 'Tirar do corpo' : 'Vestir'
  return item.vestido ? 'Guardar' : 'Usar'
}
