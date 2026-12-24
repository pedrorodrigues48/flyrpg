import { conteudos } from '../../api/fly'
import type { CampanhaDoConteudo } from '../../api/tipos'
import { useAcao, useCarregar } from '../../util/usarDados'
import { Carregando } from '../Carregando'
import { Erro } from '../Erro'
import estilo from './LiberarParaCampanha.module.css'

function situacaoEscrita(c: CampanhaDoConteudo) {
  if (c.situacao === 'APROVADO') return 'Liberado para a mesa'
  if (c.situacao === 'PENDENTE') return 'Esperando o mestre aprovar'
  return c.souMestre ? 'Você mestra: libera na hora' : 'O mestre precisa aprovar'
}

function acaoDe(c: CampanhaDoConteudo) {
  if (c.situacao === 'APROVADO') return 'Tirar'
  if (c.situacao === 'PENDENTE') return 'Desistir'
  return c.souMestre ? 'Liberar' : 'Pedir'
}

/** As minhas campanhas, com um botão em cada uma. */
export function LiberarParaCampanha({ id, nome }: { id: number; nome: string }) {
  const lista = useCarregar(() => conteudos.campanhas(id), `campanhas-do-conteudo-${id}`)
  const acao = useAcao()

  async function trocar(c: CampanhaDoConteudo) {
    const nova = await acao.executar(() =>
      c.situacao === null ? conteudos.liberar(id, c.campanhaId) : conteudos.retirar(id, c.campanhaId),
    )
    if (nova) lista.trocar(nova)
  }

  return (
    <section className={estilo.larguraToda} aria-label={`Liberar ${nome} para uma campanha`}>
      <Erro erro={lista.erro ?? acao.erro} />
      {!lista.dados && !lista.erro && <Carregando />}
      {lista.dados?.length === 0 && <p>Você ainda não está em nenhuma campanha. Crie uma ou entre por um convite.</p>}
      {!!lista.dados?.length && (
        <ul className={estilo.campanhas}>
          {lista.dados.map((c) => (
            <li key={c.campanhaId}>
              <span className={estilo.campanha}>
                <strong>{c.campanha}</strong>
                <span className="ds-rotulo">{situacaoEscrita(c)}</span>
              </span>
              <button
                type="button"
                className="ds-botao ds-botao--contorno ds-botao--pequeno"
                aria-label={`${acaoDe(c)}: ${c.campanha}`}
                disabled={acao.ocupado}
                onClick={() => void trocar(c)}
              >
                {acaoDe(c)}
              </button>
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}
