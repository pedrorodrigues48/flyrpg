import { useLocation } from 'react-router'
import type { Sistema } from '../api/tipos'

/** O começo do endereço de cada sistema. O endereço sempre diz em que sistema a pessoa está. */
export const ENDERECO: Record<Sistema, string> = { DND_5E: '/dnd5e', OP: '/op' }

/** De que sistema é o endereço; undefined no que é de todos (a escolha, Minha conta, entrar). */
export function sistemaDoEndereco(caminho: string): Sistema | undefined {
  return (Object.keys(ENDERECO) as Sistema[]).find((s) => caminho === ENDERECO[s] || caminho.startsWith(`${ENDERECO[s]}/`))
}

/** O endereço sem o começo do sistema: "/dnd5e/campanhas/3" vira "/campanhas/3". */
export function semSistema(caminho: string) {
  const sistema = sistemaDoEndereco(caminho)
  return sistema ? caminho.slice(ENDERECO[sistema].length) || '/' : caminho
}

export function useSistema(): Sistema {
  return sistemaDoEndereco(useLocation().pathname) ?? 'DND_5E'
}

/** O que vai antes dos links de dentro de um sistema: `${base}/campanhas`. */
export function useBase() {
  const sistema = sistemaDoEndereco(useLocation().pathname)
  return sistema ? ENDERECO[sistema] : ''
}
