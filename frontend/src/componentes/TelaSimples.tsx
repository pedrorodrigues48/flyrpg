import type { ReactNode } from 'react'
import estilo from './TelaSimples.module.css'

/** Uma tela de fora do portal sem desenho: a marca e um recado no meio. */
export function TelaSimples({ children, espera }: { children: ReactNode; espera?: boolean }) {
  return (
    <main className={`${estilo.tela} ${espera ? estilo.espera : ''}`}>
      <p className={estilo.marca}>FlyRPG</p>
      {children}
    </main>
  )
}

/** Enquanto a sessão é conferida. Só aparece se demorar: ao recarregar a página numa rede boa, nem pisca. */
export function AbrindoOPortal() {
  return (
    <TelaSimples espera>
      <p role="status">Carregando…</p>
    </TelaSimples>
  )
}
