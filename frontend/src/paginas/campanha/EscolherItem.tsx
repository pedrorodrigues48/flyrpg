import { useState } from 'react'
import type { Conteudo, DadosDeItem } from '../../api/tipos'
import { EscolherBase } from '../../componentes/conteudo/EscolherBase'
import { ehFamilia } from '../../componentes/conteudo/itens'
import { normalizar } from '../../util/monstros'
import estilo from './Tesouros.module.css'

type Props = { catalogo: Conteudo<DadosDeItem>[]; aoEscolher: (codigo: string, nome: string, item: Conteudo<DadosDeItem>) => void }

/** Busca um item do catálogo. O item mágico que pede uma arma ou armadura só sai daqui com ela escolhida. */
export function EscolherItem({ catalogo, aoEscolher }: Props) {
  const [busca, setBusca] = useState('')
  const [semBase, setSemBase] = useState<Conteudo<DadosDeItem> | null>(null)
  const [base, setBase] = useState('')

  const termo = normalizar(busca.trim())
  const candidatos = catalogo.filter((i) => termo && !ehFamilia(i.dados) && normalizar(i.nome).includes(termo)).slice(0, 6)
  const nomes = new Map(catalogo.map((i) => [i.codigo, i.nome]))

  function pronto(codigo: string, nome: string, item: Conteudo<DadosDeItem>) {
    setBusca('')
    setSemBase(null)
    aoEscolher(codigo, nome, item)
  }

  function escolher(item: Conteudo<DadosDeItem>) {
    const bases = item.dados.magico?.bases ?? []
    if (bases.length === 0) return pronto(item.codigo, item.nome, item)
    setSemBase(item)
    setBase(bases[0]!)
    setBusca('')
  }

  return (
    <>
      <label className="ds-campo">
        <span>Buscar item do catálogo</span>
        <input value={busca} onChange={(e) => setBusca(e.target.value)} placeholder="corda, tocha, espada..." autoComplete="off" />
      </label>
      {candidatos.length > 0 && (
        <ul className={estilo.candidatos} aria-label="Itens encontrados">
          {candidatos.map((i) => (
            <li key={i.codigo}>
              <button type="button" onClick={() => escolher(i)}>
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
            onClick={() => pronto(`${semBase.codigo}:${base}`, `${semBase.nome} (${nomes.get(base)?.toLowerCase()})`, semBase)}
          >
            Pôr na lista
          </button>
        </div>
      )}
    </>
  )
}
