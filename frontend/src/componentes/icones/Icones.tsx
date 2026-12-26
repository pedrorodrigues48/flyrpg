// Ícones desenhados para o FlyRPG: traço em grade de 24, na cor do texto (currentColor).
// A espessura do traço vem do tema (--ds-icone-traco, na classe .ds-icone).
import type { ReactNode } from 'react'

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

/** O d20: hexágono com o triângulo da face de cima. */
export function IconeD20(props: PropsDeIcone) {
  return (
    <Svg {...props}>
      <path d="M12 2.5 20.5 7.25v9.5L12 21.5l-8.5-4.75v-9.5Z" />
      <path d="M12 7.5 16.5 15h-9Z" />
      <path d="M12 2.5v5M3.5 16.75 7.5 15M20.5 16.75 16.5 15M3.5 7.25 12 7.5l8.5-.25" />
    </Svg>
  )
}

/** De dia, o toque leva para a noite. */
export function IconeLua(props: PropsDeIcone) {
  return (
    <Svg {...props}>
      <path d="M20 14.5A8.5 8.5 0 0 1 9.5 4a8.5 8.5 0 1 0 10.5 10.5Z" />
    </Svg>
  )
}

export function IconeSol(props: PropsDeIcone) {
  return (
    <Svg {...props}>
      <circle cx="12" cy="12" r="4" />
      <path d="M12 2.5v2.5M12 19v2.5M2.5 12H5M19 12h2.5M5.3 5.3 7 7M17 17l1.7 1.7M5.3 18.7 7 17M17 7l1.7-1.7" />
    </Svg>
  )
}

/** Um capuz: quem se interpreta, em qualquer mundo. */
export function IconePersonagens(props: PropsDeIcone) {
  return (
    <Svg {...props}>
      <circle cx="12" cy="8" r="4.5" />
      <path d="M3.5 20.5c.6-4.6 3.8-7 8.5-7s7.9 2.4 8.5 7Z" />
    </Svg>
  )
}

/** Um mapa dobrado com a trilha até o X. */
export function IconeCampanhas(props: PropsDeIcone) {
  return (
    <Svg {...props}>
      <path d="M3 6.5 9 4l6 2.5L21 4v13.5L15 20l-6-2.5L3 20Z" />
      <path d="M6 14.5c1.5-2 3-2.5 4.5-1.5" strokeDasharray="1.5 2.5" />
      <path d="m14 9.5 3 3M17 9.5l-3 3" />
    </Svg>
  )
}

export function IconeCompendio(props: PropsDeIcone) {
  return (
    <Svg {...props}>
      <path d="M12 6.5C9.5 4.5 6.5 4 3 4.5v14c3.5-.5 6.5 0 9 2 2.5-2 5.5-2.5 9-2v-14c-3.5-.5-6.5 0-9 2Z" />
      <path d="M12 6.5v14" />
    </Svg>
  )
}

/** Um compasso de navegação. */
export function IconeFerramentas(props: PropsDeIcone) {
  return (
    <Svg {...props}>
      <circle cx="12" cy="5" r="2" />
      <path d="M11 7 6 20.5M13 7l5 13.5M8 15.5c2.5 1.5 5.5 1.5 8 0" />
    </Svg>
  )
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
