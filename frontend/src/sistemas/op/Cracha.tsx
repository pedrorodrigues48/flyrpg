import type { PropsDoEmblema } from '../sistemas'
import estilo from './Cracha.module.css'

/** Quatro silhuetas, para uma mesa inteira sem foto não ficar igual. */
const CABELOS = [
  'M28 48C26 28 36 18 50 18S74 28 72 48C68 38 62 34 50 34S32 38 28 48Z',
  'M27 74C22 40 30 17 50 17S78 40 73 74C68 66 69 52 68 42C60 40 48 38 44 30C40 38 34 42 32 44C31 54 32 66 27 74Z',
  'M30 42C28 24 38 19 50 19S72 24 70 42C68 36 66 34 64 33L36 33C34 34 32 36 30 42Z',
  'M29 46C24 34 30 22 38 21C42 15 56 14 61 20C71 21 76 33 71 46C69 40 65 37 60 38C54 32 44 34 40 38C35 37 31 40 29 46Z',
]

/** A marca de cada classe, num quadro de 24: feitas para o FlyRPG. */
const MARCAS: Record<string, string> = {
  // Uma divisa dentro de um escudo reto
  COMBATENTE: 'M4 3H20V13C20 18 16 20 12 22C8 20 4 18 4 13ZM8 12L12 8L16 12M8 16L12 12L16 16',
  // Uma chave
  ESPECIALISTA: 'M8 4A5 5 0 1 1 8 14A5 5 0 1 1 8 4ZM11.6 12.6L20 21M17 18L19.5 15.5M14.4 15.4L16.5 13.3M8 8.2V9.8',
  // Uma vela acesa
  OCULTISTA: 'M8.5 12H15.5V21H8.5ZM5.5 21H18.5M12 12V9.6M12 9.6C9.4 8.4 10.6 5.4 12 3C13.4 5.4 14.6 8.4 12 9.6Z',
}

export function MarcaDaClasse({ classe, className }: { classe: string; className?: string }) {
  return (
    <svg className={className} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <path d={MARCAS[classe] ?? MARCAS.ESPECIALISTA} />
    </svg>
  )
}

/** Quem ainda não tem foto: a silhueta do crachá, com o carimbo da classe no canto. */
export function Cracha({ semente, papel, className }: PropsDoEmblema) {
  return (
    <svg className={`${estilo.cracha} ${className ?? ''}`} viewBox="0 0 100 118" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
      <rect className={estilo.fundo} width="100" height="118" />
      <path className={estilo.reguas} d="M0 20H100M0 44H100M0 68H100M0 92H100" />
      <path className={estilo.corpo} d="M14 118C14 92 30 80 50 80S86 92 86 118ZM42 70H58V88H42Z" />
      <ellipse className={estilo.corpo} cx="50" cy="50" rx="20" ry="26" />
      <path className={estilo.cabelo} d={CABELOS[Math.abs(semente) % CABELOS.length]} />
      <g className={estilo.carimbo} transform="translate(64 82) rotate(-8)">
        <circle cx="14" cy="14" r="15" />
        <path transform="translate(4 4) scale(.84)" d={MARCAS[papel] ?? MARCAS.ESPECIALISTA} />
      </g>
    </svg>
  )
}
