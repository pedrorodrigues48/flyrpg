import { useState, type FormEvent } from 'react'
import { tesouros } from '../../api/fly'
import type { MembroDaCampanha } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { useAcao } from '../../util/usarDados'
import folha from './Campanha.module.css'
import estilo from './Tesouros.module.css'

type Props = { campanhaId: number; jogadores: MembroDaCampanha[]; aoRecompensar: () => void }

/** XP e inspiração para o grupo. Todos vêm marcados: o normal é a mesa inteira ganhar junto. */
export function Recompensar({ campanhaId, jogadores, aoRecompensar }: Props) {
  const acao = useAcao()
  const [fora, setFora] = useState<number[]>([])
  const [xp, setXp] = useState(0)
  const [inspiracao, setInspiracao] = useState(false)
  const [descricao, setDescricao] = useState('')
  const [recados, setRecados] = useState<string[]>([])
  const membros = jogadores.map((m) => m.id).filter((id) => !fora.includes(id))

  async function dar(evento: FormEvent) {
    evento.preventDefault()
    setRecados([])
    const feito = await acao.executar(() => tesouros.recompensar(campanhaId, { membros, xp, inspiracao, descricao }))
    if (!feito) return
    setRecados([...feito.entregas.map((e) => `${e.personagem}: ${e.entregue}`), ...feito.avisos])
    setXp(0)
    setInspiracao(false)
    setDescricao('')
    aoRecompensar()
  }

  return (
    <form className={`ds-folha ${folha.folha}`} onSubmit={(e) => void dar(e)} aria-labelledby="recompensar">
      <h2 id="recompensar" className="ds-titulo">
        Recompensar o grupo
      </h2>
      <fieldset className={estilo.grupo}>
        <legend className="ds-rotulo">Quem ganha</legend>
        {jogadores.length === 0 ? (
          <p>Nenhum jogador escolheu personagem ainda.</p>
        ) : (
          jogadores.map((m) => (
            <label key={m.id} className={estilo.marcar}>
              <input
                type="checkbox"
                checked={!fora.includes(m.id)}
                onChange={() => setFora((atual) => (atual.includes(m.id) ? atual.filter((id) => id !== m.id) : [...atual, m.id]))}
              />
              <span>
                {m.personagem!.nome} <span className="ds-rotulo">({m.nome})</span>
              </span>
            </label>
          ))
        )}
      </fieldset>
      <label className="ds-campo">
        <span>XP para cada um</span>
        <input type="number" min={0} max={355000} value={xp || ''} placeholder="0" onChange={(e) => setXp(Math.max(0, Number(e.target.value) || 0))} />
      </label>
      <label className={estilo.marcar}>
        <input type="checkbox" checked={inspiracao} onChange={(e) => setInspiracao(e.target.checked)} />
        Inspiração
      </label>
      <label className="ds-campo">
        <span>Pelo quê</span>
        <input value={descricao} maxLength={120} onChange={(e) => setDescricao(e.target.value)} placeholder="Salvaram a vila" />
      </label>
      <Erro erro={acao.erro} />
      <button className="ds-botao" disabled={acao.ocupado || membros.length === 0 || (xp === 0 && !inspiracao)}>
        Recompensar
      </button>
      <div role="status">
        {recados.map((r) => (
          <p key={r}>{r}</p>
        ))}
      </div>
    </form>
  )
}
