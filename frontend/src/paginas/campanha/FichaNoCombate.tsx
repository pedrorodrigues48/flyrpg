import { useState } from 'react'
import { combate as api } from '../../api/fly'
import type { Combatente, HabilidadeRolada, Modo } from '../../api/tipos'
import { FichaDoMonstro } from '../../componentes/conteudo/FichaDoMonstro'
import { Erro } from '../../componentes/Erro'
import { useAcao, useCarregar } from '../../util/usarDados'
import { AplicarDano } from './AplicarDano'
import estilo from './AplicarDano.module.css'

type Props = { campanhaId: number; combatente: Combatente; todos: Combatente[]; recarregar: () => void }

/** A ficha do monstro dentro do combate: o mestre rola a ação e já aplica o dano. */
export function FichaNoCombate({ campanhaId, combatente, todos, recarregar }: Props) {
  const ficha = useCarregar(() => api.monstro(campanhaId, combatente.id), `ficha-do-combatente-${combatente.id}`)
  const acao = useAcao()
  const [modo, setModo] = useState<Modo>('NORMAL')
  const [naVistaDaMesa, setNaVistaDaMesa] = useState(false)
  // O número muda a cada rolagem, para o painel do dano começar do zero
  const [rolada, setRolada] = useState<{ vez: number; resultado: HabilidadeRolada } | null>(null)

  async function rolar(posicao: number) {
    const resultado = await acao.executar(() => api.rolar(campanhaId, combatente.id, posicao, modo, naVistaDaMesa))
    if (resultado) setRolada((antes) => ({ vez: (antes?.vez ?? 0) + 1, resultado }))
  }

  if (ficha.erro) return <Erro erro={ficha.erro} />
  if (!ficha.dados) return <p className="ds-rotulo">Carregando a ficha...</p>
  return (
    <div className={estilo.painel}>
      <div className={estilo.linha}>
        <label className="ds-campo">
          <span>Ataque</span>
          <select value={modo} onChange={(e) => setModo(e.target.value as Modo)}>
            <option value="NORMAL">Normal</option>
            <option value="VANTAGEM">Com vantagem</option>
            <option value="DESVANTAGEM">Com desvantagem</option>
          </select>
        </label>
        <label className={estilo.marcar}>
          <input type="checkbox" checked={naVistaDaMesa} onChange={(e) => setNaVistaDaMesa(e.target.checked)} />
          Mostrar a rolagem para a mesa
        </label>
      </div>
      <Erro erro={acao.erro} />
      {rolada && (
        <AplicarDano
          key={rolada.vez}
          campanhaId={campanhaId}
          combatentes={todos.filter((c) => c.id !== combatente.id)}
          rolada={rolada.resultado}
          depois={recarregar}
          fechar={() => setRolada(null)}
        />
      )}
      <FichaDoMonstro monstro={ficha.dados} aoRolar={(posicao) => void rolar(posicao)} ocupado={acao.ocupado} />
    </div>
  )
}
