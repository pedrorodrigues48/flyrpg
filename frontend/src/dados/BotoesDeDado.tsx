import { useAparencia } from '../tema/aparencia'
import { useSistema } from '../sistemas/endereco'
import { useAtalhos } from '../util/usarAtalhos'
import estilo from './BotoesDeDado.module.css'
import { useBandeja } from './contexto'
import { Dado } from './Dado'

const DADOS = [4, 6, 8, 10, 12, 20, 100]
/** 1 é o d4, 2 é o d6... na ordem dos botões. */
const teclaDoDado = (indice: number) => String(indice + 1)

/** Um toque rola um dado. No teclado, 1 a 7 rolam e N, V e D trocam o modo do d20. */
export function BotoesDeDado({ secreta }: { secreta?: boolean }) {
  const bandeja = useBandeja()
  const { atalhos } = useAparencia()
  const sistema = useSistema()
  const rolar = (faces: number) => {
    if (!bandeja.ocupado) void bandeja.rolar(`1d${faces}`, undefined, secreta)
  }
  useAtalhos({
    ...Object.fromEntries(DADOS.map((faces, i) => [teclaDoDado(i), () => rolar(faces)])),
    ...(sistema === 'DND_5E' && {
      n: () => bandeja.trocarModo('NORMAL'),
      v: () => bandeja.trocarModo('VANTAGEM'),
      d: () => bandeja.trocarModo('DESVANTAGEM'),
    }),
  })
  return (
    <div className={estilo.atalhos} role="group" aria-label="Rolar um dado">
      {DADOS.map((faces, i) => (
        <button
          key={faces}
          type="button"
          className={estilo.atalho}
          disabled={bandeja.ocupado}
          title={atalhos ? `Tecla ${teclaDoDado(i)}` : undefined}
          onClick={() => rolar(faces)}
        >
          <Dado faces={faces} className={estilo.forma} />d{faces}
        </button>
      ))}
    </div>
  )
}
