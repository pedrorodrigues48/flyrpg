import { campanhas } from '../../api/fly'
import { Erro } from '../../componentes/Erro'
import { Link } from '../../sistemas/navegacao'
import { PALAVRAS } from '../../sistemas/palavras'
import { useAcao } from '../../util/usarDados'
import { DarNex } from '../op/mesa/DarNex'
import { AgendaDaMesa } from './AgendaDaMesa'
import estilo from './Campanha.module.css'
import { CartaoNaMesa } from './CartaoNaMesa'
import { useCampanha } from './contextoDaCampanha'
import { EscolhaDePersonagem } from './EscolhaDePersonagem'

/** Quem joga, com que personagem e quando pode. */
export function Grupo() {
  const { campanha, souMestre, trocar, recarregar } = useCampanha()
  const acao = useAcao()
  const palavras = PALAVRAS[campanha.sistema]
  const eu = campanha.membros.find((m) => m.souEu)
  const mestre = campanha.membros.find((m) => m.papel === 'MESTRE')
  const jogadores = campanha.membros.filter((m) => m.papel === 'JOGADOR')

  async function escolher(personagemId: number | null) {
    const nova = await acao.executar(() => campanhas.escolherPersonagem(campanha.id, personagemId))
    if (nova) trocar(nova)
  }

  async function tirar(membroId: number, nome: string) {
    if (!window.confirm(`Tirar ${nome} da campanha?`)) return
    const feito = await acao.executar(async () => {
      await campanhas.remover(campanha.id, membroId)
      return true
    })
    if (feito) recarregar()
  }

  return (
    <>
      <Erro erro={acao.erro} />
      <section className={`ds-folha ${estilo.folha}`} aria-labelledby="grupo">
        <h2 id="grupo" className="ds-titulo">
          {palavras.personagens} do grupo
        </h2>
        <p className="ds-rotulo">
          Mestre: {mestre?.nome}
          {souMestre && ' (você)'}
        </p>
        {jogadores.length === 0 ? (
          <p>
            Ainda não entrou nenhum jogador.{' '}
            {souMestre && (
              <>
                Mande o <Link to={`/campanhas/${campanha.id}/ajustes`}>link de convite</Link> para o grupo.
              </>
            )}
          </p>
        ) : (
          <ul className={estilo.cartoes}>
            {jogadores.map((m) => (
              <CartaoNaMesa key={m.id} campanhaId={campanha.id} sistema={campanha.sistema} membro={m}>
                {m.souEu && m.personagem && (
                  <Link to={`/personagens/${m.personagem.id}`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
                    Abrir ficha
                  </Link>
                )}
                {souMestre && m.personagem && (
                  <Link to={`/campanhas/${campanha.id}/membros/${m.id}`} className="ds-botao ds-botao--contorno ds-botao--pequeno">
                    Ver ficha
                  </Link>
                )}
                {souMestre && (
                  <button type="button" className="ds-botao ds-botao--perigo ds-botao--pequeno" onClick={() => void tirar(m.id, m.nome)}>
                    Remover
                  </button>
                )}
              </CartaoNaMesa>
            ))}
          </ul>
        )}
      </section>

      {!souMestre && eu && (
        <section className={`ds-folha ${estilo.folha}`} aria-labelledby="meu-personagem">
          <h2 id="meu-personagem" className="ds-titulo">
            Seu {palavras.personagem.toLowerCase()} nesta mesa
          </h2>
          <EscolhaDePersonagem sistema={campanha.sistema} escolhido={eu.personagem?.id ?? null} escolher={(novo) => void escolher(novo)} ocupado={acao.ocupado} />
        </section>
      )}

      {souMestre && campanha.sistema === 'OP' && <DarNex campanhaId={campanha.id} jogadores={jogadores.filter((m) => m.personagem)} aoDar={recarregar} />}

      <AgendaDaMesa campanhaId={campanha.id} />
    </>
  )
}
