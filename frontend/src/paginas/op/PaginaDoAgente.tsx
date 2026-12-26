import { useState } from 'react'
import { Outlet, useLocation, useParams } from 'react-router'
import { diario, retrato } from '../../api/fly'
import { agentes, type Agente } from '../../api/op'
import { Carregando } from '../../componentes/Carregando'
import { Erro } from '../../componentes/Erro'
import { Bandeja } from '../../dados/Bandeja'
import { useDestinoDaRolagem } from '../../dados/contexto'
import { useBuscaDeReserva } from '../../mesa/contextoDaMesa'
import { NavLink } from '../../sistemas/navegacao'
import { Passos } from '../../sistemas/op/Passos'
import { OuDeOutroSistema } from '../../sistemas/OuDeOutroSistema'
import { sinal } from '../../util/formato'
import { useCarregar } from '../../util/usarDados'
import { useSalvamento } from '../personagem/contextoDoSalvamento'
import { ProvedorDoSalvamento } from '../personagem/Salvamento'
import { useFichaGuardada } from '../personagem/usarFichaGuardada'
import { CabecalhoDoAgente } from './CabecalhoDoAgente'
import type { DoAgente } from './contexto'
import { Pistas } from './Pistas'
import { useAoMudarCatalogo, useCatalogoDoOp } from './usarCatalogo'
import estilo from './Dossie.module.css'

/** O mestre aplica dano direto na ficha: o que resta precisa aparecer sem recarregar a página. */
const SEGUNDOS_ENTRE_BUSCAS = 5

/** Tudo o que a ficha precisa para abrir sem internet. Só de buscar, o cliente da API guarda. */
const guardarTudo = (id: number) =>
  Promise.allSettled([agentes.ver(id), agentes.catalogo(), agentes.listar(), diario.listar(id), retrato.ver(id)])

export function PaginaDoAgente() {
  return (
    <ProvedorDoSalvamento>
      <Pasta />
    </ProvedorDoSalvamento>
  )
}

/** A pasta do agente: as abas em cima, a ficha dentro, os dados e as pistas do lado. */
function Pasta() {
  const id = Number(useParams().id)
  const { salvar } = useSalvamento()
  useDestinoDaRolagem(id)
  useFichaGuardada(id, guardarTudo)
  const agente = useCarregar(() => agentes.ver(id), `agente-${id}`)
  const catalogo = useCatalogoDoOp()
  useAoMudarCatalogo(agente.recarregar)
  const [dadosAMais, mudarDadosAMais] = useState(0)
  const noDiario = /\/diario$/.test(useLocation().pathname)
  useBuscaDeReserva(agente.recarregar, SEGUNDOS_ENTRE_BUSCAS)

  if (!agente.dados || !catalogo.dados) {
    if (agente.erro) return <OuDeOutroSistema id={id} erro={agente.erro} />
    return catalogo.erro ? <Erro erro={catalogo.erro} /> : <Carregando />
  }

  const contexto: DoAgente = {
    agente: agente.dados,
    catalogo: catalogo.dados,
    mudar: async (acao) => {
      const novo = await salvar(acao)
      if (novo) agente.trocar(novo)
      return novo
    },
    rolar: async (acao) => {
      const resultado = await salvar(acao)
      if (resultado) {
        agente.trocar(resultado.agente)
        mudarDadosAMais(0)
      }
      return resultado
    },
    dadosAMais,
    mudarDadosAMais,
  }

  return (
    <div className={estilo.dossie}>
      <nav className={estilo.abas} aria-label="Partes da ficha">
        {abas(agente.dados).map((aba) => (
          <NavLink key={aba.nome} to={`/personagens/${id}${aba.caminho && `/${aba.caminho}`}`} end className={({ isActive }) => (isActive ? estilo.abaAtiva : undefined)}>
            {aba.nome}
          </NavLink>
        ))}
      </nav>
      <div className={estilo.pasta}>
        <div className={estilo.principal}>
          <CabecalhoDoAgente {...contexto} />
          <Outlet context={contexto} />
        </div>
        <aside className={estilo.lateral}>
          <div className={estilo.ajuda} data-ligada={dadosAMais !== 0 || undefined}>
            <Passos rotulo="Dados a mais na próxima" valor={dadosAMais} minimo={-5} maximo={5} mudar={mudarDadosAMais} mostrar={dadosAMais === 0 ? '0' : sinal(dadosAMais)} />
          </div>
          <Bandeja />
          {!noDiario && <Pistas id={id} />}
        </aside>
      </div>
    </div>
  )
}

/** Quem não conhece ritual nenhum não vê a aba deles. */
function abas(agente: Agente) {
  return [
    { caminho: '', nome: 'Agente' },
    { caminho: 'combate', nome: 'Combate' },
    { caminho: 'poderes', nome: 'Poderes' },
    ...(agente.escolhas.classe === 'OCULTISTA' || agente.rituais.length > 0 ? [{ caminho: 'rituais', nome: 'Rituais' }] : []),
    { caminho: 'inventario', nome: 'Inventário' },
    { caminho: 'diario', nome: 'Diário' },
  ]
}
