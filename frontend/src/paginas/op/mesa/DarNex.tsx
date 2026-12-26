import { useState, type FormEvent } from 'react'
import { mesaDoOp } from '../../../api/mesaDoOp'
import type { MembroDaCampanha } from '../../../api/tipos'
import { Erro } from '../../../componentes/Erro'
import { Passos } from '../../../sistemas/op/Passos'
import { sinal } from '../../../util/formato'
import { useAcao } from '../../../util/usarDados'
import folha from '../../campanha/Campanha.module.css'
import estilo from '../../campanha/Tesouros.module.css'
import proprio from './DarNex.module.css'

type Props = { campanhaId: number; jogadores: MembroDaCampanha[]; aoDar: () => void }

/** NEX e prestígio para o grupo. Todos vêm marcados: o normal é a mesa inteira subir junto. */
export function DarNex({ campanhaId, jogadores, aoDar }: Props) {
  const acao = useAcao()
  const [fora, setFora] = useState<number[]>([])
  const [passos, setPassos] = useState(1)
  const [prestigio, setPrestigio] = useState(0)
  const [recados, setRecados] = useState<string[]>([])
  const membros = jogadores.map((m) => m.id).filter((id) => !fora.includes(id))

  async function dar(evento: FormEvent) {
    evento.preventDefault()
    setRecados([])
    const escudo = await acao.executar(() => mesaDoOp.recompensar(campanhaId, { membros, passos, prestigio }))
    if (!escudo) return
    setRecados(
      escudo
        .filter((l) => membros.includes(l.membroId))
        .map((l) => `${l.nome}: ${[l.nexLiberadoAte && `pode subir até ${l.nexLiberadoAte}% na ficha`, `prestígio ${l.prestigio}, ${l.patente.toLowerCase()}`].filter(Boolean).join('; ')}`),
    )
    setPassos(0)
    setPrestigio(0)
    aoDar()
  }

  return (
    <form className={`ds-folha ${folha.folha}`} onSubmit={(e) => void dar(e)} aria-labelledby="dar-nex">
      <h2 id="dar-nex" className="ds-titulo">
        Dar NEX ao grupo
      </h2>
      <p>De 5% para 10% é um passo. Cada pessoa escolhe na própria ficha o que ganha.</p>
      <fieldset className={estilo.grupo}>
        <legend className="ds-rotulo">Quem ganha</legend>
        {jogadores.length === 0 ? (
          <p>Nenhum jogador escolheu agente ainda.</p>
        ) : (
          jogadores.map((m) => (
            <label key={m.id} className={estilo.marcar}>
              <input
                type="checkbox" checked={!fora.includes(m.id)}
                onChange={() => setFora((atual) => (atual.includes(m.id) ? atual.filter((id) => id !== m.id) : [...atual, m.id]))}
              />
              <span>
                {m.personagem!.nome} <span className="ds-rotulo">(NEX {m.personagem!.nivel}%, {m.nome})</span>
              </span>
            </label>
          ))
        )}
      </fieldset>
      <div className={proprio.quanto}>
        <Passos rotulo="Passos de NEX" valor={passos} minimo={0} maximo={19} mudar={setPassos} />
        <Passos rotulo="Prestígio" valor={prestigio} minimo={-999} maximo={999} mudar={setPrestigio} mostrar={prestigio === 0 ? '0' : sinal(prestigio)} />
      </div>
      <Erro erro={acao.erro} />
      <button className={`ds-botao ${proprio.dar}`} disabled={acao.ocupado || membros.length === 0 || (passos === 0 && prestigio === 0)}>
        Dar ao grupo
      </button>
      <div role="status">
        {recados.map((r) => (
          <p key={r}>{r}</p>
        ))}
      </div>
    </form>
  )
}
