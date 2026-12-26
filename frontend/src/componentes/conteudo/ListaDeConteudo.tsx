import { useState, type ReactNode, type Ref } from 'react'
import type { OrigemDoConteudo } from '../../api/tipos'
import { normalizar } from '../../util/monstros'
import { etiquetaDe, FILTROS } from './origem'
import estilo from './ListaDeConteudo.module.css'

/** Uma linha da lista, seja qual for o tipo. */
export type Entrada<T> = {
  chave: string
  nome: string
  origem: OrigemDoConteudo
  fonte: string
  resumo: string
  /** À direita, em destaque: o ND do monstro, o preço do item... */
  destaque?: string
  /** Para o filtro "Tipo", quando a lista tem grupos. */
  grupo?: string
  valor: T
}

type Props<T> = {
  /** "monstro", "item", "magia": aparece em "Criar monstro". */
  singular: string
  entradas: Entrada<T>[]
  busca: string
  aoBuscar: (busca: string) => void
  exemplo?: string
  aberta: string | null
  aoAbrir: (chave: string | null) => void
  /** Se vier, a linha aberta mostra isto embaixo dela. Sem isto, quem usa mostra ao lado. */
  detalhe?: (valor: T) => ReactNode
  /** Recebe o que foi digitado na busca, para já ir para o nome. */
  aoCriar?: (nome: string) => void
  /** Quando a lista mistura dois tipos: o que mais dá para criar nela. */
  tambem?: { singular: string; aoCriar: (nome: string) => void }
  /** Se vier, cada linha ganha uma caixa de marcar: é assim que se escolhe várias de uma vez. */
  marcacao?: { marcada: (chave: string) => boolean; podeMarcar: (valor: T) => boolean; alternar: (valor: T) => void }
  /** Os grupos do filtro "Tipo": código e nome. Só aparecem os que têm alguma coisa. */
  grupos?: Record<string, string>
  nomeDosGrupos?: string
  /** Como o filtro chama o que não é de ninguém. */
  nomeDosProntos?: string
  porVez?: number
  campoDeBusca?: Ref<HTMLInputElement>
}

/** A lista de todo conteúdo do FlyRPG: SRD e próprio juntos, com busca, filtro e "Criar" no mesmo lugar. */
export function ListaDeConteudo<T>({
  singular, entradas, busca, aoBuscar, exemplo, aberta, aoAbrir, detalhe, aoCriar, tambem, marcacao, grupos, nomeDosGrupos = 'Tipo', nomeDosProntos = 'Só do SRD', porVez = 40, campoDeBusca,
}: Props<T>) {
  const [origem, setOrigem] = useState<OrigemDoConteudo | 'TODAS'>('TODAS')
  const [grupo, setGrupo] = useState('')
  const [paginas, setPaginas] = useState(1)

  const digitado = busca.trim()
  const termo = normalizar(digitado)
  const filtros = FILTROS.filter((f) => entradas.some((e) => e.origem === f.origem))
  // Se o último item daquela origem sumiu, o filtro sumiu junto
  const filtro = filtros.length > 1 && filtros.some((f) => f.origem === origem) ? origem : 'TODAS'
  const achadas = entradas.filter(
    (e) => (filtro === 'TODAS' || e.origem === filtro) && (!grupo || e.grupo === grupo) && (!termo || normalizar(`${e.nome} ${e.resumo}`).includes(termo)),
  )
  const visiveis = achadas.slice(0, porVez * paginas)

  return (
    <div className={estilo.conteudo}>
      <div className={estilo.filtros}>
        <label className="ds-campo">
          <span>Buscar</span>
          <input
            ref={campoDeBusca}
            value={busca}
            onChange={(e) => {
              aoBuscar(e.target.value)
              setPaginas(1)
            }}
            placeholder={exemplo}
            autoComplete="off"
            spellCheck={false}
          />
        </label>
        {grupos && (
          <label className="ds-campo">
            <span>{nomeDosGrupos}</span>
            <select
              value={grupo}
              onChange={(e) => {
                setGrupo(e.target.value)
                setPaginas(1)
              }}
            >
              <option value="">Todos</option>
              {Object.entries(grupos)
                .filter(([codigo]) => entradas.some((e) => e.grupo === codigo))
                .map(([codigo, nome]) => (
                  <option key={codigo} value={codigo}>
                    {nome}
                  </option>
                ))}
            </select>
          </label>
        )}
        {filtros.length > 1 && (
          <label className="ds-campo">
            <span>De onde</span>
            <select value={filtro} onChange={(e) => setOrigem(e.target.value as typeof origem)}>
              <option value="TODAS">Tudo</option>
              {filtros.map((f) => (
                <option key={f.origem} value={f.origem}>
                  {f.origem === 'SRD' ? nomeDosProntos : f.nome}
                </option>
              ))}
            </select>
          </label>
        )}
        {aoCriar && (
          <button type="button" className="ds-botao ds-botao--contorno" onClick={() => aoCriar('')}>
            Criar {singular}
          </button>
        )}
        {tambem && (
          <button type="button" className="ds-botao ds-botao--contorno" onClick={() => tambem.aoCriar('')}>
            Criar {tambem.singular}
          </button>
        )}
      </div>

      {achadas.length === 0 ? (
        <div className={estilo.vazia} role="status">
          <p>{digitado ? `Nada com "${digitado}".` : 'Nada por aqui ainda.'}</p>
          {aoCriar && digitado && (
            <button type="button" className="ds-botao" onClick={() => aoCriar(digitado)}>
              Criar "{digitado}"
            </button>
          )}
        </div>
      ) : (
        <ul className={estilo.lista}>
          {visiveis.map((e) => {
            const estaAberta = aberta === e.chave
            return (
              <li key={e.chave} className={marcacao ? estilo.comMarca : undefined}>
                {marcacao && (
                  <label className={estilo.marca}>
                    <input
                      type="checkbox"
                      aria-label={e.nome}
                      checked={marcacao.marcada(e.chave)}
                      disabled={!marcacao.marcada(e.chave) && !marcacao.podeMarcar(e.valor)}
                      onChange={() => marcacao.alternar(e.valor)}
                    />
                  </label>
                )}
                <button
                  type="button"
                  className={estilo.linha}
                  aria-expanded={detalhe ? estaAberta : undefined}
                  aria-current={!detalhe && estaAberta ? true : undefined}
                  onClick={() => aoAbrir(detalhe && estaAberta ? null : e.chave)}
                >
                  <span className={estilo.nome}>{e.nome}</span>
                  <span className="ds-rotulo">
                    {e.resumo}
                    {etiquetaDe(e.origem, e.fonte) && (
                      <>
                        {' '}
                        · <span data-origem={e.origem}>{etiquetaDe(e.origem, e.fonte)}</span>
                      </>
                    )}
                  </span>
                  {e.destaque && <span className={`ds-numero ${estilo.destaque}`}>{e.destaque}</span>}
                </button>
                {detalhe && estaAberta && <div className={estilo.detalhe}>{detalhe(e.valor)}</div>}
              </li>
            )
          })}
        </ul>
      )}
      {achadas.length > visiveis.length && (
        <button type="button" className="ds-botao ds-botao--contorno ds-botao--pequeno" onClick={() => setPaginas((p) => p + 1)}>
          Mostrar mais ({achadas.length - visiveis.length})
        </button>
      )}
    </div>
  )
}
