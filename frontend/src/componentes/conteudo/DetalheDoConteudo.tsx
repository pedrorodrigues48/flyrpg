import type { QualquerConteudo } from '../../api/tipos'
import { ConteudoDoOpEmDetalhe } from '../../paginas/op/conteudo/ConteudoDoOpEmDetalhe'
import { DetalheDaMagia } from './DetalheDaMagia'
import { DetalheDaRaca, DetalheDoAntecedente } from './DetalheDaOrigem'
import { DetalheDaSubclasse } from './DetalheDaSubclasse'
import { DetalheDoItem } from './DetalheDoItem'
import { DetalheDoTalento } from './DetalheDoTalento'
import { FichaDoMonstro } from './FichaDoMonstro'
import { entradaDeItem } from './itens'

const SEM_NOMES = new Map<string, string>()

/** O texto inteiro de um conteúdo de qualquer tipo, para ler antes de decidir. */
export function DetalheDoConteudo({ conteudo: c }: { conteudo: QualquerConteudo }) {
  switch (c.tipo) {
    case 'ITEM':
      return (
        <>
          <p className="ds-rotulo">{entradaDeItem(c, 'KG').resumo}</p>
          <DetalheDoItem item={c.dados} efeitos={c.efeitos} nomes={SEM_NOMES} />
        </>
      )
    case 'MAGIA':
      return <DetalheDaMagia magia={c.dados} classes={c.dados.classes} />
    case 'MONSTRO':
      return <FichaDoMonstro monstro={c.dados} />
    case 'SUBCLASSE':
      return <DetalheDaSubclasse subclasse={c.dados} />
    case 'RACA':
      return <DetalheDaRaca raca={c} />
    case 'ANTECEDENTE':
      return <DetalheDoAntecedente antecedente={c} />
    case 'TALENTO':
      return <DetalheDoTalento talento={c} />
    default:
      return <ConteudoDoOpEmDetalhe conteudo={c} />
  }
}
