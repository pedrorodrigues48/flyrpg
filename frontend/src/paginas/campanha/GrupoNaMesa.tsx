import type { MembroDaCampanha } from '../../api/tipos'
import { BarraDePv } from '../../componentes/BarraDePv'
import { FAIXAS } from '../../componentes/faixas'
import { useMesa } from '../../mesa/contextoDaMesa'
import { Link } from '../../sistemas/navegacao'
import { useCampanha } from './contextoDaCampanha'
import { EmblemaDoMembro } from './EmblemaDoMembro'
import estilo from './GrupoNaMesa.module.css'

/** Sem combate, a coluna da esquerda mostra o grupo: quem está com a mesa aberta e como cada um está. */
export function GrupoNaMesa() {
  const { campanha, souMestre } = useCampanha()
  const { presentes } = useMesa()
  const jogadores = campanha.membros.filter((m) => m.papel === 'JOGADOR')

  return (
    <section className={estilo.grupo} aria-labelledby="na-mesa">
      <h2 id="na-mesa" className="ds-titulo">
        Quem está na mesa
      </h2>
      {jogadores.length === 0 ? (
        <p>
          Ainda não entrou nenhum jogador.{' '}
          {souMestre && (
            <>
              O link de convite está em <Link to={`/campanhas/${campanha.id}/ajustes`}>Ajustes</Link>.
            </>
          )}
        </p>
      ) : (
        <ul className={estilo.lista}>
          {jogadores.map((m) => (
            <Linha
              key={m.id}
              membro={m}
              presente={presentes.some((p) => !p.mestre && p.nome === m.nome)}
              ficha={m.personagem && (m.souEu ? `/personagens/${m.personagem.id}` : souMestre ? `/campanhas/${campanha.id}/membros/${m.id}` : null)}
            />
          ))}
        </ul>
      )}
    </section>
  )
}

function Linha({ membro, presente, ficha }: { membro: MembroDaCampanha; presente: boolean; ficha: string | null }) {
  const { campanha } = useCampanha()
  const p = membro.personagem
  const nome = p?.nome ?? membro.nome
  return (
    <li className={estilo.linha}>
      <EmblemaDoMembro campanhaId={campanha.id} sistema={campanha.sistema} membro={membro} className={estilo.emblema} />
      <div className={estilo.quem}>
        {ficha ? <Link to={ficha}>{nome}</Link> : <strong>{nome}</strong>}
        <span className="ds-rotulo">
          {p ? membro.nome : 'Ainda sem personagem'}
          {presente && <span className={estilo.presente}>, na mesa</span>}
        </span>
      </div>
      {p && (
        <span className={estilo.pv}>
          {p.pv.atual !== null ? (
            <>
              <strong>{p.pv.atual}</strong> / {p.pv.maximo}
            </>
          ) : (
            FAIXAS[p.pv.faixa]
          )}
        </span>
      )}
      {p && <BarraDePv faixa={p.pv.faixa} atual={p.pv.atual} maximo={p.pv.maximo} />}
    </li>
  )
}
