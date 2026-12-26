import type { Inicio } from '../api/tipos'
import { Link } from '../sistemas/navegacao'
import { quandoVai } from '../util/quando'
import { TrilhaCurta } from './campanha/TrilhaCurta'
import estilo from './ContinuarJogando.module.css'

/** A campanha da sessão mais próxima, no topo da primeira tela. */
export function ContinuarJogando({ mesa }: { mesa: NonNullable<Inicio['continuar']> }) {
  const papel = mesa.meuPapel === 'MESTRE' ? 'você mestra' : mesa.personagem ? `com ${mesa.personagem}` : 'sem personagem ainda'
  return (
    <section className={`ds-folha ${estilo.faixa}`} aria-labelledby="continuar">
      <div className={estilo.texto}>
        <p>Continuar jogando</p>
        <h2 id="continuar" className="ds-titulo">
          {mesa.nome}
        </h2>
        <p>
          {mesa.proxima ? `${mesa.proxima.titulo}: ${quandoVai(new Date(mesa.proxima.agendadaPara))}` : 'Nenhuma sessão marcada'}, {papel}
        </p>
      </div>
      <TrilhaCurta campanhaId={mesa.campanhaId} />
      <Link to={`/campanhas/${mesa.campanhaId}`} className="ds-botao">
        Abrir a mesa
      </Link>
    </section>
  )
}
