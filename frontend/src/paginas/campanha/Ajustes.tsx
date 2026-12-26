import { useState } from 'react'
import { campanhas } from '../../api/fly'
import type { Campanha } from '../../api/tipos'
import { Erro } from '../../componentes/Erro'
import { useNavigate } from '../../sistemas/navegacao'
import { useAcao } from '../../util/usarDados'
import estilo from './Campanha.module.css'
import { useCampanha } from './contextoDaCampanha'

/** Sobre a campanha, o convite e a porta de saída. */
export function Ajustes() {
  const { campanha, souMestre, trocar } = useCampanha()
  const navegar = useNavigate()
  const acao = useAcao()
  const eu = campanha.membros.find((m) => m.souEu)
  const mestre = campanha.membros.find((m) => m.papel === 'MESTRE')

  async function sairDaqui(pergunta: string, chamada: () => Promise<unknown>) {
    if (!window.confirm(pergunta)) return
    const feito = await acao.executar(async () => {
      await chamada()
      return true
    })
    if (feito) navegar('/campanhas')
  }

  return (
    <>
      <Erro erro={acao.erro} />
      <section className={`ds-folha ${estilo.folha}`} aria-labelledby="sobre">
        <h2 id="sobre" className="ds-titulo">
          Sobre a campanha
        </h2>
        {campanha.descricao && <p className={estilo.texto}>{campanha.descricao}</p>}
        <p>{souMestre ? 'Você é o mestre desta campanha.' : `Quem mestra é ${mestre?.nome}.`}</p>
        <div className={estilo.acoes}>
          {souMestre ? (
            <button
              type="button"
              className="ds-botao ds-botao--perigo"
              disabled={acao.ocupado}
              onClick={() =>
                void sairDaqui(`Apagar a campanha "${campanha.nome}"? Sessões, wiki e encontros vão junto.`, () => campanhas.apagar(campanha.id))
              }
            >
              Apagar campanha
            </button>
          ) : (
            eu && (
              <button
                type="button"
                className="ds-botao ds-botao--perigo"
                disabled={acao.ocupado}
                onClick={() => void sairDaqui(`Sair da campanha "${campanha.nome}"?`, () => campanhas.remover(campanha.id, eu.id))}
              >
                Sair da campanha
              </button>
            )
          )}
        </div>
      </section>

      {souMestre && campanha.codigoDeConvite && (
        <Convidar codigo={campanha.codigoDeConvite} campanhaId={campanha.id} trocar={trocar} />
      )}
    </>
  )
}

/** O link que o mestre manda no grupo. */
function Convidar({ codigo, campanhaId, trocar }: { codigo: string; campanhaId: number; trocar: (c: Campanha) => void }) {
  const acao = useAcao()
  const [copiado, setCopiado] = useState(false)
  const link = `${window.location.origin}/convite/${codigo}`

  async function copiar() {
    const feito = await acao.executar(async () => {
      await navigator.clipboard.writeText(link)
      return true
    })
    if (feito) setCopiado(true)
  }

  async function gerarOutro() {
    if (!window.confirm('Gerar outro código? O link antigo para de funcionar.')) return
    const nova = await acao.executar(() => campanhas.novoCodigo(campanhaId))
    if (nova) {
      setCopiado(false)
      trocar(nova)
    }
  }

  return (
    <section className={`ds-folha ${estilo.folha}`} aria-labelledby="convidar">
      <h2 id="convidar" className="ds-titulo">
        Convidar jogadores
      </h2>
      <label className="ds-campo">
        <span>Link de convite (código {codigo})</span>
        <input value={link} readOnly onFocus={(e) => e.target.select()} />
      </label>
      <Erro erro={acao.erro} />
      <div className={estilo.acoes}>
        <button type="button" className="ds-botao" onClick={() => void copiar()}>
          {copiado ? 'Link copiado' : 'Copiar link'}
        </button>
        <button type="button" className="ds-botao ds-botao--contorno" onClick={() => void gerarOutro()}>
          Gerar outro código
        </button>
      </div>
    </section>
  )
}
