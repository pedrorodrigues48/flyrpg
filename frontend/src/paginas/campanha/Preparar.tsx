import { campanhas } from '../../api/fly'
import type { Sistema } from '../../api/tipos'
import { useAoVivo } from '../../mesa/contextoDaMesa'
import { Navigate } from '../../sistemas/navegacao'
import { useCarregar } from '../../util/usarDados'
import { avisosDoConteudo } from './avisosDoConteudo'
import { useCampanha } from './contextoDaCampanha'
import { HandoutsDaMesa } from './HandoutsDaMesa'
import { Partes } from './Partes'

/** O que o mestre arruma antes da sessão. O jogador que abrir o endereço volta para a mesa. */
export function Preparar() {
  const { campanha, souMestre } = useCampanha()
  if (!souMestre) return <Navigate to={`/campanhas/${campanha.id}`} replace />
  return <ParaOMestre campanhaId={campanha.id} sistema={campanha.sistema} />
}

function ParaOMestre({ campanhaId, sistema }: { campanhaId: number; sistema: Sistema }) {
  const conteudos = useCarregar(() => campanhas.conteudos(campanhaId), `conteudo-da-campanha-${campanhaId}`)
  useAoVivo(['conteudo', 'reconectou'], conteudos.recarregar)
  const { texto } = avisosDoConteudo(conteudos.dados)
  return (
    <>
      <Partes
        campanhaId={campanhaId}
        partes={[
          { caminho: 'encontros', nome: 'Encontros', oQueE: 'Junte monstros e veja a dificuldade para o grupo.' },
          { caminho: 'bestiario', nome: 'Bestiário', oQueE: 'Os monstros do SRD e os que você criar.' },
          {
            caminho: 'conteudo',
            nome: `Conteúdo${texto && ` (${texto})`}`,
            oQueE: 'O que os jogadores criaram e pedem para usar aqui.',
          },
        ]}
      />
      <HandoutsDaMesa campanhaId={campanhaId} sistema={sistema} souMestre />
    </>
  )
}
