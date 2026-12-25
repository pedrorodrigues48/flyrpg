import { Navigate, Outlet, useLocation } from 'react-router'
import { AbrindoOPortal } from '../componentes/mapa/AbrindoOPortal'
import { useSessao } from './contexto'

/** Só deixa passar quem entrou; os outros vão para a tela de entrar. */
export function RotaProtegida() {
  const { conta, carregando } = useSessao()
  const local = useLocation()
  if (carregando) return <AbrindoOPortal />
  if (!conta) return <Navigate to="/entrar" replace state={{ voltarPara: local.pathname }} />
  return <Outlet />
}
