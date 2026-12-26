import type { QualquerConteudo, TipoDoOp } from '../../../api/tipos'
import { DetalheDaAmeaca } from '../DetalheDaAmeaca'
import { DetalheDaArma, DetalheDaOrigem, DetalheDaTrilha, DetalheDoItem, DetalheDoPoder, DetalheDoRitual } from '../Detalhes'
import { useCatalogoDoOp } from '../usarCatalogo'

/** O que alguém criou no OP, inteiro, para o mestre ler antes de decidir. */
export function ConteudoDoOpEmDetalhe({ conteudo: c }: { conteudo: Extract<QualquerConteudo, { tipo: TipoDoOp }> }) {
  const catalogo = useCatalogoDoOp().dados
  if (!catalogo) return null
  switch (c.tipo) {
    case 'ORIGEM':
      return <DetalheDaOrigem origem={c.dados} catalogo={catalogo} />
    case 'PODER':
      return <DetalheDoPoder poder={c.dados} />
    case 'TRILHA':
      return <DetalheDaTrilha trilha={c.dados} />
    case 'RITUAL':
      return <DetalheDoRitual ritual={c.dados} />
    case 'ARMA':
      return <DetalheDaArma arma={c.dados} catalogo={catalogo} />
    case 'EQUIPAMENTO':
      return <DetalheDoItem item={c.dados} />
    case 'AMEACA':
      return <DetalheDaAmeaca ameaca={c.dados} catalogo={catalogo} />
  }
}
