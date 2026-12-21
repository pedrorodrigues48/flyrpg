import { NavLink, Outlet, useLocation, useParams } from 'react-router'
import { estado as apiDoEstado, magias as apiDeMagias, personagens } from '../../api/fly'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { Bandeja } from '../../dados/Bandeja'
import { useCarregar } from '../../util/usarDados'
import type { DoPersonagem } from './contexto'
import { Hud } from './Hud'
import { ProvedorDoSalvamento } from './Salvamento'
import estilo from './Personagem.module.css'

/** Cada aba tem a cor do seu assunto: vida, itens, magia; ficha e diário usam a cor geral. */
const ABAS = [
  { caminho: '', nome: 'Ficha', assunto: 'geral' },
  { caminho: 'estado', nome: 'PV e condições', assunto: 'vida' },
  { caminho: 'inventario', nome: 'Inventário', assunto: 'item' },
  { caminho: 'magias', nome: 'Magias', assunto: 'magia' },
  { caminho: 'diario', nome: 'Diário', assunto: 'geral' },
]

export function PaginaDoPersonagem() {
  const id = Number(useParams().id)
  const { pathname } = useLocation()
  const ficha = useCarregar(() => personagens.ficha(id), `ficha-${id}`)
  const estado = useCarregar(() => apiDoEstado.ver(id), `estado-${id}`)
  const magias = useCarregar(() => apiDeMagias.ver(id), `magias-${id}`)

  if (!ficha.dados) return ficha.erro ? <Erro erro={ficha.erro} /> : <Carregando />

  const contexto: DoPersonagem = {
    id,
    ficha: ficha.dados,
    estado: estado.dados,
    magias: { dados: magias.dados, erro: magias.erro },
    recarregarFicha: ficha.recarregar,
    recarregarEstado: estado.recarregar,
    recarregarMagias: magias.recarregar,
    trocarEstado: estado.trocar,
    trocarMagias: magias.trocar,
  }
  const abaAberta = ABAS.find((aba) => aba.caminho && pathname.endsWith(`/${aba.caminho}`)) ?? ABAS[0]

  return (
    // data-ds liga o design system novo nesta página (ver styles/ponte.css)
    <ProvedorDoSalvamento>
    <div className={estilo.pagina} data-ds>
      <Hud
        ficha={ficha.dados}
        estado={estado.dados}
        magias={magias.dados}
        trocarEstado={estado.trocar}
        recarregarMagias={magias.recarregar}
      />

      <nav className={estilo.abas} aria-label="Partes da ficha">
        {ABAS.map((aba) => (
          <NavLink
            key={aba.nome}
            to={aba.caminho ? `/personagens/${id}/${aba.caminho}` : `/personagens/${id}`}
            end
            data-assunto={aba.assunto}
            className={({ isActive }) => (isActive ? estilo.abaAtiva : undefined)}
          >
            {aba.nome}
          </NavLink>
        ))}
      </nav>

      <div className={estilo.corpo}>
        <div className={estilo.principal} data-assunto={abaAberta?.assunto}>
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
