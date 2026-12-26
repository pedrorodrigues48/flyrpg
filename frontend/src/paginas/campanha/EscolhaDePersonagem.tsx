import { personagens } from '../../api/fly'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { Link } from '../../sistemas/navegacao'
import { classesENivel } from '../../util/formato'
import { useCarregar } from '../../util/usarDados'

type Props = { escolhido: number | null; escolher: (personagemId: number | null) => void; ocupado?: boolean }

/** Com qual dos meus personagens eu jogo. Usado no convite e na página da campanha. */
export function EscolhaDePersonagem({ escolhido, escolher, ocupado }: Props) {
  const meus = useCarregar(personagens.listar, 'personagens-da-mesa')

  if (!meus.dados) return meus.erro ? <Erro erro={meus.erro} /> : <Carregando />
  if (meus.dados.length === 0) {
    return (
      <p>
        Você ainda não tem personagens. <Link to="/personagens/novo">Crie o primeiro</Link> e volte aqui.
      </p>
    )
  }
  return (
    <label className="ds-campo">
      <span>Personagem</span>
      <select value={escolhido ?? ''} disabled={ocupado} onChange={(e) => escolher(Number(e.target.value) || null)}>
        <option value="">Escolher depois</option>
        {meus.dados.map((p) => (
          <option key={p.id} value={p.id}>
            {p.nome} ({classesENivel(p)})
          </option>
        ))}
      </select>
    </label>
  )
}
