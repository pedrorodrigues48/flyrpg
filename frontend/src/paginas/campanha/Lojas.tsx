import { useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router'
import { campanhas, conteudos, lojas as api } from '../../api/fly'
import type { Conteudo, DadosDeItem, GrupoDeItem, Loja, Lojas as LojasDaMesa, Moeda, PedidoDeLoja, Prateleira } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { GRUPOS, precoDe } from '../../componentes/conteudo/itens'
import { Erro } from '../../componentes/Erro'
import { useAoVivo } from '../../mesa/contextoDaMesa'
import { ProvedorDaMesa } from '../../mesa/ProvedorDaMesa'
import { temaDoSistema, useTema } from '../../tema/tema'
import { MOEDAS } from '../../util/formato'
import { normalizar } from '../../util/monstros'
import { bolsaEscrita, temMoedas } from '../../util/tesouro'
import { useAcao, useCarregar } from '../../util/usarDados'
import { EscolherItem } from './EscolherItem'
import folha from './Campanha.module.css'
import estilo from './Lojas.module.css'

const GRUPOS_COM_PRECO: GrupoDeItem[] = ['ARMA', 'ARMADURA', 'MUNICAO', 'AVENTURA', 'PACOTE', 'FERRAMENTA', 'FOCO', 'INSTRUMENTO', 'JOGO', 'MONTARIA', 'VEICULO', 'EMBARCACAO']
/** Uma loja cheia tem dezenas de itens: a partir daqui aparece a busca. */
const ITENS_SEM_BUSCA = 10

type Mudar = (chamada: () => Promise<LojasDaMesa>, recado?: string) => Promise<boolean>

export function Lojas() {
  const campanhaId = Number(useParams().id)
  const campanha = useCarregar(() => campanhas.ver(campanhaId), `campanha-${campanhaId}`)
  useTema(temaDoSistema(campanha.dados?.sistema))
  if (!campanha.dados) return campanha.erro ? <Erro erro={campanha.erro} /> : <Carregando />
  return (
    <ProvedorDaMesa campanhaId={campanhaId}>
      <div className={folha.pagina}>
        <div className={folha.cabecalho}>
          <h1>Lojas</h1>
          <Link to={`/campanhas/${campanhaId}`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
            Voltar à campanha
          </Link>
        </div>
        <ListaDeLojas campanhaId={campanhaId} souMestre={campanha.dados.meuPapel === 'MESTRE'} />
      </div>
    </ProvedorDaMesa>
  )
}

function ListaDeLojas({ campanhaId, souMestre }: { campanhaId: number; souMestre: boolean }) {
  const lojas = useCarregar(() => api.ver(campanhaId), `lojas-${campanhaId}`)
  const acao = useAcao()
  const [recado, setRecado] = useState<string | null>(null)
  useAoVivo(['loja', 'reconectou'], lojas.recarregar)
  if (!lojas.dados) return lojas.erro ? <Erro erro={lojas.erro} /> : <Carregando />

  const { lojas: todas, personagem, bolsa } = lojas.dados
  const mudar: Mudar = async (chamada, novoRecado) => {
    setRecado(null)
    const novas = await acao.executar(chamada)
    if (!novas) return false
    lojas.trocar(novas)
    if (novoRecado) setRecado(novoRecado)
    return true
  }

  return (
    <>
      {bolsa && (
        <p>
          <strong>{personagem}</strong> tem {temMoedas(bolsa) ? bolsaEscrita(bolsa) : 'a bolsa vazia'}.
        </p>
      )}
      {!souMestre && !personagem && <p>Para comprar, escolha seu personagem na página da campanha.</p>}
      <Erro erro={acao.erro} />
      <p role="status">{recado}</p>
      {todas.length === 0 && <p>{souMestre ? 'Nenhuma loja ainda. Crie a primeira.' : 'Nenhuma loja aberta agora. Quando o mestre abrir uma, ela aparece aqui.'}</p>}
      {todas.map((l) =>
        souMestre ? (
          <LojaDoMestre key={l.id} campanhaId={campanhaId} loja={l} ocupado={acao.ocupado} mudar={mudar} />
        ) : (
          <LojaDoJogador key={l.id} campanhaId={campanhaId} loja={l} podeComprar={!!personagem} ocupado={acao.ocupado} mudar={mudar} />
        ),
      )}
      {souMestre && <NovaLoja campanhaId={campanhaId} ocupado={acao.ocupado} mudar={mudar} />}
    </>
  )
}

function useBusca(itens: Prateleira[]) {
  const [busca, setBusca] = useState('')
  const termo = normalizar(busca.trim())
  return {
    achados: termo ? itens.filter((i) => normalizar(i.nome).includes(termo)) : itens,
    campo: itens.length > ITENS_SEM_BUSCA && (
      <label className="ds-campo">
        <span>Buscar nesta loja</span>
        <input value={busca} onChange={(e) => setBusca(e.target.value)} autoComplete="off" />
      </label>
    ),
  }
}

type Balcao = { campanhaId: number; loja: Loja; podeComprar: boolean; ocupado: boolean; mudar: Mudar }

function LojaDoJogador({ campanhaId, loja, podeComprar, ocupado, mudar }: Balcao) {
  const { achados, campo } = useBusca(loja.itens)
  return (
    <section className={`ds-folha ${folha.folha}`} aria-label={loja.nome}>
      <h2 className="ds-titulo">{loja.nome}</h2>
      {loja.descricao && <p className={folha.texto}>{loja.descricao}</p>}
      {campo}
      {achados.length === 0 && <p>Nada na prateleira.</p>}
      <ul className={estilo.prateleiras}>
        {achados.map((i) => (
          <li key={i.id}>
            <NomeEPreco item={i} />
            <Negocio
              nome={i.nome}
              verbo="Comprar"
              maximo={Math.min(20, i.estoque ?? 20)}
              ocupado={ocupado || !podeComprar}
              fazer={(q) => mudar(() => api.negociar(campanhaId, loja.id, 'compras', i.codigo, q), `Comprou ${q}× ${i.nome}.`)}
            />
          </li>
        ))}
      </ul>
      {loja.vende.length > 0 && (
        <details>
          <summary className={estilo.abrir}>Vender para esta loja</summary>
          <p className="ds-rotulo">Paga {loja.compraPor}% do preço do catálogo.</p>
          <ul className={estilo.prateleiras}>
            {loja.vende.map((v) => (
              <li key={v.codigo}>
                <span className={estilo.nome}>
                  <strong>{v.nome}</strong> <span className="ds-rotulo">{v.paga} cada, você tem {v.quantidade}</span>
                </span>
                <Negocio
                  nome={v.nome}
                  verbo="Vender"
                  maximo={Math.min(20, v.quantidade)}
                  ocupado={ocupado}
                  fazer={(q) => mudar(() => api.negociar(campanhaId, loja.id, 'vendas', v.codigo, q), `Vendeu ${q}× ${v.nome}.`)}
                />
              </li>
            ))}
          </ul>
        </details>
      )}
    </section>
  )
}

function NomeEPreco({ item }: { item: Prateleira }) {
  return (
    <span className={estilo.nome}>
      <strong>{item.nome}</strong>{' '}
      <span className="ds-rotulo">
        {precoDe(item.preco)}
        {item.estoque !== null && (item.estoque === 0 ? ', acabou' : `, restam ${item.estoque}`)}
      </span>
      {item.descricao && (
        <details>
          <summary className="ds-rotulo">Ver descrição</summary>
          <p className={folha.texto}>{item.descricao}</p>
        </details>
      )}
    </span>
  )
}

type DoNegocio = { nome: string; verbo: string; maximo: number; ocupado: boolean; fazer: (quantidade: number) => Promise<boolean> }

function Negocio({ nome, verbo, maximo, ocupado, fazer }: DoNegocio) {
  const [quantidade, setQuantidade] = useState(1)
  return (
    <span className={estilo.quantos}>
      <span className="ds-campo">
        <input
          type="number"
          min={1}
          max={Math.max(1, maximo)}
          value={quantidade}
          aria-label={`${verbo} quantos: ${nome}`}
          onChange={(e) => setQuantidade(Number(e.target.value))}
        />
      </span>
      <button
        type="button"
        className="ds-botao ds-botao--pequeno"
        aria-label={`${verbo} ${nome}`}
        disabled={ocupado || quantidade < 1 || quantidade > maximo}
        onClick={() => void fazer(quantidade).then((ok) => ok && setQuantidade(1))}
      >
        {verbo}
      </button>
    </span>
  )
}

type DoMestre = { campanhaId: number; loja: Loja; ocupado: boolean; mudar: Mudar }

function LojaDoMestre({ campanhaId, loja, ocupado, mudar }: DoMestre) {
  const catalogo = useCarregar(() => conteudos.listar('ITEM'), 'conteudos-ITEM')
  const { achados, campo } = useBusca(loja.itens)
  const [novo, setNovo] = useState<{ codigo: string; nome: string; item: Conteudo<DadosDeItem> } | null>(null)
  const [mexendo, setMexendo] = useState<number | null>(null)
  const [grupo, setGrupo] = useState<GrupoDeItem>('ARMA')

  return (
    <section className={`ds-folha ${folha.folha}`} aria-label={loja.nome}>
      <div className={folha.cabecalho}>
        <h2 className="ds-titulo">{loja.nome}</h2>
        <span className="ds-etiqueta">{loja.aberta ? 'Aberta' : 'Fechada: só você vê'}</span>
      </div>
      {loja.descricao && <p className={folha.texto}>{loja.descricao}</p>}
      <div className={folha.acoes}>
        <button
          type="button"
          className="ds-botao ds-botao--pequeno"
          disabled={ocupado}
          onClick={() => void mudar(() => api.editar(campanhaId, loja.id, { ...dados(loja), aberta: !loja.aberta }))}
        >
          {loja.aberta ? 'Fechar a loja' : 'Abrir para os jogadores'}
        </button>
        <button
          type="button"
          className="ds-botao ds-botao--perigo ds-botao--pequeno"
          disabled={ocupado}
          onClick={() => window.confirm(`Apagar a loja "${loja.nome}"?`) && void mudar(() => api.apagar(campanhaId, loja.id))}
        >
          Apagar
        </button>
      </div>
      <details>
        <summary className={estilo.abrir}>Nome, descrição e quanto ela paga</summary>
        <FormularioDaLoja inicial={dados(loja)} botao="Salvar" ocupado={ocupado} enviar={(p) => mudar(() => api.editar(campanhaId, loja.id, p))} />
      </details>

      {campo}
      {loja.itens.length === 0 && <p>Prateleira vazia. Ponha um item ou um grupo inteiro.</p>}
      <ul className={estilo.prateleiras} aria-label={`Prateleira de ${loja.nome}`}>
        {achados.map((i) => (
          <li key={i.id}>
            {mexendo === i.id ? (
              <PrecoEEstoque
                nome={i.nome}
                inicial={i}
                ocupado={ocupado}
                salvar={async (preco, estoque) => {
                  if (await mudar(() => api.porItem(campanhaId, loja.id, { codigo: i.codigo, preco, estoque }))) setMexendo(null)
                }}
                cancelar={() => setMexendo(null)}
              />
            ) : (
              <>
                <NomeEPreco item={i} />
                <span className={estilo.quantos}>
                  <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" aria-label={`Mudar ${i.nome}`} onClick={() => setMexendo(i.id)}>
                    Mudar
                  </button>
                  <button
                    type="button"
                    className="ds-botao ds-botao--contorno ds-botao--pequeno"
                    aria-label={`Tirar ${i.nome}`}
                    disabled={ocupado}
                    onClick={() => void mudar(() => api.tirarItem(campanhaId, loja.id, i.id))}
                  >
                    Tirar
                  </button>
                </span>
              </>
            )}
          </li>
        ))}
      </ul>

      <EscolherItem catalogo={catalogo.dados ?? []} aoEscolher={(codigo, nome, item) => setNovo({ codigo, nome, item })} />
      {novo && (
        <PrecoEEstoque
          key={novo.codigo}
          nome={novo.nome}
          inicial={{ preco: novo.item.dados.preco ?? { quantidade: 0, moeda: 'PO' }, estoque: null }}
          ocupado={ocupado}
          salvar={async (preco, estoque) => {
            if (await mudar(() => api.porItem(campanhaId, loja.id, { codigo: novo.codigo, preco, estoque }))) setNovo(null)
          }}
          cancelar={() => setNovo(null)}
        />
      )}
      <div className={estilo.grupo}>
        <label className="ds-campo">
          <span>Pôr um grupo inteiro, pelo preço do catálogo</span>
          <select value={grupo} onChange={(e) => setGrupo(e.target.value as GrupoDeItem)}>
            {GRUPOS_COM_PRECO.map((g) => (
              <option key={g} value={g}>
                {GRUPOS[g]}
              </option>
            ))}
          </select>
        </label>
        <button type="button" className="ds-botao ds-botao--contorno" disabled={ocupado} onClick={() => void mudar(() => api.porGrupo(campanhaId, loja.id, grupo))}>
          Pôr o grupo
        </button>
      </div>
    </section>
  )
}

type DoPreco = {
  nome: string
  inicial: { preco: { quantidade: number; moeda: Moeda }; estoque: number | null }
  ocupado: boolean
  salvar: (preco: { quantidade: number; moeda: Moeda }, estoque: number | null) => Promise<void>
  cancelar: () => void
}

function PrecoEEstoque({ nome, inicial, ocupado, salvar, cancelar }: DoPreco) {
  const [quantidade, setQuantidade] = useState(inicial.preco.quantidade ? String(inicial.preco.quantidade) : '')
  const [moeda, setMoeda] = useState<Moeda>(inicial.preco.moeda)
  const [estoque, setEstoque] = useState(inicial.estoque === null ? '' : String(inicial.estoque))

  function enviar(evento: FormEvent) {
    evento.preventDefault()
    void salvar({ quantidade: Number(quantidade), moeda }, estoque === '' ? null : Number(estoque))
  }

  return (
    <form className={estilo.preco} onSubmit={enviar} aria-label={`Preço de ${nome}`}>
      <strong>{nome}</strong>
      <label className="ds-campo">
        <span>Preço</span>
        <input type="number" min={0} max={1000000} required value={quantidade} onChange={(e) => setQuantidade(e.target.value)} />
      </label>
      <label className="ds-campo">
        <span>Moeda</span>
        <select value={moeda} onChange={(e) => setMoeda(e.target.value as Moeda)}>
          {MOEDAS.map((m) => (
            <option key={m.codigo} value={m.codigo}>
              {m.nome}
            </option>
          ))}
        </select>
      </label>
      <label className="ds-campo">
        <span>Quantos tem</span>
        <input type="number" min={0} max={9999} placeholder="sem limite" value={estoque} onChange={(e) => setEstoque(e.target.value)} />
      </label>
      <button className="ds-botao ds-botao--pequeno" disabled={ocupado}>
        Pôr na prateleira
      </button>
      <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={cancelar}>
        Cancelar
      </button>
    </form>
  )
}

const dados = ({ nome, descricao, aberta, compraPor }: Loja): PedidoDeLoja => ({ nome, descricao, aberta, compraPor })

function NovaLoja({ campanhaId, ocupado, mudar }: { campanhaId: number; ocupado: boolean; mudar: Mudar }) {
  const [vez, setVez] = useState(0)
  return (
    <section className={`ds-folha ${folha.folha}`} aria-labelledby="nova-loja">
      <h2 id="nova-loja" className="ds-titulo">
        Nova loja
      </h2>
      <FormularioDaLoja
        key={vez}
        inicial={{ nome: '', descricao: '', aberta: false, compraPor: 50 }}
        botao="Criar loja"
        ocupado={ocupado}
        enviar={async (pedido) => {
          const criou = await mudar(() => api.criar(campanhaId, pedido))
          if (criou) setVez((v) => v + 1)
          return criou
        }}
      />
    </section>
  )
}

type Formulario = { inicial: PedidoDeLoja; botao: string; ocupado: boolean; enviar: (pedido: PedidoDeLoja) => Promise<boolean> }

function FormularioDaLoja({ inicial, botao, ocupado, enviar }: Formulario) {
  const [nome, setNome] = useState(inicial.nome)
  const [descricao, setDescricao] = useState(inicial.descricao)
  const [compraPor, setCompraPor] = useState(String(inicial.compraPor))
  return (
    <form
      className={folha.formulario}
      onSubmit={(e) => {
        e.preventDefault()
        void enviar({ nome, descricao, aberta: inicial.aberta, compraPor: Number(compraPor) || 0 })
      }}
    >
      <label className="ds-campo">
        <span>Nome da loja</span>
        <input value={nome} maxLength={60} required onChange={(e) => setNome(e.target.value)} placeholder="Ferraria do Osk" />
      </label>
      <label className="ds-campo">
        <span>Descrição (os jogadores leem)</span>
        <textarea value={descricao} maxLength={300} rows={2} onChange={(e) => setDescricao(e.target.value)} />
      </label>
      <label className="ds-campo">
        <span>Quanto paga ao comprar dos jogadores, em % do preço (0 = não compra)</span>
        <input type="number" min={0} max={100} value={compraPor} onChange={(e) => setCompraPor(e.target.value)} />
      </label>
      <button className="ds-botao" disabled={ocupado}>
        {botao}
      </button>
    </form>
  )
}
