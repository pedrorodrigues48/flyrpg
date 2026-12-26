import { useState } from 'react'
import { useCampanha } from './contextoDaCampanha'
import { EscudoDoOp } from '../op/mesa/EscudoDoOp'
import { DadosDaMesa } from './DadosDaMesa'
import { EscudoDoMestre } from './EscudoDoMestre'
import { GrupoNaMesa } from './GrupoNaMesa'
import { MapaDaMesa } from './MapaDaMesa'
import estilo from './Mesa.module.css'
import { RastreadorDeIniciativa } from './RastreadorDeIniciativa'

type Painel = 'ordem' | 'mapa' | 'dados'

/** A sessão inteira numa tela: a ordem do combate, o mapa e os dados com a conversa. No celular, um painel por vez. */
export function Mesa() {
  const { campanha, souMestre } = useCampanha()
  const [painel, setPainel] = useState<Painel>('mapa')
  const [chamando, setChamando] = useState(false)
  const [escudo, setEscudo] = useState(false)
  const nomes: Record<Painel, string> = { ordem: 'Iniciativa', mapa: 'Mapa', dados: 'Dados e conversa' }

  return (
    <div className={estilo.mesa} data-painel={painel}>
      <div className={estilo.troca} role="group" aria-label="Qual painel mostrar">
        {(Object.keys(nomes) as Painel[]).map((p) => (
          <button key={p} type="button" aria-pressed={p === painel} onClick={() => setPainel(p)}>
            {nomes[p]}
            {p === 'ordem' && chamando && <span className={estilo.chamando}> (é com você)</span>}
          </button>
        ))}
      </div>

      <div className={`ds-folha ${estilo.ordem}`}>
        <RastreadorDeIniciativa
          campanhaId={campanha.id}
          sistema={campanha.sistema}
          souMestre={souMestre}
          semCombate={<GrupoNaMesa />}
          aoChamar={setChamando}
        />
      </div>

      <div className={estilo.meio}>
        {souMestre && escudo && (campanha.sistema === 'OP' ? <EscudoDoOp campanhaId={campanha.id} /> : <EscudoDoMestre campanhaId={campanha.id} />)}
        <MapaDaMesa
          campanhaId={campanha.id}
          souMestre={souMestre}
          membros={campanha.membros}
          sistema={campanha.sistema}
          extra={
            souMestre && (
              <button
                type="button"
                className="ds-botao ds-botao--contorno ds-botao--pequeno"
                aria-expanded={escudo}
                onClick={() => setEscudo((e) => !e)}
              >
                {escudo ? 'Fechar o escudo' : 'Escudo do Mestre'}
              </button>
            )
          }
        />
      </div>

      <DadosDaMesa campanhaId={campanha.id} sistema={campanha.sistema} souMestre={souMestre} className={estilo.dados} aberto={painel === 'dados'} />
    </div>
  )
}
