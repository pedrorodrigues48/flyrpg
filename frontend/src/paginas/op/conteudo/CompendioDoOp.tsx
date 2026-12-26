import { CompendioNoMenu, type PropsDaLista } from '../../../componentes/CompendioNoMenu'
import { Carregando } from '../../../componentes/Carregando'
import { ImportarEExportar } from '../../../componentes/conteudo/ImportarEExportar'
import { Erro } from '../../../componentes/Erro'
import type { CatalogoDoOp } from '../../../api/op'
import type { TipoDoOp } from '../../../api/tipos'
import { useNomeDoSistema } from '../../../sistemas/nomes'
import { DetalheDaAmeaca } from '../DetalheDaAmeaca'
import { DetalheDaArma, DetalheDaOrigem, DetalheDaTrilha, DetalheDoItem, DetalheDoPoder, DetalheDoRitual } from '../Detalhes'
import { entradaDeAmeaca, entradaDeArma, entradaDeItem, entradaDeOrigem, entradaDePoder, entradaDeRitual, entradaDeTrilha } from '../entradas'
import { ELEMENTOS, TIPOS_DE_ITEM } from '../nomes'
import { catalogoMudou, useCatalogoDoOp } from '../usarCatalogo'
import { NOMES_DO_OP } from './camposDoOp'
import { ListaDoOp } from './ListaDoOp'

const EM_ORDEM: TipoDoOp[] = ['RITUAL', 'PODER', 'ORIGEM', 'TRILHA', 'ARMA', 'EQUIPAMENTO', 'AMEACA']
const ABAS = EM_ORDEM.map((tipo) => ({ aba: tipo, nome: NOMES_DO_OP[tipo].plural }))
const GRUPOS_DE_ITEM = Object.fromEntries(Object.values(TIPOS_DE_ITEM).filter((g) => g !== TIPOS_DE_ITEM.ARMA).map((g) => [g, g]))

/** O catálogo do OP a um clique de qualquer tela. É também onde o mestre cria as ameaças dele. */
export function CompendioDoOp({ classeDoIcone }: { classeDoIcone?: string }) {
  return <CompendioNoMenu abas={ABAS} classeDoIcone={classeDoIcone} Lista={DaAba} />
}

function DaAba({ aba: tipo, ...comum }: PropsDaLista & { aba: TipoDoOp }) {
  const { dados: catalogo, erro } = useCatalogoDoOp()
  if (!catalogo) return erro ? <Erro erro={erro} /> : <Carregando />
  return (
    <>
      <Lista tipo={tipo} catalogo={catalogo} {...comum} />
      <ImportarEExportar tipo={tipo} singular={NOMES_DO_OP[tipo].singular} aoImportar={catalogoMudou} />
    </>
  )
}

function Lista({ tipo, catalogo, ...comum }: PropsDaLista & { tipo: TipoDoOp; catalogo: CatalogoDoOp }) {
  const nomeDoSistema = useNomeDoSistema('OP')
  switch (tipo) {
    case 'RITUAL':
      return (
        <ListaDoOp
          {...comum} tipos={[tipo]} catalogo={catalogo} itens={catalogo.rituais} entrada={entradaDeRitual} grupos={ELEMENTOS} nomeDosGrupos="Elemento"
          detalhe={(r) => <DetalheDoRitual ritual={r} />}
        />
      )
    case 'PODER':
      return (
        <ListaDoOp
          {...comum} tipos={[tipo]} catalogo={catalogo} itens={catalogo.poderes} entrada={entradaDePoder} nomeDosGrupos="De quem"
          grupos={{ ...Object.fromEntries(catalogo.classes.map((c) => [c.codigo, c.nome])), ...ELEMENTOS }} detalhe={(p) => <DetalheDoPoder poder={p} />}
        />
      )
    case 'ORIGEM':
      return (
        <ListaDoOp
          {...comum} tipos={[tipo]} catalogo={catalogo} itens={catalogo.origens} entrada={entradaDeOrigem(catalogo)}
          detalhe={(o) => <DetalheDaOrigem origem={o} catalogo={catalogo} />}
        />
      )
    case 'TRILHA':
      return (
        <ListaDoOp
          {...comum} tipos={[tipo]} catalogo={catalogo} itens={catalogo.trilhas} entrada={(t) => ({ ...entradaDeTrilha(t), grupo: t.classe })}
          grupos={Object.fromEntries(catalogo.classes.map((c) => [c.codigo, c.nome]))} nomeDosGrupos="Classe" detalhe={(t) => <DetalheDaTrilha trilha={t} />}
        />
      )
    case 'ARMA':
      return (
        <ListaDoOp
          {...comum} tipos={[tipo]} catalogo={catalogo} itens={catalogo.armas} entrada={entradaDeArma} detalhe={(a) => <DetalheDaArma arma={a} catalogo={catalogo} />}
        />
      )
    case 'EQUIPAMENTO':
      return (
        <ListaDoOp
          {...comum} tipos={[tipo]} catalogo={catalogo} itens={catalogo.itens} entrada={entradaDeItem} grupos={GRUPOS_DE_ITEM} nomeDosGrupos="O quê"
          detalhe={(i) => <DetalheDoItem item={i} />}
        />
      )
    case 'AMEACA':
      return (
        <>
          {catalogo.ameacas.length === 0 && (
            <p>O FlyRPG não traz ameaças prontas do {nomeDoSistema}. Crie as da sua história: elas ficam só com você e vão para o combate das suas campanhas.</p>
          )}
          <ListaDoOp
            {...comum} tipos={[tipo]} catalogo={catalogo} itens={catalogo.ameacas} entrada={entradaDeAmeaca}
            detalhe={(a) => <DetalheDaAmeaca ameaca={a} catalogo={catalogo} />}
          />
        </>
      )
  }
}
