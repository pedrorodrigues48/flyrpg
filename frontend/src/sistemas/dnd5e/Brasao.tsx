import { useId, type ReactNode } from 'react'
import type { PropsDoEmblema } from '../sistemas'
import estilo from './Brasao.module.css'

/** O escudo por dentro da borda. Tudo que é do campo é cortado por ele. */
const ESCUDO = 'M6 6H90V56C90 84 70 102 48 112C26 102 6 84 6 56Z'

/** Os pares de cor (campo e divisão) estão no tema dnd5e. */
const CORES = ['vermelho', 'azul', 'verde', 'ocre', 'roxo', 'preto']
/** As cores claras o bastante para o símbolo de prata; nas outras ele é de ouro. */
const COM_PRATA = new Set(['ocre', 'preto', 'roxo'])

/** As divisões clássicas: partido, cortado, talhado, chefe e chaveirão. */
const DIVISOES = ['M48 0H96V116H48Z', 'M0 58H96V116H0Z', 'M96 0V116H0Z', 'M0 0H96V36H0Z', 'M0 116L48 52L96 116Z']

const espada = 'M48 20L53 28V62H43V28ZM32 62H64V68H32ZM45 68H51V80H45ZM48 79A5 5 0 1 1 48 89A5 5 0 1 1 48 79Z'
const adaga = 'M48 20L52.5 30V56H43.5V30ZM37 56H59V61H37ZM45.5 61H50.5V74H45.5ZM48 73A4 4 0 1 1 48 81A4 4 0 1 1 48 73Z'
const petala = 'M48 26C59 40 59 58 48 72C37 58 37 40 48 26Z'

/** Um símbolo para cada classe. "campo" pinta com a cor do escudo: é o vazado do desenho. */
const SIMBOLOS: Record<string, ReactNode> = {
  barbaro: (
    <path d="M45 20H51V86H45ZM44 30C34 29 27 26 22 21C17 35 18 50 24 60C29 53 36 50 44 50ZM52 30C62 29 69 26 74 21C79 35 78 50 72 60C67 53 60 50 52 50Z" />
  ),
  bardo: (
    <g transform="rotate(32 48 52)">
      <path d="M45 24H51V52H45ZM39 15H57V25H39Z" />
      <ellipse cx="48" cy="66" rx="16" ry="19" />
      <circle className={estilo.vazado} cx="48" cy="60" r="5" />
      <path className={estilo.risco} d="M40 75H56" />
    </g>
  ),
  bruxo: (
    <>
      <path d="M18 54Q48 26 78 54Q48 82 18 54Z" />
      <circle className={estilo.vazado} cx="48" cy="54" r="12" />
      <path d="M48 44Q54 54 48 64Q42 54 48 44Z" />
      <path className={estilo.fio} d="M48 31V21M33 35L28 26M63 35L68 26" />
    </>
  ),
  clerigo: <path d="M42 22H54V38H70V50H54V86H42V50H26V38H42Z" />,
  druida: (
    <>
      <path d="M48 18C74 34 74 62 48 78C22 62 22 34 48 18Z" />
      <path className={estilo.risco} d="M48 30V78M48 46L58 38M48 46L38 38M48 60L61 50M48 60L35 50" />
      <path className={estilo.fio} d="M48 76V90" />
    </>
  ),
  feiticeiro: (
    <>
      <path d="M51 16C54 34 73 42 71 62C70 77 59 86 48 86C36 86 25 77 25 63C25 51 35 46 35 35C42 39 45 46 43 53C52 45 55 31 51 16Z" />
      <path className={estilo.vazado} d="M48 80C39 77 38 69 43 63C46 60 49 57 49 52C57 60 60 74 48 80Z" />
    </>
  ),
  guerreiro: <path d={espada} />,
  ladino: (
    <>
      <path d={adaga} transform="rotate(36 48 56)" />
      <path className={estilo.contornado} d={adaga} transform="rotate(-36 48 56)" />
    </>
  ),
  mago: (
    <>
      <path d="M19 37Q34 28 48 37Q62 28 77 37V73Q62 64 48 73Q34 64 19 73Z" />
      <path className={estilo.risco} d="M48 38V72M27 44Q35 41 41 44M27 53Q35 50 41 53M55 44Q62 41 69 44M55 53Q62 50 69 53" />
    </>
  ),
  monge: (
    <g transform="translate(48 60) scale(0.8) translate(-48 -60)">
      <path className={estilo.contornado} d={petala} transform="rotate(-74 48 76)" />
      <path className={estilo.contornado} d={petala} transform="rotate(74 48 76)" />
      <path className={estilo.contornado} d={petala} transform="rotate(-37 48 76)" />
      <path className={estilo.contornado} d={petala} transform="rotate(37 48 76)" />
      <path className={estilo.contornado} d={petala} />
    </g>
  ),
  paladino: (
    <>
      <path d="M22 24H56V30L78 38L56 46V52H22ZM35 52H43V90H35Z" />
      <path className={estilo.risco} d="M29 24V52M35 68L43 72M35 76L43 80" />
    </>
  ),
  patrulheiro: (
    <>
      <path d="M38 18Q82 52 38 86Q64 52 38 18Z" />
      <path className={estilo.fio} d="M38 20V84M20 52H66" />
      <path d="M63 43L80 52L63 61Z" />
      <path className={estilo.fio} d="M27 45L20 52L27 59" />
    </>
  ),
}

/** Classe que não é do SRD (criada na mesa): uma estrela de oito pontas. */
const ESTRELA = <path d="M48 20L54 44L72 34L62 52L82 56L62 60L72 78L54 68L48 92L42 68L24 78L34 60L14 56L34 52L24 34L42 44Z" />

/** O brasão do personagem: a classe dá o símbolo; o personagem dá a cor e a divisão, sempre as mesmas. */
export function Brasao({ semente, papel, className }: PropsDoEmblema) {
  const recorte = useId()
  const cor = CORES[semente % CORES.length]!
  return (
    <svg className={`${estilo.brasao} ${className ?? ''}`} viewBox="0 0 96 116" data-cor={cor} aria-hidden="true">
      <clipPath id={recorte}>
        <path d={ESCUDO} />
      </clipPath>
      <path className={estilo.campo} d={ESCUDO} />
      <path className={estilo.divisao} d={DIVISOES[semente % DIVISOES.length]} clipPath={`url(#${recorte})`} />
      <g className={estilo.simbolo} data-metal={COM_PRATA.has(cor) ? 'prata' : 'ouro'}>
        <path className={estilo.filete} d="M14 14H82V56C82 78 66 94 48 103C30 94 14 78 14 56Z" />
        {SIMBOLOS[papel] ?? ESTRELA}
      </g>
      <path className={estilo.borda} d={ESCUDO} />
    </svg>
  )
}
