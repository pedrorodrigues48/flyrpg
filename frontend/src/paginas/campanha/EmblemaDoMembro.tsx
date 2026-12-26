import { campanhas } from '../../api/fly'
import type { MembroDaCampanha, Sistema } from '../../api/tipos'
import { Emblema } from '../../componentes/Emblema'
import { useImagem } from '../../util/usarImagem'

type Props = { campanhaId: number; sistema: Sistema; membro: MembroDaCampanha; className?: string }

/** O retrato ou o emblema do personagem de alguém da mesa. Quem ainda não escolheu personagem não tem. */
export function EmblemaDoMembro({ campanhaId, sistema, membro, className }: Props) {
  const personagem = membro.personagem
  const retrato = useImagem(
    () => campanhas.retratoNaMesa(campanhaId, membro.id),
    personagem?.temRetrato ? `mesa-${membro.id}-${personagem.id}` : null,
  )
  if (!personagem) return null
  return (
    <span className={className}>
      <Emblema sistema={sistema} id={personagem.id} papel={personagem.codigoDaClasse} nome={personagem.nome} retrato={retrato} />
    </span>
  )
}
