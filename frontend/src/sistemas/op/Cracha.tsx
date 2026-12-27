import type { PropsDoEmblema } from '../sistemas'
import estilo from './Cracha.module.css'
import { AGENTE, CHAVE, ENCAPUZADO, ESCUDO, ESPIAO, MOLETOM, VELA } from './desenhos'

/** Quatro figuras, para uma mesa inteira sem foto não ficar igual. */
const FIGURAS = [AGENTE, ESPIAO, ENCAPUZADO, MOLETOM]

/** A marca de cada classe. */
const MARCAS: Record<string, string> = { COMBATENTE: ESCUDO, ESPECIALISTA: CHAVE, OCULTISTA: VELA }

export function MarcaDaClasse({ classe, className }: { classe: string; className?: string }) {
  return (
    <svg className={className} viewBox="0 0 512 512" width="1em" height="1em" fill="currentColor" aria-hidden="true">
      <path d={MARCAS[classe] ?? CHAVE} />
    </svg>
  )
}

/** Quem ainda não tem foto: a figura do crachá, com o carimbo da classe no canto. */
export function Cracha({ semente, papel, className }: PropsDoEmblema) {
  return (
    <svg className={`${estilo.cracha} ${className ?? ''}`} viewBox="0 0 100 118" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
      <rect className={estilo.fundo} width="100" height="118" />
      <path className={estilo.figura} transform="translate(4 22) scale(.18)" d={FIGURAS[Math.abs(semente) % FIGURAS.length]} />
      <g className={estilo.carimbo} transform="translate(64 80) rotate(-4 15 15)">
        <circle cx="15" cy="15" r="14.6" />
        <path transform="translate(4.8 4.8) scale(.04)" d={MARCAS[papel] ?? CHAVE} />
      </g>
    </svg>
  )
}
