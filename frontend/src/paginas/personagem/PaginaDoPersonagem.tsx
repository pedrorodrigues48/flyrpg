import { useState } from 'react'
import { NavLink, Outlet, useParams } from 'react-router'
import { caracteristicas as apiDasCaracteristicas, estado as apiDoEstado, magias as apiDeMagias, personagens } from '../../api/fly'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { Bandeja } from '../../dados/Bandeja'
import { useDestinoDaRolagem } from '../../dados/contexto'
import { useBuscaDeReserva } from '../../mesa/contextoDaMesa'
import { temaDoSistema, useTema } from '../../tema/tema'
import { useCarregar } from '../../util/usarDados'
import type { DoPersonagem } from './contexto'
import { vidaNaFicha } from './faixaDoPv'
import { Hud } from './Hud'
import { useFichaGuardada } from './usarFichaGuardada'
import { ProvedorDoSalvamento } from './Salvamento'
import estilo from './Personagem.module.css'

/** O mestre aplica dano direto na ficha: o PV precisa aparecer sem o jogador recarregar a página. */
const SEGUNDOS_ENTRE_BUSCAS = 5

const ABAS = [
  { caminho: '', nome: 'Ficha' },
  { caminho: 'estado', nome: 'PV e condições' },
  { caminho: 'caracteristicas', nome: 'Características' },
  { caminho: 'inventario', nome: 'Inventário' },
  { caminho: 'magias', nome: 'Magias' },
  { caminho: 'diario', nome: 'Diário' },
]

export function PaginaDoPersonagem() {
  const id = Number(useParams().id)
  useDestinoDaRolagem(id)
  useFichaGuardada(id)
  const ficha = useCarregar(() => personagens.ficha(id), `ficha-${id}`)
  const estado = useCarregar(() => apiDoEstado.ver(id), `estado-${id}`)
  const [classeDasMagias, verMagiasDe] = useState<string>()
  const magias = useCarregar(() => apiDeMagias.ver(id, classeDasMagias), `magias-${id}-${classeDasMagias}`)
  // Cair encerra a Fúria, e quem aplica o dano pode ser o mestre: quando o estado muda, a lista vem de novo
  const caracteristicas = useCarregar(() => apiDasCaracteristicas.ver(id), `caracteristicas-${id}-${estado.dados?.pv.caido ?? false}`)
  useBuscaDeReserva(estado.recarregar, SEGUNDOS_ENTRE_BUSCAS)
  // A ficha usa o tema do sistema do personagem (D&D 5e: pergaminho e serifa)
  useTema(temaDoSistema(ficha.dados?.personagem.sistema))

  if (!ficha.dados) return ficha.erro ? <Erro erro={ficha.erro} /> : <Carregando />

  const contexto: DoPersonagem = {
    id,
    ficha: ficha.dados,
    estado: estado.dados,
    magias: { dados: magias.dados, erro: magias.erro },
    caracteristicas: { dados: caracteristicas.dados, erro: caracteristicas.erro },
    recarregarCaracteristicas: caracteristicas.recarregar,
    trocarCaracteristicas: (novas) => {
      caracteristicas.trocar(novas)
      ficha.recarregar()
      estado.recarregar()
      magias.recarregar()
    },
    recarregarFicha: ficha.recarregar,
    recarregarEstado: estado.recarregar,
    recarregarMagias: magias.recarregar,
    trocarEstado: estado.trocar,
    trocarMagias: magias.trocar,
    verMagiasDe,
  }

  return (
    <ProvedorDoSalvamento>
    <div className={estilo.pagina} data-vida={vidaNaFicha(estado.dados?.pv)}>
      <Hud
        ficha={ficha.dados}
        estado={estado.dados}
        magias={magias.dados}
        trocarEstado={estado.trocar}
        recarregarMagias={magias.recarregar}
        aoMudarDeNivel={() => {
          // Desfazer pode ter tirado a classe que estava aberta
          verMagiasDe(undefined)
          ficha.recarregar()
          estado.recarregar()
          magias.recarregar()
          caracteristicas.recarregar()
        }}
      />

      <nav className={estilo.abas} aria-label="Partes da ficha">
        {ABAS.map((aba) => (
          <NavLink
            key={aba.nome}
            to={aba.caminho ? `/personagens/${id}/${aba.caminho}` : `/personagens/${id}`}
            end
            className={({ isActive }) => (isActive ? estilo.abaAtiva : undefined)}
          >
            {aba.nome}
          </NavLink>
        ))}
      </nav>

      <div className={estilo.corpo}>
        <div className={estilo.principal}>
          <Outlet context={contexto} />
        </div>
        <aside className={estilo.lateral}>
          <Bandeja />
        </aside>
      </div>
    </div>
    </ProvedorDoSalvamento>
  )
}
