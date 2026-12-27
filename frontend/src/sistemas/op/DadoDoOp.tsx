import type { LucideIcon } from 'lucide-react'
import Circle from 'lucide-react/icons/circle'
import Diamond from 'lucide-react/icons/diamond'
import Hexagon from 'lucide-react/icons/hexagon'
import Pentagon from 'lucide-react/icons/pentagon'
import Square from 'lucide-react/icons/square'
import Triangle from 'lucide-react/icons/triangle'
import estilo from './DadoDoOp.module.css'

const FORMAS: Record<number, LucideIcon> = { 4: Triangle, 6: Square, 8: Diamond, 10: Diamond, 12: Pentagon, 20: Hexagon, 100: Circle }

/** O contorno do dado, na cor que a pessoa escolheu, com o número no meio. Dado fora do comum (d3, d7) usa a forma do d6. */
export function DadoDoOp({ faces, valor, className }: { faces: number; valor?: string | number; className?: string }) {
  const Forma = FORMAS[faces] ?? Square
  const texto = valor === undefined ? '' : String(valor)
  return (
    <Forma className={`${estilo.dado} ${className ?? ''}`} aria-hidden={texto ? undefined : true}>
      {texto && (
        // No triângulo o meio fica mais embaixo
        <text className={estilo.numero} x="12" y={faces === 4 ? 18 : 15.4} fontSize={texto.length > 2 ? 7 : faces === 4 ? 8 : 9.5}>
          {texto}
        </text>
      )}
    </Forma>
  )
}
