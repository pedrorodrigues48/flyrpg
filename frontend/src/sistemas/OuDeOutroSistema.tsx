import { Navigate, useLocation } from 'react-router'
import type { ErroDaApi } from '../api/cliente'
import { personagens } from '../api/fly'
import { Carregando } from '../componentes/Carregando'
import { Erro } from '../componentes/Erro'
import { useCarregar } from '../util/usarDados'
import { ENDERECO, semSistema, useSistema } from './endereco'

/** Um endereço com o sistema errado leva ao certo, em vez de dizer que o personagem não existe. */
export function OuDeOutroSistema({ id, erro }: { id: number; erro: ErroDaApi }) {
  const aqui = useSistema()
  const { pathname, search } = useLocation()
  const dono = useCarregar(() => (erro.status === 404 ? personagens.sistema(id) : Promise.reject(erro)), `sistema-de-${id}`)
  if (dono.dados && dono.dados.sistema !== aqui) return <Navigate to={ENDERECO[dono.dados.sistema] + semSistema(pathname) + search} replace />
  return dono.erro || dono.dados ? <Erro erro={erro} /> : <Carregando />
}
