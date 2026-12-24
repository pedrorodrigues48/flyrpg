import { useState, type FormEvent } from 'react'
import { tesouros } from '../../api/fly'
import type { Raridade, TesouroSorteado } from '../../api/tipos'
import { RARIDADES } from '../../componentes/conteudo/itens'
import { Erro } from '../../componentes/Erro'
import { useAcao } from '../../util/usarDados'
import folha from './Campanha.module.css'
import estilo from './Tesouros.module.css'

const RARIDADES_DO_SORTEIO: Raridade[] = ['COMUM', 'INCOMUM', 'RARO', 'MUITO_RARO', 'LENDARIO']

type Props = { campanhaId: number; aoSortear: (tesouro: TesouroSorteado) => void }

/** Preenche a entrega com um tesouro sorteado. O mestre confere, muda o que quiser e só então entrega. */
export function SortearTesouro({ campanhaId, aoSortear }: Props) {
  const acao = useAcao()
  const [valor, setValor] = useState('100')
  const [objetos, setObjetos] = useState(true)
  const [magicos, setMagicos] = useState('0')
  const [raridade, setRaridade] = useState<Raridade>('INCOMUM')

  async function sortear(evento: FormEvent) {
    evento.preventDefault()
    const sorteado = await acao.executar(() =>
      tesouros.sortear(campanhaId, { valorEmPo: Number(valor) || 0, objetos, magicos: Number(magicos) || 0, raridades: [raridade] }),
    )
    if (sorteado) aoSortear(sorteado)
  }

  return (
    <form className={`ds-folha ${folha.folha}`} onSubmit={(e) => void sortear(e)} aria-labelledby="sortear">
      <h2 id="sortear" className="ds-titulo">
        Sortear um tesouro
      </h2>
      <div className={estilo.moedas}>
        <label className="ds-campo">
          <span>Valor em ouro</span>
          <input type="number" min={0} max={100000} value={valor} onChange={(e) => setValor(e.target.value)} />
        </label>
        <label className="ds-campo">
          <span>Itens mágicos</span>
          <input type="number" min={0} max={5} value={magicos} onChange={(e) => setMagicos(e.target.value)} />
        </label>
        {Number(magicos) > 0 && (
          <label className="ds-campo">
            <span>Raridade</span>
            <select value={raridade} onChange={(e) => setRaridade(e.target.value as Raridade)}>
              {RARIDADES_DO_SORTEIO.map((r) => (
                <option key={r} value={r}>
                  {RARIDADES[r]}
                </option>
              ))}
            </select>
          </label>
        )}
      </div>
      <label className={estilo.marcar}>
        <input type="checkbox" checked={objetos} onChange={(e) => setObjetos(e.target.checked)} />
        Trocar parte das moedas por objetos
      </label>
      <Erro erro={acao.erro} />
      <button className="ds-botao ds-botao--contorno" disabled={acao.ocupado}>
        Sortear
      </button>
    </form>
  )
}
