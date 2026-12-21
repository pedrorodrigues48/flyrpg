import { useState, type FormEvent } from 'react'
import { Link, useParams } from 'react-router'
import { campanhas, compendio, monstrosDaCampanha } from '../../api/fly'
import type { Monstro, PedidoDeMonstro } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { temaDoSistema, useTema } from '../../tema/tema'
import { ATRIBUTOS, formatarNumero, metros, sinal } from '../../util/formato'
import { useAcao, useCarregar } from '../../util/usarDados'
import estilo from './Bestiario.module.css'
import folha from './Campanha.module.css'

/** Do mais fraco ao mais forte, como a tabela do SRD. */
const NDS = ['0', '1/8', '1/4', '1/2', ...Array.from({ length: 30 }, (_, i) => String(i + 1))]

/** Tira acento e caixa para a busca achar "urso" em "Urso-Pardo" e "carnical" em "Carniçal". */
function normalizar(texto: string): string {
  return texto.normalize('NFD').replace(/\p{Diacritic}/gu, '').toLowerCase()
}

type Campos = {
  nome: string
  tamanho: string
  tipo: string
  alinhamento: string
  ca: string
  pv: string
  dadosDeVida: string
  deslocamento: string
  atributos: Record<(typeof ATRIBUTOS)[number]['chave'], string>
  nd: string
  acoes: string
}
type Rascunho = { id: number | null; campos: Campos }

function rascunhoDe(m: Monstro | null, comoCopia: boolean): Rascunho {
  const a = m?.atributos
  return {
    id: m && m.proprio && !comoCopia ? m.id : null,
    campos: {
      nome: m ? (comoCopia ? `${m.nome} (variação)` : m.nome) : '',
      tamanho: m?.tamanho ?? 'Médio',
      tipo: m?.tipo ?? '',
      alinhamento: m?.alinhamento ?? '',
      ca: String(m?.classeDeArmadura ?? 10),
      pv: String(m?.pv ?? 10),
      dadosDeVida: m?.dadosDeVida ?? '',
      deslocamento: String(m?.deslocamento ?? 30),
      atributos: {
        forca: String(a?.forca ?? 10),
        destreza: String(a?.destreza ?? 10),
        constituicao: String(a?.constituicao ?? 10),
        inteligencia: String(a?.inteligencia ?? 10),
        sabedoria: String(a?.sabedoria ?? 10),
        carisma: String(a?.carisma ?? 10),
      },
      nd: m?.nd ?? '1/4',
      acoes: m?.acoes ?? '',
    },
  }
}

function pedidoDe(c: Campos): PedidoDeMonstro {
  return {
    nome: c.nome,
    tamanho: c.tamanho,
    tipo: c.tipo,
    alinhamento: c.alinhamento,
    classeDeArmadura: Number(c.ca),
    pv: Number(c.pv),
    dadosDeVida: c.dadosDeVida,
    deslocamento: Number(c.deslocamento),
    forca: Number(c.atributos.forca),
    destreza: Number(c.atributos.destreza),
    constituicao: Number(c.atributos.constituicao),
    inteligencia: Number(c.atributos.inteligencia),
    sabedoria: Number(c.atributos.sabedoria),
    carisma: Number(c.atributos.carisma),
    nd: c.nd,
    acoes: c.acoes,
  }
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
  const [origem, setOrigem] = useState<'TODOS' | 'SRD' | 'PROPRIOS'>('TODOS')
  const [aberto, setAberto] = useState<Monstro | null>(null)
  const [rascunho, setRascunho] = useState<Rascunho | null>(null)

  const erro = campanha.erro ?? srd.erro ?? proprios.erro
  if (erro) return <Erro erro={erro} />
  if (!srd.dados || !proprios.dados) return <Carregando />

  const termo = normalizar(busca.trim())
  const todos = [
    ...(origem === 'SRD' ? [] : proprios.dados),
    ...(origem === 'PROPRIOS' ? [] : srd.dados),
  ]
    .filter((m) => !termo || normalizar(`${m.nome} ${m.tipo}`).includes(termo))
    .sort((a, b) => NDS.indexOf(a.nd) - NDS.indexOf(b.nd) || a.nome.localeCompare(b.nome, 'pt'))

  async function salvar(evento: FormEvent) {
    evento.preventDefault()
    if (!rascunho) return
    const pedido = pedidoDe(rascunho.campos)
    const salvo = await acao.executar(() =>
      rascunho.id === null ? monstrosDaCampanha.criar(campanhaId, pedido) : monstrosDaCampanha.editar(campanhaId, rascunho.id, pedido),
    )
    if (salvo) {
      setRascunho(null)
      setAberto(salvo)
      proprios.recarregar()
    }
  }

  async function apagar(m: Monstro) {
    if (m.id === null || !window.confirm(`Apagar ${m.nome} do bestiário?`)) return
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
          <div className={estilo.filtros}>
            <label className="ds-campo">
              <span>Buscar</span>
              <input value={busca} onChange={(e) => setBusca(e.target.value)} placeholder="goblin, morto-vivo..." autoComplete="off" />
            </label>
            <label className="ds-campo">
              <span>De onde</span>
              <select value={origem} onChange={(e) => setOrigem(e.target.value as typeof origem)}>
                <option value="TODOS">Todos</option>
                <option value="SRD">Só do SRD</option>
                <option value="PROPRIOS">Só os meus</option>
              </select>
            </label>
          </div>
          <button type="button" className="ds-botao" onClick={() => setRascunho(rascunhoDe(null, false))}>
            Novo monstro
          </button>

          {todos.length === 0 ? (
            <p>Nenhum monstro com esse nome.{origem !== 'SRD' && ' Crie o seu em "Novo monstro".'}</p>
          ) : (
            <ul className={estilo.lista}>
              {todos.map((m) => (
                <li key={m.codigo ?? `p${m.id}`}>
                  <button
                    type="button"
                    className={estilo.item}
                    aria-current={aberto === m || undefined}
                    onClick={() => {
                      setAberto(m)
                      setRascunho(null)
                    }}
                  >
                    <span className={estilo.nome}>{m.nome}</span>
                    <span className="ds-rotulo">
                      {m.tipo} · {m.tamanho}
                      {m.proprio && ' · meu'}
                    </span>
                    <span className={`ds-numero ${estilo.nd}`} title="Nível de desafio">
                      ND {m.nd}
                    </span>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </section>

        <div className={folha.pilha}>
          {rascunho && <Formulario rascunho={rascunho} trocar={setRascunho} salvar={(e) => void salvar(e)} acao={acao} />}
          {!rascunho && aberto && (
            <Ficha
              monstro={aberto}
              copiar={() => setRascunho(rascunhoDe(aberto, true))}
              editar={() => setRascunho(rascunhoDe(aberto, false))}
              apagar={() => void apagar(aberto)}
            />
          )}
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
        {m.acoes.split('\n\n').map((trecho) => (
          <p key={trecho}>{trecho}</p>
        ))}
      </div>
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

function Formulario({
  rascunho,
  trocar,
  salvar,
  acao,
}: {
  rascunho: Rascunho
  trocar: (r: Rascunho | null) => void
  salvar: (e: FormEvent) => void
  acao: ReturnType<typeof useAcao>
}) {
  const c = rascunho.campos
  const mudar = (parte: Partial<Campos>) => trocar({ ...rascunho, campos: { ...c, ...parte } })
  const deslocamento = Number(c.deslocamento)

  return (
    <form className={`ds-folha ${folha.folha}`} onSubmit={salvar} aria-label="Monstro">
      <h2 className="ds-titulo">{rascunho.id === null ? 'Novo monstro' : 'Editar monstro'}</h2>
      <label className="ds-campo">
        <span>Nome</span>
        <input value={c.nome} required maxLength={80} onChange={(e) => mudar({ nome: e.target.value })} />
      </label>
      <div className={estilo.linha}>
        <label className="ds-campo">
          <span>Tamanho</span>
          <select value={c.tamanho} onChange={(e) => mudar({ tamanho: e.target.value })}>
            {['Miúdo', 'Pequeno', 'Médio', 'Grande', 'Enorme', 'Imenso'].map((t) => (
              <option key={t}>{t}</option>
            ))}
          </select>
        </label>
        <label className="ds-campo">
          <span>Tipo</span>
          <input value={c.tipo} required maxLength={60} placeholder="Fera, morto-vivo..." onChange={(e) => mudar({ tipo: e.target.value })} />
        </label>
        <label className="ds-campo">
          <span>Alinhamento</span>
          <input value={c.alinhamento} maxLength={60} onChange={(e) => mudar({ alinhamento: e.target.value })} />
        </label>
      </div>
      <div className={estilo.linha}>
        <Numero rotulo="CA" valor={c.ca} min={1} max={40} aoMudar={(ca) => mudar({ ca })} />
        <Numero rotulo="PV" valor={c.pv} min={1} max={9999} aoMudar={(pv) => mudar({ pv })} />
        <label className="ds-campo">
          <span>Dados de vida</span>
          <input value={c.dadosDeVida} maxLength={30} placeholder="2d8+4" onChange={(e) => mudar({ dadosDeVida: e.target.value })} />
        </label>
        <Numero
          rotulo={`Deslocamento (pés)${deslocamento > 0 ? `, ${metros(deslocamento)}` : ''}`}
          valor={c.deslocamento}
          min={0}
          max={500}
          aoMudar={(d) => mudar({ deslocamento: d })}
        />
      </div>
      <div className={estilo.linhaDeAtributos}>
        {ATRIBUTOS.map((a) => (
          <Numero
            key={a.codigo}
            rotulo={a.sigla}
            valor={c.atributos[a.chave]}
            min={1}
            max={30}
            aoMudar={(v) => mudar({ atributos: { ...c.atributos, [a.chave]: v } })}
          />
        ))}
      </div>
      <label className="ds-campo">
        <span>Nível de desafio</span>
        <select value={c.nd} onChange={(e) => mudar({ nd: e.target.value })}>
          {NDS.map((nd) => (
            <option key={nd}>{nd}</option>
          ))}
        </select>
      </label>
      <label className="ds-campo">
        <span>Traços e ações (separe com uma linha em branco)</span>
        <textarea rows={8} value={c.acoes} maxLength={20000} onChange={(e) => mudar({ acoes: e.target.value })} />
      </label>
      <Erro erro={acao.erro} />
      <div className={folha.acoes}>
        <button className="ds-botao" disabled={acao.ocupado}>
          Salvar monstro
        </button>
        <button type="button" className="ds-botao ds-botao--contorno" onClick={() => trocar(null)}>
          Cancelar
        </button>
      </div>
    </form>
  )
}

function Numero({ rotulo, valor, min, max, aoMudar }: { rotulo: string; valor: string; min: number; max: number; aoMudar: (v: string) => void }) {
  return (
    <label className="ds-campo">
      <span>{rotulo}</span>
      <input type="number" inputMode="numeric" value={valor} min={min} max={max} required onChange={(e) => aoMudar(e.target.value)} />
    </label>
  )
}
