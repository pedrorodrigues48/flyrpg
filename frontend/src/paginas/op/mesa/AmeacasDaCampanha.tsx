import { useState } from 'react'
import { useParams } from 'react-router'
import { mesaDoOp } from '../../../api/mesaDoOp'
import { Carregando } from '../../../componentes/Carregando'
import { ImportarEExportar } from '../../../componentes/conteudo/ImportarEExportar'
import { Erro } from '../../../componentes/Erro'
import { useNomeDoSistema } from '../../../sistemas/nomes'
import { useCarregar } from '../../../util/usarDados'
import colunas from '../../campanha/Bestiario.module.css'
import folha from '../../campanha/Campanha.module.css'
import { ListaDoOp } from '../conteudo/ListaDoOp'
import { DetalheDaAmeaca } from '../DetalheDaAmeaca'
import { entradaDeAmeaca } from '../entradas'
import estilo from './AmeacasDaCampanha.module.css'
import { catalogoMudou, useAoMudarCatalogo, useCatalogoDoOp } from '../usarCatalogo'

/** As ameaças que o mestre pode pôr nesta campanha: as que criou e as que a mesa aprovou. */
export function AmeacasDaCampanha() {
  const campanhaId = Number(useParams().id)
  const nomeDoSistema = useNomeDoSistema('OP')
  const catalogo = useCatalogoDoOp()
  const daMesa = useCarregar(() => mesaDoOp.ameacas(campanhaId), `ameacas-${campanhaId}`)
  useAoMudarCatalogo(daMesa.recarregar)
  const [aoLado, setAoLado] = useState<HTMLElement | null>(null)

  const erro = catalogo.erro ?? daMesa.erro
  if (erro) return <Erro erro={erro} />
  if (!catalogo.dados || !daMesa.dados) return <Carregando />
  const codigos = new Set(daMesa.dados.map((a) => a.codigo))
  const ameacas = catalogo.dados.ameacas.filter((a) => codigos.has(a.codigo)).sort((a, b) => a.vd - b.vd || a.nome.localeCompare(b.nome, 'pt'))

  return (
    <div className={folha.pagina}>
      <div className={folha.cabecalho}>
        <h2>Ameaças</h2>
      </div>
      <div className={colunas.colunas}>
        <section className={`ds-folha ${folha.folha}`} aria-label="Lista de ameaças">
          {ameacas.length === 0 && <p>O FlyRPG não traz ameaças prontas do {nomeDoSistema}. Crie as da sua história: os jogadores não veem nada daqui.</p>}
          <ListaDoOp
            tipos={['AMEACA']} catalogo={catalogo.dados} itens={ameacas} entrada={entradaDeAmeaca} aoLado={aoLado}
            detalhe={(a) => (
              <>
                <h2 className="ds-titulo">{a.nome}</h2>
                <DetalheDaAmeaca ameaca={a} catalogo={catalogo.dados!} />
              </>
            )}
          />
          <ImportarEExportar tipo="AMEACA" singular="ameaça" aoImportar={catalogoMudou} />
        </section>
        <section ref={setAoLado} className={`ds-folha ${folha.folha}`} aria-label="Ficha da ameaça">
          <p className={estilo.dica}>Escolha uma ameaça na lista para ver a ficha dela.</p>
        </section>
      </div>
    </div>
  )
}
