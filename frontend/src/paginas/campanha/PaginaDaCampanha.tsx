import { Navigate as Redirecionar, Outlet, useLocation, useParams } from 'react-router'
import { campanhas } from '../../api/fly'
import type { Campanha } from '../../api/tipos'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { useAoVivo } from '../../mesa/contextoDaMesa'
import { NaMesaAgora } from '../../mesa/NaMesaAgora'
import { ProvedorDaMesa } from '../../mesa/ProvedorDaMesa'
import { ENDERECO, semSistema, sistemaDoEndereco } from '../../sistemas/endereco'
import { NavLink } from '../../sistemas/navegacao'
import { useCarregar } from '../../util/usarDados'
import pasta from '../op/mesa/PastaDaCampanha.module.css'
import { avisosDoConteudo } from './avisosDoConteudo'
import { CartasNovas } from './CartasNovas'
import type { CampanhaAberta } from './contextoDaCampanha'
import estilo from './PaginaDaCampanha.module.css'

/** As telas que já tinham endereço próprio continuam nele, dentro da aba a que pertencem. */
const DENTRO: Record<string, string> = {
  membros: 'grupo',
  bestiario: 'preparar',
  encontros: 'preparar',
  conteudo: 'preparar',
  wiki: 'mundo',
  calendario: 'mundo',
  tesouros: 'mundo',
  lojas: 'mundo',
}

/** O nome, as abas e quem está na mesa. A conexão ao vivo fica aberta enquanto a pessoa troca de aba. */
export function PaginaDaCampanha() {
  const id = Number(useParams().id)
  const campanha = useCarregar(() => campanhas.ver(id), `campanha-${id}`)

  const caminho = useLocation().pathname

  if (!campanha.dados) return campanha.erro ? <Erro erro={campanha.erro} /> : <Carregando />
  // O link veio com o começo de outro sistema: a campanha só abre no dela
  const { sistema } = campanha.dados
  if ((sistemaDoEndereco(caminho) ?? sistema) !== sistema) return <Redirecionar to={ENDERECO[sistema] + semSistema(caminho)} replace />
  return (
    <ProvedorDaMesa campanhaId={campanha.dados.id}>
      <Abas campanha={campanha.dados} trocar={campanha.trocar} recarregar={campanha.recarregar} />
    </ProvedorDaMesa>
  )
}

function Abas({ campanha, trocar, recarregar }: { campanha: Campanha; trocar: (c: Campanha) => void; recarregar: () => void }) {
  const souMestre = campanha.meuPapel === 'MESTRE'
  const parte = semSistema(useLocation().pathname).split('/')[3] ?? ''
  const atual = DENTRO[parte] ?? parte
  // O dano do combate e o que o mestre dá mudam os cartões
  useAoVivo(['combate', 'ficha', 'reconectou'], recarregar)

  const aba = (caminho: string, nome: string) => (
    <NavLink to={`/campanhas/${campanha.id}${caminho && `/${caminho}`}`} end className={atual === caminho ? estilo.ativa : undefined} data-aberta={atual === caminho || undefined}>
      {nome}
    </NavLink>
  )

  return (
    <div className={`${estilo.pagina} ${pasta.pasta}`} data-tela={atual === '' ? 'mesa' : undefined}>
      <header className={estilo.topo}>
        <h1>{campanha.nome}</h1>
        <nav aria-label="Partes da campanha" className={estilo.abas}>
          {aba('', 'Mesa')}
          {aba('grupo', 'Grupo')}
          {souMestre && (
            <span className={estilo.comAviso}>
              {aba('preparar', 'Preparar')}
              <PedidosEsperando campanhaId={campanha.id} />
            </span>
          )}
          <span className={estilo.comAviso}>
            {aba('mundo', 'Mundo')}
            {!souMestre && <CartasNovas campanhaId={campanha.id} sistema={campanha.sistema} noMundo={parte === 'mundo'} />}
          </span>
          {aba('ajustes', 'Ajustes')}
        </nav>
        <NaMesaAgora />
      </header>
      <div className={estilo.conteudo}>
        <Outlet context={{ campanha, souMestre, trocar, recarregar } satisfies CampanhaAberta} />
      </div>
    </div>
  )
}

/** Conteúdo dos jogadores esperando o mestre: o número aparece em qualquer aba. */
function PedidosEsperando({ campanhaId }: { campanhaId: number }) {
  const lista = useCarregar(() => campanhas.conteudos(campanhaId), `conteudo-da-campanha-${campanhaId}`)
  useAoVivo(['conteudo', 'reconectou'], lista.recarregar)
  const { quantos, texto } = avisosDoConteudo(lista.dados)
  if (!quantos) return null
  return (
    <span className={estilo.aviso} role="img" aria-label={`Conteúdo: ${texto}`} title={`Conteúdo: ${texto}`}>
      {quantos}
    </span>
  )
}
