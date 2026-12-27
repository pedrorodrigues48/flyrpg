// Os do menu e dos botões são do Lucide (https://lucide.dev, licença ISC); o d20 é do game-icons; os de cada classe
// do D&D são do FlyRPG, em grade de 24. Todos na cor do texto (currentColor), com a espessura do traço do tema
// (--ds-icone-traco, na classe .ds-icone).
import type { LucideIcon } from 'lucide-react'
import BookOpen from 'lucide-react/icons/book-open'
import Compass from 'lucide-react/icons/compass'
import MapaDobrado from 'lucide-react/icons/map'
import Moon from 'lucide-react/icons/moon'
import Sun from 'lucide-react/icons/sun'
import UserRound from 'lucide-react/icons/user-round'
import type { ReactNode } from 'react'
import { D20 } from './d20'

type PropsDeIcone = { className?: string; titulo?: string }

function Svg({ className, titulo, children }: PropsDeIcone & { children: ReactNode }) {
  return (
    <svg
      className={className ? `ds-icone ${className}` : 'ds-icone'}
      viewBox="0 0 24 24"
      width="1em"
      height="1em"
      fill="none"
      stroke="currentColor"
      strokeLinecap="round"
      strokeLinejoin="round"
      role={titulo ? 'img' : undefined}
      aria-hidden={titulo ? undefined : true}
      aria-label={titulo}
    >
      {children}
    </svg>
  )
}

/** O d20 do game-icons: é cheio, não de traço. */
export function IconeD20({ className, titulo }: PropsDeIcone) {
  return (
    <svg
      className={className ? `ds-icone ${className}` : 'ds-icone'}
      viewBox="0 0 512 512"
      width="1em"
      height="1em"
      fill="currentColor"
      role={titulo ? 'img' : undefined}
      aria-hidden={titulo ? undefined : true}
      aria-label={titulo}
    >
      <path d={D20} />
    </svg>
  )
}

type SoAClasse = { className?: string }

/** Um ícone do Lucide no tamanho da letra, com a espessura do tema. */
function DoLucide({ desenho: Desenho, className }: SoAClasse & { desenho: LucideIcon }) {
  return <Desenho className={className ? `ds-icone ${className}` : 'ds-icone'} size="1em" aria-hidden="true" />
}

/** De dia, o toque leva para a noite. */
export function IconeLua({ className }: SoAClasse) {
  return <DoLucide desenho={Moon} className={className} />
}

export function IconeSol({ className }: SoAClasse) {
  return <DoLucide desenho={Sun} className={className} />
}

export function IconePersonagens({ className }: SoAClasse) {
  return <DoLucide desenho={UserRound} className={className} />
}

export function IconeCampanhas({ className }: SoAClasse) {
  return <DoLucide desenho={MapaDobrado} className={className} />
}

export function IconeCompendio({ className }: SoAClasse) {
  return <DoLucide desenho={BookOpen} className={className} />
}

export function IconeFerramentas({ className }: SoAClasse) {
  return <DoLucide desenho={Compass} className={className} />
}

/** O escudo da Classe de Armadura (sem desenho dentro: o número vai por cima). */
export function FormaDeEscudo({ className }: { className?: string }) {
  return (
    <svg className={className} viewBox="0 0 48 56" aria-hidden="true" preserveAspectRatio="none">
      <path d="M24 2 45 9v17c0 14-9.5 23.5-21 28C12.5 49.5 3 40 3 26V9Z" />
    </svg>
  )
}

const DESENHOS: Record<string, ReactNode> = {
  barbaro: (
    <>
      <path d="M5 20 15.5 9.5" />
      <path d="M12.5 6.5c2.5-2.5 6.5-2 8 1-1 2.5-3 3.5-5 3Z" />
    </>
  ),
  bardo: (
    <>
      <circle cx="9" cy="15" r="5" />
      <circle cx="9" cy="15" r="1.25" />
      <path d="M12.5 11.5 19 5M17.5 3.5l3 3" />
    </>
  ),
  clerigo: (
    <>
      <circle cx="12" cy="12" r="3.5" />
      <path d="M12 3v2.5M12 18.5V21M3 12h2.5M18.5 12H21M5.6 5.6l1.8 1.8M16.6 16.6l1.8 1.8M5.6 18.4l1.8-1.8M16.6 7.4l1.8-1.8" />
    </>
  ),
  druida: (
    <>
      <path d="M5 19C5 10 10 5 19 5c0 9-5 14-14 14Z" />
      <path d="M5 19 13 11" />
    </>
  ),
  guerreiro: (
    <>
      <path d="M19.5 4.5 9 15M19.5 4.5h-3.5M19.5 4.5V8" />
      <path d="M6.5 12.5l5 5M8.75 15.25 4.5 19.5" />
    </>
  ),
  monge: (
    <>
      <circle cx="12" cy="12" r="8.5" />
      <circle cx="12" cy="12" r="3" />
      <path d="M12 3.5v5.5M12 15v5.5" />
    </>
  ),
  paladino: (
    <>
      <path d="M12 3 19 6v5c0 5-3.5 8.5-7 10-3.5-1.5-7-5-7-10V6Z" />
      <path d="M12 7.5v9M8.5 11h7" />
    </>
  ),
  patrulheiro: (
    <>
      <path d="M6 4c8 0 14 6 14 14" />
      <path d="M6 4 20 18" />
      <path d="M4 20 15 9M15 9h-4M15 9v4" />
    </>
  ),
  ladino: (
    <>
      <path d="M20 4 11.5 12.5M20 4h-3M20 4v3" />
      <path d="M8.5 10.5l5 5M11 13 5 19M4 20l1-1" />
    </>
  ),
  feiticeiro: (
    <path d="M12 3c2 4 6 6 6 11a6 6 0 0 1-12 0c0-3 2-5 3-7 1 2 2 3 3 3 0-2-1-4 0-7Z" />
  ),
  bruxo: (
    <>
      <path d="M15 3.5a8.5 8.5 0 1 0 5.5 11.5A6.5 6.5 0 1 1 15 3.5Z" />
      <path d="M18 7.5h3M19.5 6v3" />
    </>
  ),
  mago: (
    <>
      <path d="M3 6c3-1 6-1 9 1 3-2 6-2 9-1v13c-3-1-6-1-9 1-3-2-6-2-9-1Z" />
      <path d="M12 7v13" />
    </>
  ),
}

/** Ícone da classe do personagem. Classe desconhecida: o d20. */
export function IconeDaClasse({ classe, ...props }: PropsDeIcone & { classe: string }) {
  const desenho = DESENHOS[classe]
  return desenho ? <Svg {...props}>{desenho}</Svg> : <IconeD20 {...props} />
}
