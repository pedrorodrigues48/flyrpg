import { useState } from 'react'
import { agentes, type ArmaDoAgente, type ItemDoAgente, type ItemNaFicha } from '../../api/op'
import { ListaDeConteudo, type Entrada } from '../../componentes/conteudo/ListaDeConteudo'
import { Passos } from '../../sistemas/op/Passos'
import { NumeroEditavel } from '../personagem/NumeroEditavel'
import { useDoAgente, type DoAgente } from './contexto'
import { DetalheDaArma, DetalheDoItem } from './Detalhes'
import dossie from './Dossie.module.css'
import { entradaDeArma, entradaDeItem } from './entradas'
import estilo from './Mochila.module.css'
import { armaEscrita, categoria, espacos, TIPOS_DE_ITEM } from './nomes'

export function Mochila() {
  const contexto = useDoAgente()
  const { agente } = contexto
  const [pondo, setPondo] = useState(false)
  return (
    <div className={dossie.folhas}>
      <Carga contexto={contexto} />
      <Patente contexto={contexto} />
      <section className={`ds-folha ${dossie.folha} ${dossie.inteira}`} aria-labelledby="titulo-inventario">
        <div className={estilo.cabeca}>
          <h2 id="titulo-inventario" className={dossie.titulo}>
            Inventário
          </h2>
          <button type="button" className="ds-botao" aria-expanded={pondo} onClick={() => setPondo((p) => !p)}>
            {pondo ? 'Fechar a lista' : 'Pôr na mochila'}
          </button>
        </div>
        {pondo && <PorNaMochila contexto={contexto} />}
        {agente.itens.length === 0 ? (
          <p>Mochila vazia. O que você puser aqui conta no peso, e a arma em uso vira um ataque.</p>
        ) : (
          <ul className={estilo.itens}>
            {agente.itens.map((i) => (
              <LinhaDoItem key={i.item.id} linha={i} contexto={contexto} />
            ))}
          </ul>
        )}
      </section>
    </div>
  )
}

type Props = { contexto: DoAgente }

function Carga({ contexto: { agente } }: Props) {
  const { carga } = agente.ficha
  return (
    <section className={`ds-folha ${dossie.folha}`} aria-labelledby="titulo-carga">
      <h2 id="titulo-carga" className={dossie.titulo}>
        Carga
      </h2>
      <p className={estilo.grande}>
        {carga.usada} <small>de {espacos(carga.limite)}</small>
      </p>
      <span className={estilo.barra} data-demais={carga.sobrecarregado || undefined} aria-hidden="true">
        <span style={{ width: `${Math.min(100, (carga.usada / Math.max(1, carga.limite)) * 100)}%` }} />
      </span>
      <p className={carga.sobrecarregado ? estilo.alerta : undefined}>
        {carga.passouDoMaximo
          ? `Passou do máximo de ${carga.maximo}: não dá para carregar tudo.`
          : carga.sobrecarregado
            ? 'Sobrecarregado: Defesa, deslocamento e algumas perícias já caíram na ficha.'
            : `Dá para levar até ${carga.maximo}, com penalidade.`}
      </p>
    </section>
  )
}

function Patente({ contexto: { agente, catalogo, mudar } }: Props) {
  const patente = catalogo.patentes.find((p) => p.codigo === agente.ficha.patente) ?? catalogo.patentes[0]!
  return (
    <section className={`ds-folha ${dossie.folha}`} aria-labelledby="titulo-patente">
      <h2 id="titulo-patente" className={dossie.titulo}>
        Patente
      </h2>
      <div className={estilo.patente}>
        <p>
          <strong>{patente.nome}</strong>
          <span>Limite de crédito {patente.credito.toLowerCase()}</span>
        </p>
        <p>
          <NumeroEditavel
            valor={agente.escolhas.prestigio} rotulo="Prestígio" className={estilo.prestigio}
            aoMudar={(pontos) => void mudar(() => agentes.mudarPrestigio(agente.id, pontos))}
          />
          <span>de prestígio</span>
        </p>
      </div>
      <dl className={estilo.categorias}>
        {patente.porCategoria.map((limite, i) => {
          const tem = agente.ficha.itensPorCategoria[i] ?? 0
          return (
            <div key={i} data-demais={tem > limite || undefined}>
              <dt>Categoria {categoria(i + 1)}</dt>
              <dd>
                {tem} de {limite}
              </dd>
            </div>
          )
        })}
      </dl>
    </section>
  )
}

function LinhaDoItem({ linha: { item, tipo, descricao, arma, pedePericia }, contexto: { agente, catalogo, mudar } }: { linha: ItemNaFicha } & Props) {
  const muda = (mudanca: Parameters<typeof agentes.mudarItem>[2]) => void mudar(() => agentes.mudarItem(agente.id, item.id, mudanca))
  const veste = tipo !== null && tipo !== 'MUNICAO' && tipo !== 'EXPLOSIVO' && tipo !== 'OPERACIONAL'
  return (
    <li className={estilo.item}>
      <div className={estilo.oQue}>
        <h3>{item.nome}</h3>
        <p>
          {arma ? armaEscrita(arma) : descricao}
          {!arma && descricao && ' '}
          <span>
            {espacos(item.espacos)}
            {item.categoria > 0 && `, categoria ${categoria(item.categoria)}`}
          </span>
        </p>
      </div>
      {pedePericia && (
        <label className="ds-campo">
          <span>Ajuda em</span>
          <select value={item.pericia ?? ''} onChange={(e) => e.target.value && muda({ pericia: e.target.value })}>
            <option value="">Escolha</option>
            {catalogo.pericias.map((p) => (
              <option key={p.codigo} value={p.codigo}>
                {p.nome}
              </option>
            ))}
          </select>
        </label>
      )}
      <div className={estilo.controles}>
        {veste && (
          <label className={estilo.emUso}>
            <input type="checkbox" className="ds-marca" checked={item.emUso} aria-label={`${item.nome} em uso`} onChange={(e) => muda({ emUso: e.target.checked })} /> Em uso
          </label>
        )}
        <Passos rotulo={`Quantos: ${item.nome}`} valor={item.quantidade} minimo={1} maximo={99} mudar={(quantidade) => muda({ quantidade })} />
        <button
          type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" aria-label={`Tirar ${item.nome}`}
          onClick={() => void mudar(() => agentes.tirarItem(agente.id, item.id))}
        >
          Tirar
        </button>
      </div>
    </li>
  )
}

const GRUPOS = Object.fromEntries(Object.values(TIPOS_DE_ITEM).map((g) => [g, g]))

function PorNaMochila({ contexto: { agente, catalogo, mudar } }: Props) {
  const [busca, setBusca] = useState('')
  const [aberta, setAberta] = useState<string | null>(null)
  const [livre, setLivre] = useState({ nome: '', espacos: '1', categoria: '0' })
  const entradas: Entrada<ArmaDoAgente | ItemDoAgente>[] = [...catalogo.armas.map(entradaDeArma), ...catalogo.itens.map(entradaDeItem)]
  return (
    <div className={estilo.por}>
      <ListaDeConteudo
        singular="item" entradas={entradas} busca={busca} aoBuscar={setBusca} exemplo="lanterna, pistola" grupos={GRUPOS} nomeDosGrupos="O quê"
        aberta={aberta} aoAbrir={setAberta}
        detalhe={(i) => (
          <>
            {'dano' in i ? <DetalheDaArma arma={i} catalogo={catalogo} /> : <DetalheDoItem item={i} />}
            <div>
              <button type="button" className="ds-botao ds-botao--pequeno" onClick={() => void mudar(() => agentes.porItem(agente.id, { codigo: i.codigo, quantidade: 1 }))}>
                Pôr {i.nome} na mochila
              </button>
            </div>
          </>
        )}
      />
      <form
        className={estilo.livre}
        onSubmit={(e) => {
          e.preventDefault()
          void mudar(() => agentes.porItem(agente.id, {
            nome: livre.nome.trim(), espacos: Number(livre.espacos), categoria: Number(livre.categoria), quantidade: 1,
          })).then((ok) => ok && setLivre({ nome: '', espacos: '1', categoria: '0' }))
        }}
      >
        <label className="ds-campo">
          <span>Outra coisa qualquer</span>
          <input value={livre.nome} maxLength={80} required placeholder="Chave enferrujada" onChange={(e) => setLivre({ ...livre, nome: e.target.value })} />
        </label>
        <label className="ds-campo">
          <span>Espaços</span>
          <input type="number" min={0} max={20} required value={livre.espacos} onChange={(e) => setLivre({ ...livre, espacos: e.target.value })} />
        </label>
        <label className="ds-campo">
          <span>Categoria</span>
          <select value={livre.categoria} onChange={(e) => setLivre({ ...livre, categoria: e.target.value })}>
            {[0, 1, 2, 3, 4].map((c) => (
              <option key={c} value={c}>
                {categoria(c)}
              </option>
            ))}
          </select>
        </label>
        <button type="submit" className="ds-botao ds-botao--contorno">
          Pôr
        </button>
      </form>
    </div>
  )
}
